package com.legend.mc

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ResourcePack(
    val name: String,
    val description: String,
    val version: String,
    val category: String,
    val url: String
)

@Composable
fun ResourcesScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    val packs = listOf(
        ResourcePack(
            "Ultimate Night Vision",
            "تحسين الرؤية في الكهوف والمناطق المظلمة دون جرعات أو أوامر.",
            "26.60",
            "تحسين الرؤية",
            "https://www.curseforge.com/minecraft-bedrock/texture-packs/ultimate-night-vision"
        ),
        ResourcePack(
            "Glowing Ores",
            "إبراز الخامات وإظهارها بتوهج يساعدك أثناء التعدين والاستكشاف.",
            "26.60",
            "الخامات",
            "https://www.curseforge.com/minecraft-bedrock/texture-packs/glowing-ores-voxen-2"
        ),
        ResourcePack(
            "Bare Bones & Stuff",
            "مظهر مستوحى من مقاطع Minecraft، ويتطلب حزم Actions & Stuff وBare Bones.",
            "26.50+",
            "تحسين المظهر",
            "https://www.curseforge.com/minecraft-bedrock/texture-packs/barebonesnstuff"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B100E))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("العودة إلى المزيد")
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "🧱 مكتبة حزم الموارد",
            color = Color(0xFFFFC857),
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "حزم موارد Minecraft Bedrock",
            color = Color(0xFFB8C5BD),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF17251E)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                "اختر الحزمة لفتح صفحتها الأصلية وتنزيل ملفها. تحقق من توافق الإصدار قبل التثبيت.",
                color = Color.White,
                modifier = Modifier.padding(14.dp),
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        packs.forEach { pack ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF17251E)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        pack.name,
                        color = Color(0xFFFFC857),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        pack.description,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "التصنيف: ${pack.category}",
                        color = Color(0xFF8FE0AE),
                        fontSize = 13.sp
                    )

                    Text(
                        "إصدارات مدرجة: ${pack.version}",
                        color = Color(0xFFB8C5BD),
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(pack.url)
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16834A)
                        )
                    ) {
                        Text("فتح صفحة التنزيل")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
