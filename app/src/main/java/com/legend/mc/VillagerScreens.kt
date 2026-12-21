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
private fun farmerTradeItem(value: String): String {
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]?.language ?: "ar"
    if (language != "en") return value

    val translations = mapOf(
        "قمح" to "Wheat",
        "بطاطس" to "Potatoes",
        "جزرة" to "Carrot",
        "شمندر" to "Beetroot",
        "زمرد واحد" to "1 Emerald",
        "أرغفة خبز" to "Bread",
        "قرع" to "Pumpkin",
        "فطائر قرع" to "Pumpkin Pies",
        "تفاحات" to "Apples",
        "بطيخ" to "Melon",
        "زمردات" to "Emeralds",
        "قطعة بسكويت" to "Cookies",
        "حساء مريب" to "Suspicious Stew",
        "كعكة واحدة" to "1 Cake",
        "جزرات ذهبية" to "Golden Carrots",
        "شرائح بطيخ لامعة" to "Glistering Melon Slices"
    )

    if (value in translations) return translations.getValue(value)

    for ((arabic, english) in translations) {
        if (value.endsWith(arabic)) {
            return value.removeSuffix(arabic).trim() + " " + english
        }
    }

    return value
}

@Composable
private fun farmerLevelLabel(level: String): String = when (level) {
    "مبتدئ" -> MineHubStrings.text("villager_level_beginner")
    "متدرب" -> MineHubStrings.text("villager_level_apprentice")
    "رحّالة" -> MineHubStrings.text("villager_level_journeyman")
    "خبير" -> MineHubStrings.text("villager_level_expert")
    "أستاذ" -> MineHubStrings.text("villager_level_master")
    else -> level
}

