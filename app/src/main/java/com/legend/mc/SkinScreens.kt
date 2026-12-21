package com.legend.mc

import android.content.Intent
import android.content.Context
import android.content.ContentValues
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SkinItem(
    val name: String,
    val file: String,
    val category: String
)

private val skinItems = listOf(
    SkinItem("فارس الزمرد", "01_emerald_knight.png", "محاربون"),
    SkinItem("نينجا الظلال", "02_shadow_ninja.png", "نينجا"),
    SkinItem("الأمير الأزرق", "03_royal_blue.png", "محاربون"),
    SkinItem("المحارب القرمزي", "04_crimson_warrior.png", "محاربون"),
    SkinItem("مستكشف القطب", "05_arctic_explorer.png", "خيالي"),
    SkinItem("حارس الصحراء", "06_desert_ranger.png", "خيالي"),
    SkinItem("سايبر أخضر", "07_cyber_green.png", "مستقبلي"),
    SkinItem("سايبر بنفسجي", "08_cyber_purple.png", "مستقبلي"),
    SkinItem("حارس الحمم", "09_lava_guard.png", "خيالي"),
    SkinItem("ساحر الجليد", "10_ice_mage.png", "خيالي"),
    SkinItem("كشاف الغابة", "11_forest_scout.png", "شخصيات"),
    SkinItem("البطل الذهبي", "12_golden_hero.png", "محاربون"),
    SkinItem("قرصان المحيط", "13_ocean_pirate.png", "شخصيات"),
    SkinItem("النجمة الوردية", "14_pink_star.png", "شخصيات"),
    SkinItem("المتسلل البنفسجي", "15_violet_rogue.png", "نينجا"),
    SkinItem("روبوت النواة", "16_robot_core.png", "مستقبلي"),
    SkinItem("مسافر الغروب", "17_sunset_traveler.png", "شخصيات"),
    SkinItem("حارس القمر", "18_moon_guard.png", "نينجا"),
    SkinItem("صياد السموم", "19_toxic_hunter.png", "نينجا"),
    SkinItem("قائد العاصفة", "20_storm_captain.png", "مستقبلي")
)

private fun skinEnglishName(name: String): String = when (name) {
    "فارس الزمرد" -> "Emerald Knight"
    "نينجا الظلال" -> "Shadow Ninja"
    "الأمير الأزرق" -> "Blue Prince"
    "المحارب القرمزي" -> "Crimson Warrior"
    "مستكشف القطب" -> "Arctic Explorer"
    "حارس الصحراء" -> "Desert Ranger"
    "سايبر أخضر" -> "Green Cyber"
    "سايبر بنفسجي" -> "Purple Cyber"
    "حارس الحمم" -> "Lava Guard"
    "ساحر الجليد" -> "Ice Mage"
    "كشاف الغابة" -> "Forest Scout"
    "البطل الذهبي" -> "Golden Hero"
    "قرصان المحيط" -> "Ocean Pirate"
    "النجمة الوردية" -> "Pink Star"
    "المتسلل البنفسجي" -> "Violet Rogue"
    "روبوت النواة" -> "Core Robot"
    "مسافر الغروب" -> "Sunset Traveler"
    "حارس القمر" -> "Moon Guard"
    "صياد السموم" -> "Toxic Hunter"
    "قائد العاصفة" -> "Storm Captain"
    else -> name
}

private fun skinEnglishCategory(category: String): String = when (category) {
    "الكل" -> "All"
    "المحفوظة" -> "Saved"
    "محاربون" -> "Warriors"
    "نينجا" -> "Ninja"
    "مستقبلي" -> "Futuristic"
    "شخصيات" -> "Characters"
    "خيالي" -> "Fantasy"
    else -> category
}

@Composable
private fun skinUi(arabic: String, english: String): String {
    val language = LocalConfiguration.current.locales[0]?.language ?: "ar"
    return if (language == "en") english else arabic
}

