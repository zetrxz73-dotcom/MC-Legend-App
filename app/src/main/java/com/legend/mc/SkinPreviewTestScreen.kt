package com.legend.mc

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SkinPreviewTestScreen() {
    val context = LocalContext.current

    val bitmap = remember(context) {
        runCatching {
            context.assets.open("skin_test/test_skin.png").use { stream ->
                BitmapFactory.decodeStream(stream)
            }?.also { image ->
                if (image.width != 64 || image.height != 64) {
                    image.recycle()
                    error("Skin image must be 64x64")
                }
            }
        }.getOrNull()
    }

    DisposableEffect(bitmap) {
        onDispose {
            if (bitmap != null && !bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "اختبار السكن ثلاثي الأبعاد",
            color = Color(0xFFFFC857),
            fontSize = 21.sp
        )

        Text(
            "حرّك إصبعك أفقيًا لتدوير الشخصية.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        if (bitmap != null) {
            Skin3DPreview(
                bitmap = bitmap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
            )
            Text(
                "الصورة: 64×64 | PNG | RGBA",
                color = Color(0xFF00C878)
            )
        } else {
            Text(
                "تعذر تحميل صورة الاختبار أو أن أبعادها غير صحيحة.",
                color = Color.Red
            )
        }
    }
}
