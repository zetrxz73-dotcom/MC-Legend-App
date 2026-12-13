package com.legend.mc

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBackground = Color(0xFF0B100E)
private val CardColor = Color(0xFF17221C)
private val Emerald = Color(0xFF00C878)
private val Gold = Color(0xFFFFC857)
private val WhiteText = Color(0xFFF2F5F2)
private val GrayText = Color(0xFF9EAAA2)

private val commandLibrary = CommandLibrary.all

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AppLanguage.applySavedLanguage(this)
        super.onCreate(savedInstanceState)
        ButtonSound.initialize(applicationContext)
        setContent {
            MCLegendTheme {
                MCApp()
            }
        }
    }
}

@Composable
private fun MCLegendTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Emerald,
            secondary = Gold,
            background = DarkBackground,
            surface = CardColor,
            onPrimary = Color.Black,
            onBackground = WhiteText,
            onSurface = WhiteText
        ),
        content = content
    )
}

@Composable
private fun MCApp() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val tabs = listOf(
        Triple("الرئيسية", "⌂", 0),
        Triple("الأوامر", "⌘", 1),
        Triple("المساعد", "✦", 2),
        Triple("العالم", "🌍", 3),
        Triple("المزيد", "☰", 4)
    )

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            NavigationBar(
                containerColor = CardColor,
                contentColor = WhiteText
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.third,
                        onClick = rememberSoundClick({ selectedTab = tab.third }),
                        icon = { Text(tab.second, fontSize = 21.sp) },
                        label = { Text(tab.first, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Emerald,
                            selectedTextColor = Emerald,
                            indicatorColor = Emerald.copy(alpha = 0.15f),
                            unselectedIconColor = GrayText,
                            unselectedTextColor = GrayText
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(onNavigate = { selectedTab = it })
                1 -> CommandsScreen()
                2 -> AssistantScreen()
                3 -> WorldScreen()
                4 -> MoreScreen()
            }
        }
    }
}

@Composable
private fun Header(subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(
                    color = Emerald.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("◆", color = Emerald, fontSize = 48.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "MineHub",
            color = Gold,
            fontSize = 29.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
        Text(subtitle, color = GrayText, fontSize = 13.sp)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Gold,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
private fun FeatureCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = rememberSoundClick(onClick)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        color = Emerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 26.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = WhiteText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(description, color = GrayText, fontSize = 12.sp)
            }
            Text("‹", color = Emerald, fontSize = 27.sp)
        }
    }
}