@Composable
private fun villagerTradeLabel(trade: String): String {
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]?.language ?: "ar"
    if (language != "en") return trade

    val translations = mapOf(
        "يشتري 24 ورقة مقابل زمرد واحد." to "Buys 24 paper for 1 emerald.",
        "يبيع رف كتب مقابل 9 زمردات، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب." to "Sells a bookshelf for 9 emeralds, or a random enchanted book for 1 emerald and a book.",
        "يشتري 4 كتب مقابل زمرد واحد." to "Buys 4 books for 1 emerald.",
        "يبيع فانوسًا مقابل زمرد واحد، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب." to "Sells a lantern for 1 emerald, or a random enchanted book for 1 emerald and a book.",
        "يشتري 5 أصباغ مقابل زمرد واحد." to "Buys 5 dyes for 1 emerald.",
        "يبيع 4 قطع زجاج مقابل زمرد واحد، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب." to "Sells 4 glass blocks for 1 emerald, or a random enchanted book for 1 emerald and a book.",
        "يشتري كتابًا وريشة (Book and Quill) مقابل زمرد واحد." to "Buys a book and quill for 1 emerald.",
        "يبيع بوصلة مقابل 4 زمردات، أو ساعة مقابل 5 زمردات، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب." to "Sells a compass for 4 emeralds, a clock for 5 emeralds, or a random enchanted book for 1 emerald and a book.",
        "يبيع شمعة حمراء أو شمعة صفراء مقابل 3 زمردات." to "Sells a red or yellow candle for 3 emeralds.",
        "يشتري 15 فحمًا مقابل زمرد واحد." to "Buys 15 coal for 1 emerald.",
        "يبيع فأسًا حجرية أو مجرفة حجرية أو معولًا حجريًا أو معزقة حجرية مقابل زمرد واحد لكل أداة." to "Sells a stone axe, shovel, pickaxe, or hoe for 1 emerald each.",
        "يشتري 4 سبائك حديد مقابل زمرد واحد." to "Buys 4 iron ingots for 1 emerald.",
        "يبيع جرسًا مقابل 36 زمردًا." to "Sells a bell for 36 emeralds.",
        "يشتري 30 صوانًا مقابل زمرد واحد." to "Buys 30 flint for 1 emerald.",
        "يبيع فأسًا حديدية مسحورة مقابل زمرد واحد، أو مجرفة حديدية مسحورة مقابل زمردين، أو معولًا حديديًا مسحورًا مقابل 3 زمردات، أو معزقة ماسية مقابل 4 زمردات." to "Sells an enchanted iron axe for 1 emerald, an enchanted iron shovel for 2, an enchanted iron pickaxe for 3, or a diamond hoe for 4 emeralds.",
        "يشتري ألماسة واحدة مقابل زمرد واحد." to "Buys 1 diamond for 1 emerald.",
        "يبيع فأسًا ماسية مسحورة مقابل 12 زمردًا، أو مجرفة ماسية مقابل 5 زمردات." to "Sells an enchanted diamond axe for 12 emeralds, or a diamond shovel for 5 emeralds.",
        "يبيع معولًا ماسيًا مسحورًا مقابل 13 زمردًا." to "Sells an enchanted diamond pickaxe for 13 emeralds.",
        "يبيع فأسًا حديدية مقابل 3 زمردات، أو سيفًا حديديًا مسحورًا مقابل زمردين." to "Sells an iron axe for 3 emeralds, or an enchanted iron sword for 2 emeralds.",
        "يشتري 24 صوانًا مقابل زمرد واحد." to "Buys 24 flint for 1 emerald.",
        "يبيع فأسًا ماسية مسحورة عشوائيًا مقابل 12 زمردًا." to "Sells a randomly enchanted diamond axe for 12 emeralds.",
        "يبيع سيفًا ماسيًا مسحورًا عشوائيًا مقابل 8 زمردات." to "Sells a randomly enchanted diamond sword for 8 emeralds.",
        "يبيع خريطة فارغة مقابل 7 زمردات." to "Sells an empty map for 7 emeralds.",
        "يشتري 11 لوح زجاج مقابل زمرد واحد." to "Buys 11 glass panes for 1 emerald.",
        "يبيع خريطة استكشاف مقابل 8 زمردات وبوصلة؛ يختار القروي نوع الخريطة من مجموعة عروض هذا المستوى." to "Sells an explorer map for 8 emeralds and a compass; the villager randomly selects the map type from this level's offers.",
        "يبيع خرائط استكشاف مقابل 12 أو 13 زمردًا وبوصلة، وتحدد الخريطة موقع بنية معينة." to "Sells explorer maps for 12 or 13 emeralds and a compass; each map locates a specific structure.",
        "يبيع إطار عنصر مقابل 7 زمردات." to "Sells an item frame for 7 emeralds.",
        "يبيع راية مقابل زمردين؛ يتغير لون الراية بحسب العرض." to "Sells a banner for 2 emeralds; its color varies by offer.",
        "يبيع نمط راية الكرة الأرضية (Globe Banner Pattern) مقابل 8 زمردات." to "Sells the Globe Banner Pattern for 8 emeralds.",
        "يبيع خريطة استكشاف تحدد موقع بنية مقابل 14 زمردًا وبوصلة." to "Sells an explorer map locating a structure for 14 emeralds and a compass."
    )

    return translations[trade] ?: trade
}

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
            onClick = rememberSoundClick(onBack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(MineHubStrings.text("villager_back"))
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "MineHub",
            color = gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            MineHubStrings.text("villager_farmer_title"),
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
                    MineHubStrings.text("villager_info"),
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    MineHubStrings.text("villager_workstation") + ": Composter",
                    color = white
                )

                Text(
                    MineHubStrings.text("villager_reference") + ": Minecraft Bedrock",
                    color = white
                )

                Text(
                    MineHubStrings.text("villager_levels_count"),
                    color = white
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            MineHubStrings.text("villager_farmer_choose"),
            color = gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        farmerLevels.forEachIndexed { index, level ->
            val selected = selectedLevel == index

            Button(
                onClick = rememberSoundClick({
                    selectedLevel = index
                }),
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
                    MineHubStrings.text("villager_level") + " ${index + 1} - " + farmerLevelLabel(level),
                    fontSize = 16.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            MineHubStrings.text("villager_level_trades") + ": " + farmerLevelLabel(farmerLevels[selectedLevel]),
            color = gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            MineHubStrings.text("villager_farmer_offers"),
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
                        MineHubStrings.text("villager_trade") + " ${index + 1}",
                        color = gold,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        MineHubStrings.text("villager_give") + ": ${farmerTradeItem(trade.playerGives)}",
                        color = white,
                        fontSize = 15.sp
                    )

                    Text(
                        MineHubStrings.text("villager_get") + ": ${farmerTradeItem(trade.playerGets)}",
                        color = white,
                        fontSize = 15.sp
                    )

                    Text(
                        MineHubStrings.text("villager_slot") + ": ${trade.slot}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        MineHubStrings.text("villager_probability") + ": ${trade.probability}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        MineHubStrings.text("villager_max_uses") + ": ${trade.maxUses}",
                        color = gray,
                        fontSize = 13.sp
                    )

                    Text(
                        MineHubStrings.text("villager_xp") + ": ${trade.villagerXp}",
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
                    MineHubStrings.text("villager_notes"),
                    color = gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    MineHubStrings.text("villager_farmer_note_1"),
                    color = white
                )

                Text(
                    MineHubStrings.text("villager_farmer_note_2"),
                    color = white
                )

                Text(
                    MineHubStrings.text("villager_farmer_note_3"),
                    color = white
                )

                Text(
                    MineHubStrings.text("villager_farmer_note_4"),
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
            onClick = rememberSoundClick(onBack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(MineHubStrings.text("villager_back"))
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "MineHub",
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
                    MineHubStrings.text("villager_info"),
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(MineHubStrings.text("villager_workstation") + ": $workstation", color = white)
                Text(MineHubStrings.text("villager_reference") + ": Minecraft Bedrock 1.26.70.26", color = white)
                Text(MineHubStrings.text("villager_levels_count"), color = white)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            MineHubStrings.text("villager_choose_level"),
            color = gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        levels.forEachIndexed { index, level ->
            Button(
                onClick = rememberSoundClick({ selectedLevel = index }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedLevel == index) green else cardColor,
                    contentColor = white
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(MineHubStrings.text("villager_level") + " ${index + 1} - " + farmerLevelLabel(level.name))
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            MineHubStrings.text("villager_level_trades") + " " + farmerLevelLabel(levels[selectedLevel].name),
            color = gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            MineHubStrings.text("villager_known_offers"),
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
                        MineHubStrings.text("villager_offer") + " ${index + 1}",
                        color = gold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(villagerTradeLabel(trade), color = white, fontSize = 15.sp, lineHeight = 23.sp)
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
                    MineHubStrings.text("villager_notes"),
                    color = gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    MineHubStrings.text("villager_note_bedrock"),
                    color = white
                )
                Text(
                    MineHubStrings.text("villager_note_random"),
                    color = white
                )
                Text(
                    MineHubStrings.text("villager_note_prices"),
                    color = white
                )
                Text(
                    MineHubStrings.text("villager_note_bed"),
                    color = white
                )
                Text(
                    MineHubStrings.text("villager_note_restock"),
                    color = white
                )
                Text(
                    MineHubStrings.text("villager_note_uncertain"),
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
        title = "📚 " + MineHubStrings.text("villager_librarian"),
        workstation = MineHubStrings.text("villager_librarian_station"),
        onBack = onBack,
        levels = listOf(
            VillagerLevelTrades("مبتدئ", listOf(
                "يشتري 24 ورقة مقابل زمرد واحد.",
                "يبيع رف كتب مقابل 9 زمردات، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب."
            )),
            VillagerLevelTrades("متدرب", listOf(
                "يشتري 4 كتب مقابل زمرد واحد.",
                "يبيع فانوسًا مقابل زمرد واحد، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب."
            )),
            VillagerLevelTrades("رحّالة", listOf(
                "يشتري 5 أصباغ مقابل زمرد واحد.",
                "يبيع 4 قطع زجاج مقابل زمرد واحد، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب."
            )),
            VillagerLevelTrades("خبير", listOf(
                "يشتري كتابًا وريشة (Book and Quill) مقابل زمرد واحد.",
                "يبيع بوصلة مقابل 4 زمردات، أو ساعة مقابل 5 زمردات، أو كتابًا مسحورًا عشوائيًا مقابل زمرد وكتاب."
            )),
            VillagerLevelTrades("أستاذ", listOf(
                "يبيع شمعة حمراء أو شمعة صفراء مقابل 3 زمردات."
            ))
        )
    )
}

@Composable
fun SmithTradeScreen(onBack: () -> Unit) {
    var selectedProfession by remember { mutableIntStateOf(-1) }

    val toolsmithLevels = listOf(
        VillagerLevelTrades("مبتدئ", listOf(
            "يشتري 15 فحمًا مقابل زمرد واحد.",
            "يبيع فأسًا حجرية أو مجرفة حجرية أو معولًا حجريًا أو معزقة حجرية مقابل زمرد واحد لكل أداة."
        )),
        VillagerLevelTrades("متدرب", listOf(
            "يشتري 4 سبائك حديد مقابل زمرد واحد.",
            "يبيع جرسًا مقابل 36 زمردًا."
        )),
        VillagerLevelTrades("رحّالة", listOf(
            "يشتري 30 صوانًا مقابل زمرد واحد.",
            "يبيع فأسًا حديدية مسحورة مقابل زمرد واحد، أو مجرفة حديدية مسحورة مقابل زمردين، أو معولًا حديديًا مسحورًا مقابل 3 زمردات، أو معزقة ماسية مقابل 4 زمردات."
        )),
        VillagerLevelTrades("خبير", listOf(
            "يشتري ألماسة واحدة مقابل زمرد واحد.",
            "يبيع فأسًا ماسية مسحورة مقابل 12 زمردًا، أو مجرفة ماسية مقابل 5 زمردات."
        )),
        VillagerLevelTrades("أستاذ", listOf(
            "يبيع معولًا ماسيًا مسحورًا مقابل 13 زمردًا."
        ))
    )

    val weaponsmithLevels = listOf(
        VillagerLevelTrades("مبتدئ", listOf(
            "يشتري 15 فحمًا مقابل زمرد واحد.",
            "يبيع فأسًا حديدية مقابل 3 زمردات، أو سيفًا حديديًا مسحورًا مقابل زمردين."
        )),
        VillagerLevelTrades("متدرب", listOf(
            "يشتري 4 سبائك حديد مقابل زمرد واحد.",
            "يبيع جرسًا مقابل 36 زمردًا."
        )),
        VillagerLevelTrades("رحّالة", listOf(
            "يشتري 24 صوانًا مقابل زمرد واحد."
        )),
        VillagerLevelTrades("خبير", listOf(
            "يشتري ألماسة واحدة مقابل زمرد واحد.",
            "يبيع فأسًا ماسية مسحورة عشوائيًا مقابل 12 زمردًا."
        )),
        VillagerLevelTrades("أستاذ", listOf(
            "يبيع سيفًا ماسيًا مسحورًا عشوائيًا مقابل 8 زمردات."
        ))
    )

    if (selectedProfession == 0) {
        VillagerGuideScreen(
            title = "⚒️ " + MineHubStrings.text("villager_toolsmith_title"),
            workstation = MineHubStrings.text("villager_toolsmith_station"),
            levels = toolsmithLevels,
            onBack = { selectedProfession = -1 }
        )
        return
    }

    if (selectedProfession == 1) {
        VillagerGuideScreen(
            title = "⚔️ " + MineHubStrings.text("villager_weaponsmith_title"),
            workstation = MineHubStrings.text("villager_weaponsmith_station"),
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
            onClick = rememberSoundClick(onBack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(MineHubStrings.text("villager_back"))
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "MineHub",
            color = Color(0xFFFFC857),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Text(
            MineHubStrings.text("villager_choose_profession"),
            color = Color(0xFFF4F4F4),
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 24.dp)
        )

        Button(
            onClick = rememberSoundClick({ selectedProfession = 0 }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF17251E)
            )
        ) {
            Text(
                "⚒️ " + MineHubStrings.text("villager_toolsmith"),
                color = Color(0xFFF4F4F4),
                fontSize = 18.sp
            )
        }

        Button(
            onClick = rememberSoundClick({ selectedProfession = 1 }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF17251E)
            )
        ) {
            Text(
                "⚔️ " + MineHubStrings.text("villager_weaponsmith"),
                color = Color(0xFFF4F4F4),
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun CartographerTradeScreen(onBack: () -> Unit) {
    VillagerGuideScreen(
        title = "🗺️ " + MineHubStrings.text("villager_cartographer"),
        workstation = MineHubStrings.text("villager_cartographer_station"),
        onBack = onBack,
        levels = listOf(
            VillagerLevelTrades("مبتدئ", listOf(
                "يشتري 24 ورقة مقابل زمرد واحد.",
                "يبيع خريطة فارغة مقابل 7 زمردات."
            )),
            VillagerLevelTrades("متدرب", listOf(
                "يشتري 11 لوح زجاج مقابل زمرد واحد.",
                "يبيع خريطة استكشاف مقابل 8 زمردات وبوصلة؛ يختار القروي نوع الخريطة من مجموعة عروض هذا المستوى."
            )),
            VillagerLevelTrades("رحّالة", listOf(
                "يشتري بوصلة مقابل زمرد واحد.",
                "يبيع خرائط استكشاف مقابل 12 أو 13 زمردًا وبوصلة، وتحدد الخريطة موقع بنية معينة."
            )),
            VillagerLevelTrades("خبير", listOf(
                "يبيع إطار عنصر مقابل 7 زمردات.",
                "يبيع راية مقابل زمردين؛ يتغير لون الراية بحسب العرض."
            )),
            VillagerLevelTrades("أستاذ", listOf(
                "يبيع نمط راية الكرة الأرضية (Globe Banner Pattern) مقابل 8 زمردات.",
                "يبيع خريطة استكشاف تحدد موقع بنية مقابل 14 زمردًا وبوصلة."
            ))
        )
    )
}
