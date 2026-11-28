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
