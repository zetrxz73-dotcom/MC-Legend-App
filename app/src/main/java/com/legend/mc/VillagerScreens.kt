package com.legend.mc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class FarmerTrade(
    val slot: Int,
    val playerGives: String,
    val playerGets: String,
    val probability: String,
    val maxUses: Int,
    val villagerXp: Int
)

private val farmerLevels = listOf(
    "مبتدئ",
    "متدرب",
    "رحّالة",
    "خبير",
    "أستاذ"
)

private val farmerTrades = listOf(
    listOf(
        FarmerTrade(1, "20 قمح", "زمرد واحد", "25%", 16, 2),
        FarmerTrade(1, "26 بطاطس", "زمرد واحد", "25%", 16, 2),
        FarmerTrade(1, "22 جزرة", "زمرد واحد", "25%", 16, 2),
        FarmerTrade(1, "15 شمندر", "زمرد واحد", "25%", 16, 2),
        FarmerTrade(2, "زمرد واحد", "6 أرغفة خبز", "100%", 16, 1)
    ),
    listOf(
        FarmerTrade(3, "6 قرع", "زمرد واحد", "100%", 12, 10),
        FarmerTrade(4, "زمرد واحد", "4 فطائر قرع", "50%", 12, 5),
        FarmerTrade(4, "زمرد واحد", "4 تفاحات", "50%", 16, 5)
    ),
    listOf(
        FarmerTrade(5, "4 بطيخ", "زمرد واحد", "100%", 12, 20),
        FarmerTrade(6, "3 زمردات", "18 قطعة بسكويت", "100%", 12, 10)
    ),
    listOf(
        FarmerTrade(7, "زمرد واحد", "حساء مريب", "100%", 12, 15),
        FarmerTrade(8, "زمرد واحد", "كعكة واحدة", "100%", 12, 15)
    ),
    listOf(
        FarmerTrade(9, "3 زمردات", "3 جزرات ذهبية", "50%", 12, 30),
        FarmerTrade(9, "4 زمردات", "3 شرائح بطيخ لامعة", "50%", 12, 30)
    )
)

@Composable
fun FarmerTradeScreen(onBack: () -> Unit) {
    var selectedLevel by remember { mutableIntStateOf(0) }

    val gold = Color(0xFFFFC857)
    val green = Color(0xFF087F5B)
    val cardColor = Color(0xFF17251E)
    val white = Color(0xFFF4F4F4)
    val gray = Color(0xFFB0B8B2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080D0A))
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
            "MC LEGEND",
            color = gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            "🌾 تجارة القروي المزارع",
            color = white,
            fontSize = 20.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
        )

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = cardColor
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "معلومات المهنة",
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "محطة العمل: السمّادة (Composter)",
                    color = white
                )

                Text(
                    "الإصدار المعتمد: Minecraft Bedrock",
                    color = white
                )

                Text(
                    "عدد المستويات: 5 مستويات",
                    color = white
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "اختر مستوى المزارع",
            color = gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        farmerLevels.forEachIndexed { index, level ->
            val selected = selectedLevel == index

            Button(
                onClick = {
                    selectedLevel = index
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) green else cardColor,
                    contentColor = white
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "المستوى ${index + 1} - $level",
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "صفقات المستوى: ${farmerLevels[selectedLevel]}",
            color = gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "العروض الممكنة لهذا المستوى",
            color = gray,
            fontSize = 13.sp,
            modifier = Modifier.padding(
                top = 5.dp,
                bottom = 10.dp
            )
        )

        farmerTrades[selectedLevel].forEachIndexed { index, trade ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(
                        "الصفقة ${index + 1}",
                        color = gold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "أنت تعطي: ${trade.playerGives}",
                        color = white,
                        fontSize = 15.sp
                    )

                    Text(
                        "أنت تحصل على: ${trade.playerGets}",
                        color = white,
                        fontSize = 15.sp
                    )

                    Text(
                        "خانة العرض: ${trade.slot}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        "احتمال اختيار العرض: ${trade.probability}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        "عدد الاستخدامات قبل نفاد المخزون: ${trade.maxUses}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        "خبرة القروي من الصفقة: ${trade.villagerXp}",
                        color = gray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = cardColor
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(15.dp)) {
                Text(
                    "ملاحظات مهمة",
                    color = gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "• بعض الصفقات تظهر عشوائيًا عند إنشاء عروض القروي.",
                    color = white
                )

                Text(
                    "• فتح المستويات التالية يحتاج إلى إتمام الصفقات.",
                    color = white
                )

                Text(
                    "• قد تتغير الأسعار بسبب عوامل اللعبة والخصومات.",
                    color = white
                )

                Text(
                    "• هذه بيانات العروض الأساسية وليست ضمانًا لظهور كل صفقة.",
                    color = white
                )
            }
        }

        Spacer(Modifier.height(25.dp))
    }
}