@Composable
internal fun SkinHubScreen(onBack: () -> Unit) {
    var page by rememberSaveable { mutableStateOf("home") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B100E))
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(
            onClick = rememberSoundClick({
                if (page == "home") {
                    onBack()
                } else {
                    page = "home"
                }
            }),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (page == "home") {
                    skinUi("العودة إلى المزيد", "Back to More")
                } else {
                    skinUi("العودة إلى السكنات", "Back to Skins")
                }
            )
        }

        Text(
            skinUi("استوديو السكنات", "Skin Studio"),
            color = Color(0xFFFFC857),
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )

        when (page) {
            "library" -> SkinLibraryContent()

            "studio" -> {
                Text(
                    skinUi("صناعة السكنات", "Skin Creation"),
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                SkinEditorScreen()
            }

            "preview_test" -> SkinPreviewTestScreen()

            else -> {
                Text(
                    skinUi("اختر ما تريد فعله", "Choose what you want to do"),
                    color = Color.White,
                    fontSize = 17.sp
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF17221C)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            skinUi("🎭 مكتبة السكنات", "🎭 Skin Library"),
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            skinUi("تصفح 20 سكنًا جاهزًا واختر مظهر شخصيتك.", "Browse 20 ready-made skins and choose your character appearance."),
                            color = Color.LightGray
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = rememberSoundClick({ page = "library" }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00C878)
                            )
                        ) {
                            Text(skinUi("فتح المكتبة", "Open Library"), color = Color.Black)
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF17221C)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            skinUi("🧪 اختبار المجسم ثلاثي الأبعاد", "🧪 3D Preview Test"),
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            skinUi(
                                "اختبر ظهور السكن ودوران الشخصية دون تغيير المحرر.",
                                "Test the skin texture and character rotation without changing the editor."
                            ),
                            color = Color.LightGray
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = rememberSoundClick({ page = "preview_test" }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00C878)
                            )
                        ) {
                            Text(
                                skinUi("فتح الاختبار", "Open Test"),
                                color = Color.Black
                            )
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF17221C)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            skinUi("🎨 استوديو التصميم", "🎨 Design Studio"),
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            skinUi("اصنع سكنك الخاص وعدّل ألوانه بنفسك.", "Create your own skin and customize its colors."),
                            color = Color.LightGray
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = rememberSoundClick({ page = "studio" }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFC857)
                            )
                        ) {
                            Text(skinUi("ابدأ التصميم", "Start Designing"), color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}


private fun exportLibrarySkin(context: Context, skin: SkinItem, language: String) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        Toast.makeText(
            context,
            if (language == "en") "Export requires Android 10 or newer"
            else "تصدير الصور يتطلب Android 10 أو أحدث",
            Toast.LENGTH_LONG
        ).show()
        return
    }

    var imageUri: Uri? = null
    var bitmap: android.graphics.Bitmap? = null

    try {
        bitmap = context.assets.open("skins/${skin.file}").use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Unable to decode skin image")

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "MCLegend_${skin.file}")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MCLegend")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Unable to create image file")

        resolver.openOutputStream(imageUri!!).use { output ->
            requireNotNull(output) { "Unable to open image file" }
            check(bitmap!!.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output)) {
                "Unable to export PNG"
            }
        }

        val completed = ContentValues().apply {
            put(MediaStore.Images.Media.IS_PENDING, 0)
        }
        resolver.update(imageUri!!, completed, null, null)

        Toast.makeText(
            context,
            if (language == "en") "Skin exported to Pictures/MCLegend"
            else "تم تصدير السكن إلى Pictures/MCLegend",
            Toast.LENGTH_LONG
        ).show()
    } catch (error: Exception) {
        imageUri?.let { context.contentResolver.delete(it, null, null) }
        Toast.makeText(
            context,
            if (language == "en") "Skin export failed: ${error.message}"
            else "فشل تصدير السكن: ${error.message}",
            Toast.LENGTH_LONG
        ).show()
    } finally {
        bitmap?.recycle()
    }
}

