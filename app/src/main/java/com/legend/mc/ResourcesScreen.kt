package com.legend.mc

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ResourcePack(
    val name: String,
    val description: String,
    val category: String,
    val url: String
)

private fun resourceEnglishCategory(category: String): String = when (category) {
    "الكل" -> "All"
    "تحسين الرؤية" -> "Vision Enhancement"
    "الخامات" -> "Ores"
    "تحسين المظهر" -> "Visual Enhancement"
    else -> category
}

private fun resourceEnglishDescription(name: String): String = when (name) {
    "Ultimate Night Vision" ->
        "Improves visibility in caves and dark areas without potions or commands."
    "Glowing Ores" ->
        "Highlights ores with a glow to help you while mining and exploring."
    "Bare Bones & Stuff" ->
        "A visual style inspired by Minecraft videos. Requires Actions & Stuff and Bare Bones packs."
    else -> ""
}

private fun resourceUi(arabic: String, english: String, language: String): String =
    if (language == "en") english else arabic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0]?.language ?: "ar"
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }

    val packs = remember {
        listOf(
            ResourcePack(
                name = "Ultimate Night Vision",
                description = "تحسين الرؤية في الكهوف والمناطق المظلمة دون جرعات أو أوامر.",
                category = "تحسين الرؤية",
                url = "https://www.curseforge.com/minecraft-bedrock/texture-packs/ultimate-night-vision"
            ),
            ResourcePack(
                name = "Glowing Ores",
                description = "إبراز الخامات وإظهارها بتوهج يساعدك أثناء التعدين والاستكشاف.",
                category = "الخامات",
                url = "https://www.curseforge.com/minecraft-bedrock/texture-packs/glowing-ores-voxen-2"
            ),
            ResourcePack(
                name = "Bare Bones & Stuff",
                description = "مظهر مستوحى من مقاطع Minecraft، ويتطلب حزم Actions & Stuff وBare Bones.",
                category = "تحسين المظهر",
                url = "https://www.curseforge.com/minecraft-bedrock/texture-packs/barebonesnstuff"
            )
        )
    }

    val categories = listOf("الكل") + packs.map { it.category }.distinct()
    val filteredPacks = packs.filter { pack ->
        val matchesCategory = selectedCategory == "الكل" || pack.category == selectedCategory
        val query = searchQuery.trim()
        val matchesSearch = query.isEmpty() ||
            pack.name.contains(query, ignoreCase = true) ||
            (if (language == "en") resourceEnglishDescription(pack.name).ifBlank { pack.description } else pack.description).contains(query, ignoreCase = true) ||
            resourceEnglishDescription(pack.name).contains(query, ignoreCase = true) ||
            pack.category.contains(query, ignoreCase = true) ||
            resourceEnglishCategory(pack.category).contains(query, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B100E))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        OutlinedButton(
            onClick = rememberSoundClick(onBack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(resourceUi("العودة إلى المزيد", "Back to More", language))
        }

        Spacer(Modifier.height(18.dp))

        Text(
            resourceUi("🧱 مكتبة حزم الموارد", "🧱 Resource Pack Library", language),
            color = Color(0xFFFFC857),
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            resourceUi("حزم موارد Minecraft Bedrock", "Minecraft Bedrock Resource Packs", language),
            color = Color(0xFFB8C5BD),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17251E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                resourceUi("اختر الحزمة لفتح صفحتها الأصلية. التنزيل والتثبيت يتمان من المصدر الخارجي، وتأكد من توافق الحزمة مع إصدار Minecraft Bedrock لديك قبل تثبيتها.", "Select a pack to open its original page. Downloading and installation are handled by the external source. Check that the pack is compatible with your Minecraft Bedrock version before installing it.", language),
                color = Color.White,
                modifier = Modifier.padding(14.dp),
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(resourceUi("ابحث عن حزمة موارد", "Search resource packs", language)) },
            placeholder = { Text(resourceUi("الاسم أو الوصف أو التصنيف", "Name, description, or category", language)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF00C878),
                unfocusedBorderColor = Color(0xFF607067),
                focusedLabelColor = Color(0xFF00C878),
                unfocusedLabelColor = Color(0xFFB8C5BD),
                cursorColor = Color(0xFF00C878)
            )
        )

        Spacer(Modifier.height(10.dp))

        Text(
            resourceUi("التصنيفات", "Categories", language),
            color = Color(0xFFFFC857),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(6.dp))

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
                    label = { Text(if (language == "en") resourceEnglishCategory(category) else category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF176B43),
                        selectedLabelColor = Color.White,
                        labelColor = Color(0xFFB8C5BD)
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filteredPacks.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF17251E)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    resourceUi("لا توجد حزم تطابق بحثك. جرّب كلمة أخرى أو اختر تصنيف الكل.", "No packs match your search. Try another word or select All.", language),
                    color = Color.White,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp
                )
            }
        } else {
            filteredPacks.forEach { pack ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF17251E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            pack.name,
                            color = Color(0xFFFFC857),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(7.dp))

                        Text(
                            if (language == "en") resourceEnglishDescription(pack.name).ifBlank { pack.description } else pack.description,
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            resourceUi("التصنيف: ${pack.category}", "Category: ${resourceEnglishCategory(pack.category)}", language),
                            color = Color(0xFF8FE0AE),
                            fontSize = 13.sp
                        )

                        Text(
                            resourceUi("التوافق: تحقق من صفحة الحزمة لمعرفة الإصدارات المدعومة.", "Compatibility: Check the pack page for supported versions.", language),
                            color = Color(0xFFB8C5BD),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = rememberSoundClick({
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(pack.url))
                                    context.startActivity(intent)
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(
                                        context,
                                        resourceUi("لا يوجد تطبيق لفتح الرابط. ثبّت متصفحًا ثم حاول مجددًا.", "No app is available to open this link. Install a browser and try again.", language),
                                        Toast.LENGTH_LONG
                                    ).show()
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        resourceUi("تعذّر فتح صفحة الحزمة. حاول مرة أخرى.", "Could not open the pack page. Please try again.", language),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16834A))
                        ) {
                            Text(resourceUi("فتح صفحة الحزمة", "Open Pack Page", language))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
