package com.legend.mc

import android.content.Intent
import android.graphics.BitmapFactory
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
                    "العودة إلى المزيد"
                } else {
                    "العودة إلى السكنات"
                }
            )
        }

        Text(
            "استوديو السكنات",
            color = Color(0xFFFFC857),
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )

        when (page) {
            "library" -> SkinLibraryContent()

            "studio" -> {
                Text(
                    "صناعة السكنات",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                SkinEditorScreen()
            }

            else -> {
                Text(
                    "اختر ما تريد فعله",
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
                            "🎭 مكتبة السكنات",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "تصفح 20 سكنًا جاهزًا واختر مظهر شخصيتك.",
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
                            Text("فتح المكتبة", color = Color.Black)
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
                            "🎨 استوديو التصميم",
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "اصنع سكنك الخاص وعدّل ألوانه بنفسك.",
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
                            Text("ابدأ التصميم", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinLibraryContent() {
    val context = LocalContext.current

    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf("الكل")
    }
    var selectedSkin by remember {
        mutableStateOf<SkinItem?>(null)
    }

    val categories = listOf(
        "الكل",
        "محاربون",
        "نينجا",
        "مستقبلي",
        "شخصيات",
        "خيالي"
    )

    val filteredSkins = skinItems.filter { skin ->
        val matchesSearch = skin.name.contains(
            search.trim(),
            ignoreCase = true
        )
        val matchesCategory =
            selectedCategory == "الكل" ||
                skin.category == selectedCategory

        matchesSearch && matchesCategory
    }

    Text(
        "مكتبة السكنات",
        color = Color.White,
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold
    )

    Text(
        "20 سكنًا جاهزًا داخل التطبيق، ويمكن تصفحها دون إنترنت.",
        color = Color.LightGray,
        fontSize = 14.sp
    )

    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("ابحث عن سكن") },
        placeholder = { Text("اكتب اسم السكن") }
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
                label = { Text(category) }
            )
        }
    }

    Text(
        "النتائج: ${filteredSkins.size} من 20",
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
                    onPreview = { selectedSkin = skin }
                )
            }

            if (rowSkins.size == 1) {
                Spacer(Modifier.weight(1f))
            }
        }
    }

    if (filteredSkins.isEmpty()) {
        Text(
            "لم نعثر على سكن بهذا الاسم.",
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
                "هل تريد سكنات أكثر؟",
                color = Color(0xFFFFC857),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(
                "افتح The Skindex للبحث عن آلاف سكنات Minecraft.",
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
                Text("فتح The Skindex", color = Color.Black)
            }
        }
    }

    selectedSkin?.let { skin ->
        AlertDialog(
            onDismissRequest = { selectedSkin = null },
            title = {
                Text(skin.name)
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
                        "التصنيف: ${skin.category}",
                        color = Color.Gray
                    )

                    Text(
                        "ملف PNG بمقاس 64×64",
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = rememberSoundClick({ selectedSkin = null })
                ) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun SkinLibraryCard(
    skin: SkinItem,
    modifier: Modifier = Modifier,
    onPreview: () -> Unit
) {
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
                skin.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Text(
                skin.category,
                color = Color.LightGray,
                fontSize = 11.sp
            )

            OutlinedButton(
                onClick = rememberSoundClick(onPreview),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("معاينة")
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
            "تعذر تحميل الصورة",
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