// بيانات المهن الإضافية - Minecraft Bedrock
private data class VillagerLevelTrades(
    val name: String,
    val trades: List<String>
)

@Composable
private fun VillagerGuideScreen(
    title: String,
    workstation: String,
    levels: List<VillagerLevelTrades>,
    onBack: () -> Unit
) {
    var selectedLevel by remember { mutableIntStateOf(0) }

    val gold = Color(0xFFFFC857)
    val green = Color(0xFF087F5B)
    val cardColor = Color(0xFF17251E)
    val white = Color(0xFFF4F4F4)
    val gray = Color(0xFFB0B8B2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080D0A))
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
            "MC LEGEND",
            color = gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            title,
            color = white,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 10.dp, bottom = 18.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "معلومات المهنة",
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text("محطة العمل: $workstation", color = white)
                Text("الإصدار: Minecraft Bedrock", color = white)
                Text("عدد المستويات: 5", color = white)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "اختر مستوى القروي",
            color = gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        levels.forEachIndexed { index, level ->
            Button(
                onClick = { selectedLevel = index },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedLevel == index) green else cardColor,
                    contentColor = white
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("المستوى ${index + 1} - ${level.name}")
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "صفقات ${levels[selectedLevel].name}",
            color = gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "العروض المعروفة في هذا المستوى",
            color = gray,
            fontSize = 13.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        levels[selectedLevel].trades.forEachIndexed { index, trade ->
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(
                        "العرض ${index + 1}",
                        color = gold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(trade, color = white, fontSize = 15.sp, lineHeight = 23.sp)
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(15.dp)) {
                Text(
                    "ملاحظات مهمة",
                    color = gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "• هذه المعلومات خاصة بإصدار Bedrock وليست Java.",
                    color = white
                )
                Text(
                    "• لا تظهر جميع العروض الممكنة بالضرورة؛ يختار القروي بعض العروض عند فتح المستوى.",
                    color = white
                )
                Text(
                    "• تختلف الأسعار بحسب الطلب والسمعة والخصومات.",
                    color = white
                )
                Text(
                    "• يحتاج القروي إلى سرير قريب وإمكانية الوصول إلى محطة عمله لاستعادة العروض.",
                    color = white
                )
                Text(
                    "• يستطيع القروي إعادة تعبئة عروضه حتى مرتين يوميًا عند العمل.",
                    color = white
                )
                Text(
                    "• لم نعرض كميات أو احتمالات غير مؤكدة.",
                    color = white
                )
            }
        }

        Spacer(Modifier.height(25.dp))
    }
}

@Composable
fun LibrarianTradeScreen(onBack: () -> Unit) {
    VillagerGuideScreen(
        title = "📚 تجارة أمين المكتبة",
        workstation = "منصة القراءة (Lectern)",
        onBack = onBack,
        levels = listOf(
            VillagerLevelTrades("مبتدئ", listOf(
                "يشتري الورق مقابل الزمرد.",
                "يبيع رف كتب أو كتابًا مسحورًا مقابل كتاب وزمردات."
            )),
            VillagerLevelTrades("متدرب", listOf(
                "يشتري الكتب مقابل الزمرد.",
                "يبيع فانوسًا أو كتابًا مسحورًا مقابل كتاب وزمردات."
            )),
            VillagerLevelTrades("رحّالة", listOf(
                "يشتري أكياس الحبر مقابل الزمرد.",
                "يبيع الزجاج أو كتابًا مسحورًا مقابل كتاب وزمردات."
            )),
            VillagerLevelTrades("خبير", listOf(
                "يشتري الكتب وأقلام الحبر مقابل الزمرد.",
                "يبيع بوصلة أو ساعة أو كتابًا مسحورًا مقابل كتاب وزمردات."
            )),
            VillagerLevelTrades("أستاذ", listOf(
                "يبيع شمعة حمراء أو شمعة صفراء مقابل الزمرد."
            ))
        )
    )
}

