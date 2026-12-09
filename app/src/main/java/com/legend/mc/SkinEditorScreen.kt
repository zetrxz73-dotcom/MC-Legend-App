package com.legend.mc

import android.content.Context
import android.graphics.Bitmap
import android.content.ContentValues
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SkinEditorScreen() {

    val context = LocalContext.current
    val draftPreferences = remember {
        context.getSharedPreferences("mc_legend_skin_editor", Context.MODE_PRIVATE)
    }

    val pixels = remember {
        mutableStateListOf<Color>().apply {
            val savedPixels = draftPreferences.getString("draft_pixels", null)
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }

            if (savedPixels?.size == 64 * 64) {
                savedPixels.forEach { add(Color(it)) }
            } else {
                repeat(64 * 64) { add(Color.Transparent) }
            }
        }
    }

    fun saveDraft(showMessage: Boolean = false) {
        val serializedPixels = pixels.joinToString(",") { it.toArgb().toString() }
        draftPreferences.edit()
            .putString("draft_pixels", serializedPixels)
            .apply()

        if (showMessage) {
            Toast.makeText(context, "تم حفظ مسودة السكن على هذا الجهاز", Toast.LENGTH_SHORT).show()
        }
    }

    val undoHistory = remember { mutableStateListOf<List<Color>>() }
    val redoHistory = remember { mutableStateListOf<List<Color>>() }

    val palette = listOf(
        Color.Black,
        Color.White,
        Color.Red,
        Color.Blue,
        Color.Green,
        Color.Yellow,
        Color(0xFFFF9800),
        Color(0xFF9C27B0),
        Color(0xFF795548),
        Color(0xFF00BCD4),
        Color(0xFFFF80AB),
        Color(0xFF607D8B)
    )

    var selectedColor by remember { mutableStateOf(Color.Black) }
    var drawMode by remember { mutableStateOf(true) }
    var eraser by remember { mutableStateOf(false) }
    var mirror by remember { mutableStateOf(false) }

    fun saveUndo() {
        if (undoHistory.size >= 50) {
            undoHistory.removeAt(0)
        }
        undoHistory.add(pixels.toList())
        redoHistory.clear()
    }

    fun undo() {
        if (undoHistory.isNotEmpty()) {
            if (redoHistory.size >= 50) {
                redoHistory.removeAt(0)
            }
            redoHistory.add(pixels.toList())
            val previous = undoHistory.removeAt(undoHistory.lastIndex)
            for (i in pixels.indices) {
                pixels[i] = previous[i]
            }
            saveDraft()
        }
    }

    fun redo() {
        if (redoHistory.isNotEmpty()) {
            if (undoHistory.size >= 50) {
                undoHistory.removeAt(0)
            }
            undoHistory.add(pixels.toList())
            val next = redoHistory.removeAt(redoHistory.lastIndex)
            for (i in pixels.indices) {
                pixels[i] = next[i]
            }
            saveDraft()
        }
    }

    fun paintAt(position: Offset, width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return

        val column = (position.x / width * 64).toInt().coerceIn(0, 63)
        val row = (position.y / height * 64).toInt().coerceIn(0, 63)
        val color = if (eraser) Color.Transparent else selectedColor

        pixels[row * 64 + column] = color

        if (mirror) {
            val oppositeColumn = 63 - column
            pixels[row * 64 + oppositeColumn] = color
        }
    }

    fun correctSymmetry() {
        saveUndo()
        for (row in 0 until 64) {
            for (column in 0 until 32) {
                val left = pixels[row * 64 + column]
                pixels[row * 64 + (63 - column)] = left
            }
        }
        saveDraft()
    }

    fun clearAll() {
        saveUndo()
        for (i in pixels.indices) {
            pixels[i] = Color.Transparent
        }
        saveDraft()
    }

    fun savePng() {
        saveDraft()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(context, "حفظ الصور يتطلب Android 10 أو أحدث", Toast.LENGTH_LONG).show()
            return
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "MCLegend_Skin_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MCLegend")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)

        if (imageUri == null) {
            Toast.makeText(context, "تعذر إنشاء ملف الصورة", Toast.LENGTH_LONG).show()
            return
        }

        val bitmap = Bitmap.createBitmap(
            pixels.map { it.toArgb() }.toIntArray(),
            64,
            64,
            Bitmap.Config.ARGB_8888
        )

        try {
            val output = resolver.openOutputStream(imageUri)
                ?: error("تعذر فتح ملف الصورة")

            output.use {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) {
                    error("تعذر حفظ الصورة")
                }
            }

            val completed = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            resolver.update(imageUri, completed, null, null)

            Toast.makeText(context, "تم حفظ السكن في Pictures/MCLegend", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            resolver.delete(imageUri, null, null)
            Toast.makeText(context, "فشل حفظ السكن: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            bitmap.recycle()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "🎨 محرر السكنات",
            color = Color(0xFFFFC857),
            fontSize = 23.sp
        )

        Text(
            "لوحة رسم 64 × 64 بكسل",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color(0xFF202A25))
                .pointerInput(eraser, selectedColor, mirror) {
                    detectTapGestures { position ->
                        saveUndo()
                        paintAt(
                            position,
                            size.width.toFloat(),
                            size.height.toFloat()
                        )
                        saveDraft()
                    }
                }
                .pointerInput(eraser, selectedColor, mirror) {
                    var touched = false
                    detectDragGestures(
                        onDragStart = { position ->
                            touched = true
                            saveUndo()
                            paintAt(
                                position,
                                size.width.toFloat(),
                                size.height.toFloat()
                            )
                        },
                        onDrag = { change, _ ->
                            paintAt(
                                change.position,
                                size.width.toFloat(),
                                size.height.toFloat()
                            )
                        },
                        onDragEnd = {
                            touched = false
                            saveDraft()
                        },
                        onDragCancel = {
                            touched = false
                            saveDraft()
                        }
                    )
                }
        ) {
            val cellWidth = size.width / 64f
            val cellHeight = size.height / 64f

            for (row in 0 until 64) {
                for (column in 0 until 64) {
                    val index = row * 64 + column
                    val color = pixels[index]

                    if (color.alpha > 0f) {
                        drawRect(
                            color = color,
                            topLeft = Offset(
                                column * cellWidth,
                                row * cellHeight
                            ),
                            size = Size(cellWidth, cellHeight)
                        )
                    } else if ((row + column) % 2 == 0) {
                        drawRect(
                            color = Color(0xFF29362F),
                            topLeft = Offset(
                                column * cellWidth,
                                row * cellHeight
                            ),
                            size = Size(cellWidth, cellHeight)
                        )
                    }
                }
            }

            for (i in 0..64) {
                val x = i * cellWidth
                val y = i * cellHeight

                drawLine(
                    color = Color(0x553F5147),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 0.5f
                )

                drawLine(
                    color = Color(0x553F5147),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.5f
                )
            }
        }


        val previewPixels = pixels.toList()
        val previewBitmap = remember(previewPixels) {
            Bitmap.createBitmap(
                previewPixels.map { it.toArgb() }.toIntArray(),
                64,
                64,
                Bitmap.Config.ARGB_8888
            )
        }

        DisposableEffect(previewBitmap) {
            onDispose {
                if (!previewBitmap.isRecycled) {
                    previewBitmap.recycle()
                }
            }
        }

        Text(
            "معاينة السكن ثلاثية الأبعاد",
            color = Color.White,
            fontSize = 16.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = rememberSoundClick({ drawMode = true }),
                modifier = Modifier.weight(1f),
                enabled = !drawMode
            ) {
                Text("🎨 وضع الرسم")
            }
            OutlinedButton(
                onClick = rememberSoundClick({ drawMode = false }),
                modifier = Modifier.weight(1f),
                enabled = drawMode
            ) {
                Text("🔄 وضع التدوير")
            }
        }

        Skin3DPreview(
            bitmap = previewBitmap,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            drawMode = drawMode,
            onStrokeStart = { saveUndo() },
            onPixelPaint = { x, y ->
                val color = if (eraser) Color.Transparent else selectedColor
                pixels[y * 64 + x] = color
                if (mirror) pixels[y * 64 + (63 - x)] = color
            },
            onStrokeEnd = { saveDraft() }
        )

        Text("لوحة الألوان", color = Color.White, fontSize = 16.sp)

        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (column in 0 until 6) {
                    val color = palette[row * 6 + column]

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .background(
                                color,
                                RoundedCornerShape(7.dp)
                            )
                            .clickable {
                                selectedColor = color
                                eraser = false
                            }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = rememberSoundClick({ undo() }),
                modifier = Modifier.weight(1f),
                enabled = undoHistory.isNotEmpty()
            ) {
                Text("↶ تراجع")
            }

            OutlinedButton(
                onClick = rememberSoundClick({ redo() }),
                modifier = Modifier.weight(1f),
                enabled = redoHistory.isNotEmpty()
            ) {
                Text("↷ إعادة")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = rememberSoundClick({ eraser = !eraser }),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (eraser) "الممحاة مفعّلة" else "الممحاة")
            }

            Button(
                onClick = rememberSoundClick({ mirror = !mirror }),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (mirror) "التماثل مفعّل" else "الرسم المتماثل")
            }
        }

        Button(
            onClick = rememberSoundClick({ correctSymmetry() }),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تصحيح التماثل تلقائيًا")
        }

        OutlinedButton(
            onClick = rememberSoundClick({ clearAll() }),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("مسح اللوحة بالكامل")
        }

        OutlinedButton(
            onClick = rememberSoundClick({ saveDraft(showMessage = true) }),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("حفظ المسودة")
        }

        Button(
            onClick = rememberSoundClick({ savePng() }),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("💾 حفظ السكن PNG")
        }

        Text(
            "تُحفظ المسودة تلقائيًا على هذا الجهاز بعد الرسم أو التعديل، " +
                "وتعود عند فتح المحرر مرة أخرى. التراجع والإعادة يحفظان آخر 50 عملية.",
            color = Color.LightGray,
            fontSize = 12.sp
        )
    }
}