@Composable
private fun SkinLibraryContent() {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0]?.language ?: "ar"
    val savedPreferences = remember(context) {
        context.getSharedPreferences("mc_legend_skin_library", Context.MODE_PRIVATE)
    }
    var savedSkins by remember {
        mutableStateOf(savedPreferences.getStringSet("saved_skins", emptySet())?.toSet() ?: emptySet())
    }
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf("الكل")
    }
    var selectedSkin by remember {
        mutableStateOf<SkinItem?>(null)
    }

    val categories = listOf(
        "الكل",
        "المحفوظة",
        "محاربون",
        "نينجا",
        "مستقبلي",
        "شخصيات",
        "خيالي"
    )

    val filteredSkins = skinItems.filter { skin ->
        val query = search.trim()
        val matchesSearch = skin.name.contains(query, ignoreCase = true) ||
            skinEnglishName(skin.name).contains(query, ignoreCase = true)
        val matchesCategory = when (selectedCategory) {
            "الكل" -> true
            "المحفوظة" -> skin.file in savedSkins
            else -> skin.category == selectedCategory
        }

        matchesSearch && matchesCategory
    }

    Text(
        skinUi("مكتبة السكنات", "Skin Library"),
        color = Color.White,
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold
    )

    Text(
        skinUi("20 سكنًا جاهزًا داخل التطبيق، ويمكن تصفحها دون إنترنت.", "20 ready-made skins included in the app, available offline."),
        color = Color.LightGray,
        fontSize = 14.sp
    )

    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(skinUi("ابحث عن سكن", "Search skins")) },
        placeholder = { Text(skinUi("اكتب اسم السكن", "Enter a skin name")) }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = rememberSoundClick({ selectedCategory = category }),
                label = { Text(if (language == "en") skinEnglishCategory(category) else category) }
            )
        }
    }

    Text(
        skinUi("النتائج: ${filteredSkins.size} من 20", "Results: ${filteredSkins.size} of 20"),
        color = Color(0xFFFFC857),
        fontWeight = FontWeight.Bold
    )

    filteredSkins.chunked(2).forEach { rowSkins ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rowSkins.forEach { skin ->
                SkinLibraryCard(
                    skin = skin,
                    modifier = Modifier.weight(1f),
                    onPreview = { selectedSkin = skin },
                    isSaved = skin.file in savedSkins,
                    onToggleSave = {
                        val updated = savedSkins.toMutableSet()
                        if (!updated.add(skin.file)) updated.remove(skin.file)
                        savedPreferences.edit().putStringSet("saved_skins", updated).apply()
                        savedSkins = updated
                    },
                    onExport = { exportLibrarySkin(context, skin, language) }
                )
            }

            if (rowSkins.size == 1) {
                Spacer(Modifier.weight(1f))
            }
        }
    }

    if (filteredSkins.isEmpty()) {
        Text(
            skinUi("لم نعثر على سكن بهذا الاسم.", "No skins found with this name."),
            color = Color.LightGray
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF17221C)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                skinUi("هل تريد سكنات أكثر؟", "Want more skins?"),
                color = Color(0xFFFFC857),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(
                skinUi("افتح The Skindex للبحث عن آلاف سكنات Minecraft.", "Visit The Skindex to browse thousands of Minecraft skins."),
                color = Color.LightGray
            )

            Button(
                onClick = rememberSoundClick({
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.minecraftskins.com/")
                    )
                    context.startActivity(intent)
                }),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00C878)
                )
            ) {
                Text(skinUi("فتح The Skindex", "Open The Skindex"), color = Color.Black)
            }
        }
    }

    selectedSkin?.let { skin ->
        AlertDialog(
            onDismissRequest = { selectedSkin = null },
            title = {
                Text(if (language == "en") skinEnglishName(skin.name) else skin.name)
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkinPreviewImage(
                        file = skin.file,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )

                    Text(
                        skinUi("التصنيف: ${skin.category}", "Category: ${skinEnglishCategory(skin.category)}"),
                        color = Color.Gray
                    )

                    Text(
                        skinUi("ملف PNG بمقاس 64×64", "64×64 PNG file"),
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = rememberSoundClick({ selectedSkin = null })
                ) {
                    Text(skinUi("إغلاق", "Close"))
                }
            }
        )
    }
}

@Composable
private fun SkinLibraryCard(
    skin: SkinItem,
    modifier: Modifier = Modifier,
    onPreview: () -> Unit,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onExport: () -> Unit
) {
    val language = LocalConfiguration.current.locales[0]?.language ?: "ar"

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF17221C)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            SkinPreviewImage(
                file = skin.file,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Text(
                if (language == "en") skinEnglishName(skin.name) else skin.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Text(
                if (language == "en") skinEnglishCategory(skin.category) else skin.category,
                color = Color.LightGray,
                fontSize = 11.sp
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = rememberSoundClick(onToggleSave),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (isSaved) skinUi("إلغاء الحفظ", "Unsave")
                        else skinUi("حفظ", "Save")
                    )
                }

                OutlinedButton(
                    onClick = rememberSoundClick(onExport),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(skinUi("تصدير", "Export"))
                }
            }

            OutlinedButton(
                onClick = rememberSoundClick(onPreview),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(skinUi("معاينة", "Preview"))
            }
        }
    }
}

@Composable
private fun SkinPreviewImage(
    file: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bitmap: ImageBitmap? = remember(file) {
        runCatching {
            context.assets.open("skins/$file").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = file,
            modifier = modifier
                .background(
                    Color(0xFF26352D),
                    RoundedCornerShape(10.dp)
                )
                .padding(5.dp),
            contentScale = ContentScale.Fit
        )
    } else {
        Text(
            skinUi("تعذر تحميل الصورة", "Unable to load image"),
            color = Color.LightGray,
            modifier = modifier
                .background(
                    Color(0xFF26352D),
                    RoundedCornerShape(10.dp)
                )
                .padding(8.dp)
        )
    }
}