@Composable
fun SmithTradeScreen(onBack: () -> Unit) {
    var selectedProfession by remember { mutableIntStateOf(-1) }

    val toolsmithLevels = listOf(
        VillagerLevelTrades("مبتدئ", listOf(
            "يشتري الفحم مقابل الزمرد.",
            "يبيع أدوات حجرية: المعول والفأس والمجرفة والمعزقة."
        )),
        VillagerLevelTrades("متدرب", listOf(
            "يشتري سبائك الحديد مقابل الزمرد.",
            "يبيع جرسًا."
        )),
        VillagerLevelTrades("رحّالة", listOf(
            "يشتري الصوان مقابل الزمرد.",
            "قد يبيع معولًا أو فأسًا أو مجرفة حديدية مسحورة، أو معزقة ماسية."
        )),
        VillagerLevelTrades("خبير", listOf(
            "يشتري الألماس مقابل الزمرد.",
            "يبيع فأسًا ماسية أو مجرفة ماسية مسحورة."
        )),
        VillagerLevelTrades("أستاذ", listOf(
            "يبيع معولًا ماسيًا مسحورًا."
        ))
    )

    val weaponsmithLevels = listOf(
        VillagerLevelTrades("مبتدئ", listOf(
            "يشتري الفحم مقابل الزمرد.",
            "يبيع فأسًا حديدية أو سيفًا حديديًا مسحورًا."
        )),
        VillagerLevelTrades("متدرب", listOf(
            "يشتري سبائك الحديد مقابل الزمرد.",
            "يبيع جرسًا."
        )),
        VillagerLevelTrades("رحّالة", listOf(
            "يشتري الصوان مقابل الزمرد."
        )),
        VillagerLevelTrades("خبير", listOf(
            "يشتري الألماس مقابل الزمرد.",
            "يبيع فأسًا ماسية مسحورة."
        )),
        VillagerLevelTrades("أستاذ", listOf(
            "يبيع سيفًا ماسيًا مسحورًا."
        ))
    )

    if (selectedProfession == 0) {
        VillagerGuideScreen(
            title = "⚒️ تجارة صانع الأدوات",
            workstation = "طاولة الحدادة (Smithing Table)",
            levels = toolsmithLevels,
            onBack = { selectedProfession = -1 }
        )
        return
    }

    if (selectedProfession == 1) {
        VillagerGuideScreen(
            title = "⚔️ تجارة صانع الأسلحة",
            workstation = "حجر الجلخ (Grindstone)",
            levels = weaponsmithLevels,
            onBack = { selectedProfession = -1 }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080D0A))
            .padding(16.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("العودة إلى المزيد")
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "MC LEGEND",
            color = Color(0xFFFFC857),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            "اختر مهنة القروي",
            color = Color(0xFFF4F4F4),
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 24.dp)
        )

        Button(
            onClick = { selectedProfession = 0 },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF17251E)
            )
        ) {
            Text(
                "⚒️ صانع الأدوات",
                color = Color(0xFFF4F4F4),
                fontSize = 18.sp
            )
        }

        Button(
            onClick = { selectedProfession = 1 },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF17251E)
            )
        ) {
            Text(
                "⚔️ صانع الأسلحة",
                color = Color(0xFFF4F4F4),
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun CartographerTradeScreen(onBack: () -> Unit) {
    VillagerGuideScreen(
        title = "🗺️ تجارة رسّام الخرائط",
        workstation = "طاولة رسم الخرائط (Cartography Table)",
        onBack = onBack,
        levels = listOf(
            VillagerLevelTrades("مبتدئ", listOf(
                "يشتري الورق مقابل الزمرد.",
                "يبيع خريطة فارغة."
            )),
            VillagerLevelTrades("متدرب", listOf(
                "يشتري ألواح الزجاج مقابل الزمرد.",
                "يبيع خرائط استكشاف للقرى وأكواخ المستنقعات ومعابد الأدغال."
            )),
            VillagerLevelTrades("رحّالة", listOf(
                "يشتري البوصلات مقابل الزمرد.",
                "يبيع خرائط استكشاف للآثار البحرية وغرف المحاكمة (Trial Chambers)."
            )),
            VillagerLevelTrades("خبير", listOf(
                "يبيع إطار عنصر (Item Frame).",
                "قد يبيع رايات بألوان متعددة."
            )),
            VillagerLevelTrades("أستاذ", listOf(
                "يبيع نمط راية الكرة الأرضية (Globe Banner Pattern).",
                "يبيع خريطة استكشاف لقصر الغابة (Woodland Mansion)."
            ))
        )
    )
}