@Composable
private fun HomeScreen(onNavigate: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        item { Header("مرحبًا بك في عالم الأساطير") }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF15382A)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "مرحبًا أيها الأسطوري!",
                        color = Gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اكتشف الأوامر والمودات والعوالم، واصنع مغامرتك الخاصة.",
                        color = WhiteText,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(15.dp))
                    Button(
                        onClick = rememberSoundClick({ onNavigate(1) }),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                    ) {
                        Text("اكتشف الأوامر", color = Color.Black)
                    }
                }
            }
        }
        item { SectionTitle("اكتشف أقسام التطبيق") }
        item {
            FeatureCard(
                "⌘",
                "مكتبة الأوامر",
                "أوامر ماين كرافت مع الشرح والنسخ"
            ) { onNavigate(1) }
        }
        item {
            FeatureCard(
                "✦",
                "المساعد الأسطوري",
                "اسأل عن الأوامر وطريقة استخدامها"
            ) { onNavigate(2) }
        }
        item {
            FeatureCard(
                "🌍",
                "العوالم والتحديات",
                "أفكار مغامرات وتحديات جديدة"
            ) { onNavigate(3) }
        }
        item {
            FeatureCard(
                "🧑‍🌾",
                "القرويون والتجارة",
                "تعرف على المهن والصفقات"
            ) { onNavigate(4) }
        }
        item {
            FeatureCard(
                "🎨",
                "السكنات والموارد",
                "قسم مخصص للسكنات وحزم الموارد"
            ) { onNavigate(4) }
        }
        item {
            Spacer(Modifier.height(20.dp))
            Text(
                "MineHub • اصنع أسطورتك",
                color = GrayText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CommandsScreen() {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("الكل") }
    val clipboard = LocalClipboardManager.current

    val categories = listOf("الكل") + CommandLibrary.categories
    val searchedCommands = if (search.isBlank()) {
        commandLibrary
    } else {
        CommandLibrary.search(search, limit = commandLibrary.size)
    }
    val filteredCommands = searchedCommands.filter { command ->
        selectedCategory == "الكل" || command.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Header("مكتبة أوامر ماين كرافت")
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("ابحث عن أمر...") },
            singleLine = true,
            shape = RoundedCornerShape(15.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = rememberSoundClick({ selectedCategory = category }),
                    label = { Text(category) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredCommands, key = { it.command }) { command ->
                CommandCard(
                    command = command,
                    onCopy = {
                        clipboard.setText(AnnotatedString(command.command))
                    }
                )
            }
            if (filteredCommands.isEmpty()) {
                item {
                    Text(
                        "لا توجد أوامر مطابقة للبحث.",
                        color = GrayText,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommandCard(command: MCCommand, onCopy: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(command.name, color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(command.command, color = Emerald, fontSize = 14.sp)
            Spacer(Modifier.height(5.dp))
            Text(command.description, color = GrayText, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = rememberSoundClick(onCopy),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text("نسخ الأمر", color = Color.Black)
            }
        }
    }
}

@Composable
private fun AssistantScreen() {
    var question by rememberSaveable { mutableStateOf("") }
    var answer by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Header("المساعد الأسطوري")
        Card(
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "✦ مساعد MineHub",
                    color = Gold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "اكتب ما تريد فعله في ماين كرافت، وسأبحث لك في مكتبة الشروحات المحلية.",
                    color = GrayText
                )
                Spacer(Modifier.height(15.dp))
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مثال: كيف أحصل على ألماس؟") }
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = rememberSoundClick({
                        val query = question.trim()
                        val found = CommandLibrary.search(query, limit = 3)
                        answer = when {
                            query.isBlank() -> "اكتب سؤالك أولًا، مثل: كيف أغيّر الوقت؟"
                            found.isNotEmpty() -> found.joinToString("\n\n") {
                                "${it.name}\n${it.command}\n${it.description}"
                            }
                            else -> "لم أجد إجابة مطابقة في المكتبة الحالية. جرّب كلمات مثل: الوقت، الطقس، الألماس، القروي أو الطيران."
                        }
                    }),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) {
                    Text("اشرح لي", color = Color.Black)
                }
                if (answer.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Text("الشرح:", color = Emerald, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(answer, color = WhiteText)
                }
            }
        }
        SectionTitle("أمثلة يمكنك السؤال عنها")
        listOf(
            "كيف أغيّر الوقت؟",
            "كيف أحصل على ألماس؟",
            "كيف أستدعي قرويًا؟",
            "كيف أفعّل الطيران؟"
        ).forEach { example ->
            Text("• $example", color = GrayText, modifier = Modifier.padding(vertical = 6.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "ملاحظة: هذا مساعد محلي يعتمد على الشروحات الموجودة داخل التطبيق، ولا يحتاج إلى اتصال بالإنترنت.",
            color = GrayText,
            fontSize = 11.sp
        )
    }
}


@Composable
private fun WorldScreen() {
    val context = LocalContext.current
    var showWorldCreator by rememberSaveable { mutableStateOf(false) }
    var editingWorld by remember { mutableStateOf<WorldCreatorConfig?>(null) }
    val initialWorldLoad = remember { WorldStorage.loadAllResult(context) }
    var savedWorlds by remember { mutableStateOf(initialWorldLoad.worlds) }
    var worldLoadError by remember { mutableStateOf(initialWorldLoad.error) }
    fun refreshSavedWorlds() {
        val result = WorldStorage.loadAllResult(context)
        savedWorlds = result.worlds
        worldLoadError = result.error
    }

    var pendingExport by remember { mutableStateOf<WorldCreatorConfig?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }
    val exportScope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { destination ->
        val config = pendingExport
        if (destination != null && config != null) {
            exportScope.launch {
                try {
                    BridgerEngine(context).exportWorld(config, context.contentResolver, destination)
                    Toast.makeText(context, "تم إنشاء ملف العالم وتصديره بنجاح", Toast.LENGTH_LONG).show()
                } catch (error: Exception) {
                    exportError = error.stackTraceToString()
                }
            }
        }
        pendingExport = null
    }

    if (exportError != null) {
        AlertDialog(
            onDismissRequest = { exportError = null },
            title = { Text("تفاصيل خطأ التصدير") },
            text = {
                SelectionContainer {
                    Text(
                        text = exportError ?: "",
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { exportError = null }
                ) {
                    Text("إغلاق")
                }
            }
        )
    }

    fun requestWorldExport(config: WorldCreatorConfig) {
        if (worldLoadError != null) {
            Toast.makeText(
                context,
                "تعذرت قراءة العوالم المحفوظة. أعد المحاولة قبل التصدير.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val stableConfig = if (config.seed.isBlank()) {
            config.copy(seed = kotlin.random.Random.nextLong().toString())
        } else {
            config
        }

        if (!WorldStorage.save(context, stableConfig)) {
            Toast.makeText(context, "تعذر حفظ بذرة العالم قبل التصدير", Toast.LENGTH_LONG).show()
            return
        }

        refreshSavedWorlds()

        val safeName = stableConfig.name.trim()
            .replace(Regex("[\\\\/:*?\\\"<>|]"), "_")
            .ifBlank { "MineHub_World" }

        pendingExport = stableConfig
        exportLauncher.launch("$safeName.mcworld")
    }

    if (showWorldCreator) {
        WorldCreatorScreen(
            onBack = {
                showWorldCreator = false
                editingWorld = null
            },
            initialConfig = editingWorld,
            onCreate = { config ->
                if (worldLoadError != null) {
                    Toast.makeText(
                        context,
                        "تعذرت قراءة العوالم المحفوظة. أعد المحاولة قبل الحفظ.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    val oldWorld = editingWorld
                val nameConflict = oldWorld != null &&
                    oldWorld.name != config.name &&
                    savedWorlds.any { it.name == config.name }

                if (nameConflict) {
                    Toast.makeText(context, "يوجد عالم آخر بهذا الاسم، اختر اسمًا مختلفًا", Toast.LENGTH_LONG).show()
                } else {
                    val saved = WorldStorage.save(context, config)
                    if (saved) {
                        if (oldWorld != null && oldWorld.name != config.name) {
                            WorldStorage.delete(context, oldWorld.name)
                        }
                        refreshSavedWorlds()
                        Toast.makeText(context, "تم حفظ إعدادات العالم", Toast.LENGTH_SHORT).show()
                        if (oldWorld == null) requestWorldExport(config)
                        showWorldCreator = false
                        editingWorld = null
                    } else {
                        Toast.makeText(context, "تعذر حفظ إعدادات العالم", Toast.LENGTH_SHORT).show()
                    }
                }
                }
            }
        )
        return
    }

    val challenges = listOf(
        "تحدي البقاء: ابدأ دون أدوات وحاول البقاء 7 أيام.",
        "تحدي السماء: ابنِ منزلك فوق جزيرة عائمة.",
        "تحدي القروي: أنشئ قرية واحمها من الوحوش.",
        "تحدي الكهوف: استكشف الكهوف دون مغادرة العالم.",
        "تحدي البناء: ابنِ قلعة ضخمة خلال يوم واحد."
    )

    val worlds = listOf(
        Triple("🏝️", "عالم الجزر", "جزر صغيرة وتحديات للبقاء."),
        Triple("🏰", "عالم الممالك", "قرى وقلاع وممالك متنافسة."),
        Triple("🌲", "عالم الغابات", "مغامرات وسط الغابات والكهوف.")
    )

    val difficultyOptions = listOf("عادي", "صعب", "جنوني")

    val challengeContent =
        mapOf<Int, Map<String, Pair<String, List<String>>>>(
            1 to mapOf(
                "عادي" to (
                    "ابدأ دون أدوات جاهزة، واجمع مواردك بنفسك وابقَ على قيد الحياة لمدة سبعة أيام." to
                    listOf(
                        "اجمع الخشب واصنع أدواتك الأساسية.",
                        "اجمع الطعام وابنِ مأوى بسيطًا.",
                        "اصنع درعًا واحمِ نفسك من الوحوش.",
                        "أكمل سبعة أيام من البقاء."
                    )
                ),
                "صعب" to (
                    "ابقَ على قيد الحياة لمدة 14 يومًا مع موارد محدودة ودون استخدام الدروع الماسية." to
                    listOf(
                        "لا تستخدم صناديق أو موارد جاهزة.",
                        "لا تنم أكثر من ثلاث مرات خلال التحدي.",
                        "اهزم عشرة وحوش ليلية.",
                        "أكمل 14 يومًا دون الموت."
                    )
                ),
                "جنوني" to (
                    "تحدَّ نفسك للبقاء 30 يومًا دون الموت، مع منع استخدام الدروع الماسية أو النوم." to
                    listOf(
                        "ابدأ دون أدوات أو طعام جاهز.",
                        "يُمنع النوم طوال التحدي.",
                        "لا تستخدم الدروع الماسية أو الطوطم.",
                        "أكمل 30 يومًا دون الموت."
                    )
                )
            ),
            2 to mapOf(
                "عادي" to (
                    "ابدأ على جزيرة عائمة وابنِ منزلًا آمنًا باستخدام الموارد المتاحة." to
                    listOf(
                        "اجمع موارد الجزيرة المتاحة.",
                        "أنشئ مصدرًا للطعام.",
                        "وسّع الجزيرة باستخدام الجسور.",
                        "ابنِ منزلًا آمنًا فوق السماء."
                    )
                ),
                "صعب" to (
                    "عِش على جزيرة صغيرة بموارد محدودة، ولا تستخدم الأرض الرئيسية." to
                    listOf(
                        "لا تنزل إلى الأرض الرئيسية.",
                        "استخدم الموارد بحذر ولا تهدرها.",
                        "أنشئ مزرعة ومصدر طعام مستمرًا.",
                        "وسّع الجزيرة وابنِ قاعدة محمية."
                    )
                ),
                "جنوني" to (
                    "حاول بناء مملكة عائمة دون الاعتماد على الأرض الرئيسية، مع موارد شديدة المحدودية." to
                    listOf(
                        "لا تستخدم موارد من الأرض الرئيسية.",
                        "لا تسقط من الجزيرة طوال التحدي.",
                        "أنشئ مزرعة ومخزنًا للموارد.",
                        "ابنِ قلعة عائمة متكاملة."
                    )
                )
            ),
            3 to mapOf(
                "عادي" to (
                    "أنشئ قرية صغيرة واجمع القرويين واحمهم من الوحوش." to
                    listOf(
                        "اجمع قرويين اثنين على الأقل.",
                        "وفّر المنازل والأسِرّة.",
                        "أنشئ إضاءة وأسوارًا حول القرية.",
                        "احمِ القرويين من الوحوش."
                    )
                ),
                "صعب" to (
                    "أنشئ قرية متكاملة واحمِ خمسة قرويين على الأقل دون فقدان أي منهم." to
                    listOf(
                        "اجمع خمسة قرويين على الأقل.",
                        "وفّر مهنًا مختلفة للقرويين.",
                        "أنشئ أسوارًا وأبراج مراقبة.",
                        "احمِ جميع القرويين من هجوم الوحوش."
                    )
                ),
                "جنوني" to (
                    "أنشئ مملكة قرويين محصنة ووفّر لهم الحماية الكاملة مع مواجهة غارات الوحوش." to
                    listOf(
                        "اجمع عشرة قرويين على الأقل.",
                        "وفّر لهم المنازل والمهن والطعام.",
                        "أنشئ دفاعات قوية حول المملكة.",
                        "واجه غارة وأبقِ جميع القرويين أحياء."
                    )
                )
            ),
            4 to mapOf(
                "عادي" to (
                    "استكشف الكهوف واجمع المعادن والكنوز مع محاولة البقاء تحت الأرض." to
                    listOf(
                        "احمل المشاعل والطعام.",
                        "اصنع أدوات تعدين مناسبة.",
                        "اجمع الحديد والفحم والمعادن.",
                        "استكشف كهفًا وعد إلى قاعدتك بأمان."
                    )
                ),
                "صعب" to (
                    "استكشف الكهوف بموارد محدودة واجمع الألماس دون الخروج إلى السطح." to
                    listOf(
                        "لا تخرج إلى سطح العالم.",
                        "استخدم درعًا حديديًا فقط.",
                        "اجمع خمسة ألماسات على الأقل.",
                        "اعثر على كهف عميق واستكشفه بالكامل."
                    )
                ),
                "جنوني" to (
                    "ابقَ تحت الأرض طوال التحدي، واستكشف الكهوف الخطيرة واجمع كنوزًا نادرة." to
                    listOf(
                        "لا تستخدم النوم أو تخرج إلى السطح.",
                        "لا تستخدم دروعًا ماسية.",
                        "استكشف كهفًا عميقًا ومنطقة خطيرة.",
                        "اجمع عشرة ألماسات واهزم وحشًا قويًا."
                    )
                )
            ),
            5 to mapOf(
                "عادي" to (
                    "اختبر مهارات البناء بإنشاء قلعة جميلة خلال يوم واحد داخل اللعبة." to
                    listOf(
                        "اختر موقعًا مناسبًا للقلعة.",
                        "اجمع الحجر والخشب.",
                        "صمّم الأبراج والأسوار والبوابة.",
                        "أكمل القلعة خلال يوم واحد داخل اللعبة."
                    )
                ),
                "صعب" to (
                    "ابنِ قلعة كبيرة متعددة الأبراج مع تفاصيل دفاعية خلال يوم واحد داخل اللعبة." to
                    listOf(
                        "استخدم ثلاثة أنواع من الكتل على الأقل.",
                        "أنشئ أربعة أبراج وأسوارًا كاملة.",
                        "أضف بوابة دفاعية وغرفًا داخلية.",
                        "أكمل القلعة خلال يوم واحد داخل اللعبة."
                    )
                ),
                "جنوني" to (
                    "أنشئ مملكة محصنة تضم قلعة رئيسية وأسوارًا وقرية ومرافق متكاملة." to
                    listOf(
                        "ابنِ قلعة رئيسية ضخمة.",
                        "أنشئ أسوارًا وأبراج دفاع متعددة.",
                        "أضف قرية ومزارع وطرقًا منظمة.",
                        "أكمل المملكة خلال يوم واحد داخل اللعبة."
                    )
                )
            )
        )

    var chosenChallenge by rememberSaveable {
        mutableStateOf(challenges.first())
    }
    var selectedDetail by rememberSaveable { mutableStateOf("") }
    var selectedDifficulty by rememberSaveable {
        mutableStateOf("عادي")
    }
    var selectedHubSection by rememberSaveable {
        mutableStateOf("worlds")
    }

    val challengeIndex = selectedDetail
        .removePrefix("challenge_")
        .toIntOrNull()

    val challengeData = challengeIndex?.let {
        challengeContent[it]?.get(selectedDifficulty)
    }

    if (selectedDetail.isNotEmpty()) {
        val title = when (selectedDetail) {
            "islands" -> "عالم الجزر"
            "kingdoms" -> "عالم الممالك"
            "forest" -> "عالم الغابات"
            "challenge_1" -> "التحدي الأول: البقاء"
            "challenge_2" -> "التحدي الثاني: السماء"
            "challenge_3" -> "التحدي الثالث: القروي"
            "challenge_4" -> "التحدي الرابع: الكهوف"
            "challenge_5" -> "التحدي الخامس: البناء"
            else -> "تفاصيل التحدي"
        }

        val description = challengeData?.first ?: when (selectedDetail) {
            "islands" -> "ابدأ في جزر صغيرة تحيط بها المياه. اجمع الموارد ووسّع جزيرتك وابنِ عالمك الخاص."
            "kingdoms" -> "أنشئ مملكتك الخاصة، وابنِ القلاع والقرى والمزارع، واحمِ سكان مملكتك."
            "forest" -> "استكشف الغابات والكهوف، واجمع الأخشاب والموارد، وابنِ منزلًا وسط الطبيعة."
            else -> ""
        }

        val tips = challengeData?.second ?: when (selectedDetail) {
            "islands" -> listOf(
                "اجمع الخشب والموارد الأساسية.",
                "وفّر الطعام وأنشئ مأوى آمنًا.",
                "استخدم الجسور للتنقل بين الجزر.",
                "وسّع جزيرتك وابنِ مزرعة."
            )
            "kingdoms" -> listOf(
                "اختر موقعًا مناسبًا للعاصمة.",
                "أنشئ أسوارًا وأبراجًا للحماية.",
                "ابنِ منازل ومزارع للقرويين.",
                "أنشئ طرقًا تربط القرى والقلاع."
            )
            "forest" -> listOf(
                "اجمع الخشب والطعام.",
                "ابنِ مأوى آمنًا بين الأشجار.",
                "استكشف الكهوف واحمل المشاعل.",
                "أنشئ مزرعة لتوفير الطعام."
            )
            else -> emptyList()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            OutlinedButton(
                onClick = rememberSoundClick({ selectedDetail = "" }),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("العودة إلى العوالم والتحديات")
            }

            Header(title)

            if (challengeIndex != null) {
                SectionTitle("اختر مستوى الصعوبة")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    difficultyOptions.forEach { difficulty ->
                        FilterChip(
                            selected = selectedDifficulty == difficulty,
                            onClick = rememberSoundClick({
                                selectedDifficulty = difficulty
                            }),
                            label = {
                                Text(
                                    when (difficulty) {
                                        "عادي" -> "🟢 عادي"
                                        "صعب" -> "🟠 صعب"
                                        else -> "🔴 جنوني"
                                    }
                                )
                            }
                        )
                    }
                }

                Text(
                    when (selectedDifficulty) {
                        "عادي" -> "مناسب للمبتدئين وتعلّم أساسيات التحدي."
                        "صعب" -> "تحديات أقوى وقيود وموارد أقل."
                        else -> "أقصى مستوى من التحدي للاعبين المحترفين."
                    },
                    color = Gold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            SectionTitle("نبذة عن العالم أو التحدي")

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    description,
                    color = WhiteText,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }

            SectionTitle("طريقة اللعب والتعليمات")

            tips.forEachIndexed { index, tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "${index + 1}. $tip",
                        color = WhiteText,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            val challengeWorldConfig = when (selectedDetail) {
                "challenge_1" -> ChallengeWorldGenerator.createSurvivalChallengeConfig()
                "challenge_2" -> ChallengeWorldGenerator.createSkyChallengeConfig()
                "challenge_3" -> ChallengeWorldGenerator.createVillagerChallengeConfig()
                "challenge_4" -> ChallengeWorldGenerator.createCavesChallengeConfig()
                "challenge_5" -> ChallengeWorldGenerator.createBuildingChallengeConfig()
                else -> null
            }

            val challengeButtonText = when (selectedDetail) {
                "challenge_1" -> "إنشاء عالم تحدي البقاء"
                "challenge_2" -> "إنشاء عالم تحدي السماء"
                "challenge_3" -> "إنشاء عالم تحدي القروي"
                "challenge_4" -> "إنشاء عالم تحدي الكهوف"
                "challenge_5" -> "إنشاء عالم تحدي البناء"
                else -> null
            }

            if (challengeWorldConfig != null && challengeButtonText != null) {
                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = rememberSoundClick({
                        requestWorldExport(challengeWorldConfig)
                    }),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(challengeButtonText)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Header("WORLD HUB")
        Text(
            "مركز عوالمك ومغامراتك في Minecraft Bedrock",
            color = GrayText,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "🌍 عالمك يبدأ من هنا",
                    color = Gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "استكشف العوالم، تابع إعداداتك، واختر تحديك القادم.",
                    color = WhiteText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = rememberSoundClick({ selectedHubSection = "worlds" }),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedHubSection == "worlds") Emerald else Color.Transparent,
                    contentColor = if (selectedHubSection == "worlds") Color.Black else WhiteText
                )
            ) { Text("استكشاف") }

            OutlinedButton(
                onClick = rememberSoundClick({ selectedHubSection = "saved" }),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedHubSection == "saved") Emerald else Color.Transparent,
                    contentColor = if (selectedHubSection == "saved") Color.Black else WhiteText
                )
            ) { Text("عوالمي") }

            OutlinedButton(
                onClick = rememberSoundClick({ selectedHubSection = "challenges" }),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedHubSection == "challenges") Emerald else Color.Transparent,
                    contentColor = if (selectedHubSection == "challenges") Color.Black else WhiteText
                )
            ) { Text("التحديات") }
        }

        Button(
            onClick = rememberSoundClick({ showWorldCreator = true }),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald)
        ) {
            Text("＋ إنشاء عالم جديد", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        if (selectedHubSection == "worlds" || selectedHubSection.isEmpty()) {
            SectionTitle("استكشاف العوالم")
            worlds.forEachIndexed { index, world ->
                FeatureCard(world.first, world.second, world.third) {
                    selectedDetail = when (index) {
                        0 -> "islands"
                        1 -> "kingdoms"
                        else -> "forest"
                    }
                }
            }
        }

        if (selectedHubSection == "saved" || selectedHubSection.isEmpty()) {
        if (savedWorlds.isNotEmpty()) {
            SectionTitle("إعدادات العوالم المحفوظة")
            savedWorlds.forEach { world ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(world.name, color = WhiteText, fontWeight = FontWeight.Bold)
                        Text(
                            "${world.worldType} • ${world.difficulty} • ${world.gameMode}" +
                                if (world.hardcore) " • HARDCORE" else "",
                            color = GrayText,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = rememberSoundClick({ requestWorldExport(world) })
                            ) {
                                Text("تصدير .mcworld")
                            }
                            OutlinedButton(
                                onClick = rememberSoundClick({
                                    editingWorld = world
                                    showWorldCreator = true
                                })
                            ) {
                                Text("تعديل الإعداد")
                            }
                            OutlinedButton(
                                onClick = rememberSoundClick({
                                    val deleted = WorldStorage.delete(context, world.name)
                                    refreshSavedWorlds()
                                    if (!deleted) Toast.makeText(context, "تعذر حذف الإعداد", Toast.LENGTH_SHORT).show()
                                })
                            ) {
                                Text("حذف الإعداد")
                            }
                        }
                    }
                }
            }
        } else {
            SectionTitle("عوالمي المحفوظة")
            if (worldLoadError != null) {
                Text(
                    "تعذرت قراءة العوالم المحفوظة. بياناتك لم تُحذف. " +
                        (worldLoadError ?: ""),
                    color = Color(0xFFFF8A80),
                    fontSize = 13.sp
                )
                OutlinedButton(
                    onClick = rememberSoundClick({ refreshSavedWorlds() })
                ) {
                    Text("إعادة المحاولة")
                }
            } else {
                Text(
                    "لا توجد عوالم محفوظة بعد. اضغط على إنشاء عالم جديد للبدء.",
                    color = GrayText,
                    fontSize = 13.sp
                )
            }
        }
        }

        if (selectedHubSection.isEmpty() || selectedHubSection == "challenges") {
        Text(
            "تحديك المقترح",
            color = Gold,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(chosenChallenge, color = WhiteText)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = rememberSoundClick({
                        chosenChallenge = challenges.filterNot {
                            it == chosenChallenge
                        }.random()
                    }),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) {
                    Text("اقترح تحديًا آخر", color = Color.Black)
                }
            }
        }

        SectionTitle("تحديات إضافية")

        challenges.forEachIndexed { index, challenge ->
            FeatureCard("🌍", "التحدي ${index + 1}", challenge) {
                chosenChallenge = challenge
                selectedDetail = "challenge_${index + 1}"
            }
        }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "هذه اقتراحات وأفكار تساعدك على إنشاء عالمك داخل Minecraft؛ التطبيق لا ينشئ العالم داخل اللعبة تلقائيًا.",
            color = GrayText,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun MoreScreen() {
    val context = LocalContext.current
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    var buttonSoundsEnabled by remember { mutableStateOf(ButtonSound.isEnabled(context)) }
    var selectedSection by rememberSaveable { mutableStateOf("") }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var selectedLanguage by remember {
        mutableStateOf(AppLanguage.getSelectedLanguage(context))
    }

    if (selectedSection.isNotEmpty()) {
        MoreDetailScreen(
            section = selectedSection,
            onBack = { selectedSection = "" }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Header("المزيد من MineHub")

            SectionTitle("القرويون والتجارة")

            FeatureCard(
                "🌾",
                "القروي المزارع",
                "تعرف على مهنة المزارع وتجارته."
            ) {
                selectedSection = "farmer"
            }

            FeatureCard(
                "📚",
                "القروي أمين المكتبة",
                "تعرف على الكتب المسحورة وتجارة المكتبي."
            ) {
                selectedSection = "librarian"
            }

            FeatureCard(
                "⚒️",
                "القروي صانع الأدوات والأسلحة",
                "تعرف على صانع الأدوات وصانع الأسلحة."
            ) {
                selectedSection = "smith"
            }

            FeatureCard(
                "🗺️",
                "القروي رسام الخرائط",
                "تعرف على الخرائط وطرق الاستكشاف."
            ) {
                selectedSection = "cartographer"
            }

            SectionTitle("السكنات والموارد")

            FeatureCard(
                "🎨",
                "السكنات",
                "تعرف على قسم السكنات."
            ) {
                selectedSection = "skins"
            }

            FeatureCard(
                "🧱",
                "حزم الموارد",
                "تعرف على حزم المظاهر والموارد."
            ) {
                selectedSection = "resources"
            }

            SectionTitle("التحديثات والإعدادات")

            Card(
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "لغة التطبيق",
                            color = WhiteText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            when (selectedLanguage) {
                                "ar" -> "العربية"
                                "en" -> "English"
                                "fr" -> "Français"
                                "es" -> "Español"
                                "pt" -> "Português"
                                "tr" -> "Türkçe"
                                else -> "العربية"
                            },
                            color = GrayText,
                            fontSize = 12.sp
                        )
                    }
                    Text("🌐", fontSize = 24.sp)
                }
            }

            if (showLanguageDialog) {
                val languages = listOf(
                    "ar" to "العربية",
                    "en" to "English",
                    "fr" to "Français",
                    "es" to "Español",
                    "pt" to "Português",
                    "tr" to "Türkçe"
                )

                AlertDialog(
                    onDismissRequest = { showLanguageDialog = false },
                    containerColor = CardColor,
                    title = {
                        Text("اختر لغة التطبيق", color = WhiteText)
                    },
                    text = {
                        Column {
                            languages.forEach { (code, name) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedLanguage = code
                                            showLanguageDialog = false
                                            AppLanguage.setLanguage(context, code)
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedLanguage == code,
                                        onClick = {
                                            selectedLanguage = code
                                            showLanguageDialog = false
                                            AppLanguage.setLanguage(context, code)
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Emerald,
                                            unselectedColor = GrayText
                                        )
                                    )
                                    Text(
                                        name,
                                        color = WhiteText,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showLanguageDialog = false }) {
                            Text("إغلاق", color = Emerald)
                        }
                    }
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "أصوات الأزرار",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "تشغيل المؤثر الصوتي عند الضغط",
                            color = GrayText,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = buttonSoundsEnabled,
                            onCheckedChange = { enabled ->
                                ButtonSound.setEnabled(context, enabled)
                                buttonSoundsEnabled = enabled
                                if (enabled) ButtonSound.play(context)
                            }
                        )
                    }
                    Text(
                        "يمكنك تشغيل الصوت أو إيقافه في أي وقت. يتم حفظ اختيارك.",
                        color = GrayText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "إشعارات التحديثات",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "تفعيل خيار الإشعارات",
                            color = GrayText,
                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = {
                                notificationsEnabled = it
                            }
                        )
                    }

                    Text(
                        "هذا المفتاح يحفظ التفضيل داخل الشاشة فقط حاليًا. الإشعارات التلقائية تحتاج إلى إعداد إضافي.",
                        color = GrayText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SectionTitle("الفقاعة العائمة للأوامر")

            Card(
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "أوامر Minecraft معك أثناء اللعب",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "شغّل الدائرة لتظهر فوق التطبيقات، ثم افتحها للبحث عن الأوامر ونسخها.",
                        color = GrayText,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = rememberSoundClick({
                            if (!Settings.canDrawOverlays(context)) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                                Toast.makeText(
                                    context,
                                    "امنح MineHub إذن الظهور فوق التطبيقات، ثم ارجع واضغط تشغيل مرة أخرى.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                ContextCompat.startForegroundService(
                                    context,
                                    Intent(context, FloatingCommandService::class.java)
                                )
                                Toast.makeText(
                                    context,
                                    "تم إرسال طلب تشغيل الفقاعة.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                    ) {
                        Text("تشغيل الفقاعة العائمة", color = Color.Black)
                    }

                    OutlinedButton(
                        onClick = rememberSoundClick({
                            context.stopService(
                                Intent(context, FloatingCommandService::class.java)
                            )
                            Toast.makeText(
                                context,
                                "تم إرسال طلب إيقاف الفقاعة.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إيقاف الفقاعة العائمة", color = WhiteText)
                    }

                    Text(
                        "ملاحظة: قد لا تظهر الفقاعة فوق بعض الشاشات المحمية أو شاشات النظام.",
                        color = GrayText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "MineHub",
                color = Gold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                "الإصدار 2.0 • اصنع أسطورتك",
                color = GrayText,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MoreDetailScreen(
    section: String,
    onBack: () -> Unit
) {
    if (section == "skins") {
        SkinHubScreen(onBack = onBack)
        return
    }

    if (section == "resources") {
        ResourcesScreen(onBack = onBack)
        return
    }

    if (section == "farmer") {
        FarmerTradeScreen(onBack = onBack)
        return
    }

    if (section == "librarian") {
        LibrarianTradeScreen(onBack = onBack)
        return
    }

    if (section == "smith") {
        SmithTradeScreen(onBack = onBack)
        return
    }

    if (section == "cartographer") {
        CartographerTradeScreen(onBack = onBack)
        return
    }

    val title = when (section) {
        "farmer" -> "القروي المزارع"
        "librarian" -> "القروي أمين المكتبة"
        "smith" -> "صانع الأدوات والأسلحة"
        "cartographer" -> "القروي رسام الخرائط"
        "skins" -> "السكنات"
        "resources" -> "حزم الموارد"
        else -> "تفاصيل القسم"
    }

    val emoji = when (section) {
        "farmer" -> "🌾"
        "librarian" -> "📚"
        "smith" -> "⚒️"
        "cartographer" -> "🗺️"
        "skins" -> "🎨"
        "resources" -> "🧱"
        else -> "◆"
    }

    val description = when (section) {
        "farmer" ->
            "القروي المزارع متخصص في تجارة المحاصيل وبعض الأطعمة. يمكنه مساعدتك في الحصول على الزمرد مقابل المحاصيل."

        "librarian" ->
            "أمين المكتبة من أهم القرويين؛ فقد يعرض كتبًا مسحورة ومواد مرتبطة بالكتب والتجارة."

        "smith" ->
            "يوجد صانع الأدوات وصانع الأسلحة، ولكل منهما محطة عمل وتجارة مختلفة."

        "cartographer" ->
            "رسام الخرائط يساعدك على شراء الخرائط وبعض الأدوات التي تفيدك في الاستكشاف."

        "skins" ->
            "هذا القسم مخصص للسكنات التي يمكنك استخدامها لتغيير مظهر شخصيتك في Minecraft."

        "resources" ->
            "حزم الموارد تغيّر مظهر اللعبة، مثل الخامات والأصوات وبعض عناصر الواجهة."

        else -> "معلومات هذا القسم."
    }

    val tips = when (section) {
        "farmer" -> listOf(
            "محطة عمل المزارع هي السمّادة (Composter).",
            "قد يتاجر بالقمح والجزر والبطاطس والبنجر، وتختلف الصفقات حسب المستوى والإصدار.",
            "إتمام الصفقات يساعد القروي على رفع مستواه وفتح عروض إضافية."
        )

        "librarian" -> listOf(
            "محطة عمل أمين المكتبة هي المنصة (Lectern).",
            "قد يعرض كتبًا مسحورة ومواد ورقية وكتبًا.",
            "تختلف عروض التجارة بحسب مستوى القروي وإصدار اللعبة."
        )

        "smith" -> listOf(
            "محطة عمل صانع الأدوات هي طاولة الحدادة (Smithing Table).",
            "محطة عمل صانع الأسلحة هي حجر الجلخ (Grindstone).",
            "قد يبيعان أدوات وأسلحة، وتختلف العروض حسب مستوى القروي."
        )

        "cartographer" -> listOf(
            "محطة عمل رسام الخرائط هي طاولة رسم الخرائط (Cartography Table).",
            "يمكنه التجارة بالورق والخرائط وبعض أدوات الاستكشاف.",
            "قد تختلف الخرائط والعروض حسب إصدار اللعبة ومستوى القروي."
        )

        "skins" -> listOf(
            "السكن يغيّر مظهر شخصيتك داخل اللعبة.",
            "تأكد من توافق السكن مع إصدار Minecraft الذي تستخدمه.",
            "مكتبة تنزيل واستيراد السكنات غير متاحة في التطبيق حاليًا."
        )

        "resources" -> listOf(
            "حزم الموارد قد تغيّر الخامات والأصوات ومظاهر عناصر اللعبة.",
            "تحقق من توافق الحزمة مع إصدار Minecraft Bedrock لديك.",
            "استعمل ملفات من مصادر موثوقة. استيراد الحزم من داخل التطبيق غير متاح حاليًا."
        )

        else -> listOf("لا توجد معلومات إضافية حاليًا.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        OutlinedButton(
            onClick = rememberSoundClick(onBack),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("العودة إلى المزيد")
        }

        Header(title)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    CardColor,
                    RoundedCornerShape(18.dp)
                )
                .padding(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 48.sp)
        }

        SectionTitle("نبذة عن القسم")

        Text(
            description,
            color = WhiteText,
            fontSize = 15.sp,
            lineHeight = 23.sp
        )

        SectionTitle("معلومات ونصائح")

        tips.forEach { tip ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = CardColor
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Text(
                    "•  $tip",
                    color = WhiteText,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
