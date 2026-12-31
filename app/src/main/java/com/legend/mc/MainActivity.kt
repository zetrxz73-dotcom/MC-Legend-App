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
import androidx.compose.foundation.layout.RowScope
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
        super.onCreate(savedInstanceState)
        AppLanguage.applySavedLanguage(this)
        ButtonSound.initialize(applicationContext)
        UpdateSettings.sync(this)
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

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CardColor,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 7.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PremiumNavItem(MineHubStrings.text("home"), "⌂", selectedTab == 0) {
                        selectedTab = 0
                    }
                    PremiumNavItem(MineHubStrings.text("commands"), "⌘", selectedTab == 1) {
                        selectedTab = 1
                    }
                    AssistantNavButton(selectedTab == 2) {
                        selectedTab = 2
                    }
                    PremiumNavItem(MineHubStrings.text("world"), "◎", selectedTab == 3) {
                        selectedTab = 3
                    }
                    PremiumNavItem(MineHubStrings.text("more"), "☰", selectedTab == 4) {
                        selectedTab = 4
                    }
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
private fun RowScope.PremiumNavItem(
    label: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = rememberSoundClick(onClick))
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    if (selected) Emerald.copy(alpha = 0.16f) else Color.Transparent,
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                icon,
                color = if (selected) Emerald else GrayText,
                fontSize = 21.sp
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = if (selected) Emerald else GrayText,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.AssistantNavButton(
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = rememberSoundClick(onClick)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(49.dp)
                .background(
                    if (selected) Gold else Emerald,
                    RoundedCornerShape(17.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("✦", color = DarkBackground, fontSize = 29.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            MineHubStrings.text("assistant"),
            color = if (selected) Gold else Emerald,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun Header(subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp, bottom = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(49.dp)
                .background(Emerald.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("◆", color = Emerald, fontSize = 29.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "MineHub",
                color = Gold,
                fontSize = 23.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            Text(subtitle, color = GrayText, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier
                .background(Emerald.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text("LEGEND", color = Emerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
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
            .padding(vertical = 5.dp)
            .clickable(onClick = rememberSoundClick(onClick)),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Emerald.copy(alpha = 0.12f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 25.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = WhiteText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(description, color = GrayText, fontSize = 11.sp)
            }
            Text("›", color = Emerald, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(onNavigate: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Header(MineHubStrings.text("home_header"))
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF15382A)),
                shape = RoundedCornerShape(23.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(
                        "MINECRAFT • BEDROCK",
                        color = Emerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        MineHubStrings.text("home_welcome"),
                        color = Gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        MineHubStrings.text("home_intro"),
                        color = WhiteText,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = rememberSoundClick({ onNavigate(1) }),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text(
                            MineHubStrings.text("discover_commands"),
                            color = DarkBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle(MineHubStrings.text("home_sections"))
                Spacer(Modifier.weight(1f))
                Text("5", color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            FeatureCard(
                "⌘",
                MineHubStrings.text("feature_commands"),
                MineHubStrings.text("feature_commands_desc")
            ) { onNavigate(1) }
        }
        item {
            FeatureCard(
                "✦",
                MineHubStrings.text("feature_assistant"),
                MineHubStrings.text("feature_assistant_desc")
            ) { onNavigate(2) }
        }
        item {
            FeatureCard(
                "◎",
                MineHubStrings.text("feature_worlds"),
                MineHubStrings.text("feature_worlds_desc")
            ) { onNavigate(3) }
        }
        item {
            FeatureCard(
                "🧑‍🌾",
                MineHubStrings.text("feature_villagers"),
                MineHubStrings.text("feature_villagers_desc")
            ) { onNavigate(4) }
        }
        item {
            FeatureCard(
                "🎨",
                MineHubStrings.text("feature_skins"),
                MineHubStrings.text("feature_skins_desc")
            ) { onNavigate(4) }
        }
        item {
            Spacer(Modifier.height(72.dp))
            Text(
                MineHubStrings.text("home_footer"),
                color = GrayText,
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            )
        }
    }
}

@Composable
private fun CommandsScreen() {
    val language = androidx.compose.ui.platform.LocalConfiguration.current
        .locales[0]?.language ?: "ar"
    val allLabel = MineHubStrings.text("all")
    var search by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("__ALL__") }
    val clipboard = LocalClipboardManager.current

    val categories = listOf("__ALL__") + CommandLibrary.categories
    val searchedCommands = if (search.isBlank()) {
        commandLibrary
    } else {
        CommandLibrary.search(search, limit = commandLibrary.size)
    }
    val filteredCommands = searchedCommands.filter { command ->
        selectedCategory == "__ALL__" || command.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Header(MineHubStrings.text("commands_header"))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(MineHubStrings.text("search_command")) },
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
                val categoryLabel = if (category == "__ALL__") {
                    allLabel
                } else {
                    CommandTranslations.categoryLabel(category, language)
                }
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = rememberSoundClick({ selectedCategory = category }),
                    label = { Text(categoryLabel) }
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
                    language = language,
                    onCopy = {
                        clipboard.setText(AnnotatedString(command.command))
                    }
                )
            }
            if (filteredCommands.isEmpty()) {
                item {
                    Text(
                        MineHubStrings.text("no_commands_found"),
                        color = GrayText,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommandCard(
    command: MCCommand,
    language: String,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text(CommandTranslations.name(command, language), color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(command.command, color = Emerald, fontSize = 14.sp)
            Spacer(Modifier.height(5.dp))
            Text(CommandTranslations.description(command, language), color = GrayText, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = rememberSoundClick(onCopy),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text(MineHubStrings.text("copy_command"), color = Color.Black)
            }
        }
    }
}

@Composable
private fun AssistantScreen() {
    val language = androidx.compose.ui.platform.LocalConfiguration.current
        .locales[0]?.language ?: "ar"
    val assistantEmpty = MineHubStrings.text("assistant_empty")
    val assistantNoAnswer = MineHubStrings.text("assistant_no_answer")
    var question by rememberSaveable { mutableStateOf("") }
    var answer by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Header(MineHubStrings.text("assistant_header"))
        Card(
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    MineHubStrings.text("assistant_title"),
                    color = Gold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    MineHubStrings.text("assistant_intro"),
                    color = GrayText
                )
                Spacer(Modifier.height(15.dp))
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(MineHubStrings.text("assistant_placeholder")) }
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = rememberSoundClick({
                        val query = question.trim()
                        val found = CommandLibrary.search(query, limit = 3)
                        answer = when {
                            query.isBlank() -> assistantEmpty
                            found.isNotEmpty() -> found.joinToString("\n\n") {
                                "${CommandTranslations.name(it, language)}\n${it.command}\n${CommandTranslations.description(it, language)}"
                            }
                            else -> assistantNoAnswer
                        }
                    }),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) {
                    Text(MineHubStrings.text("assistant_ask"), color = Color.Black)
                }
                if (answer.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Text(MineHubStrings.text("assistant_answer"), color = Emerald, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(answer, color = WhiteText)
                }
            }
        }
        SectionTitle(MineHubStrings.text("assistant_examples"))
        listOf(
            MineHubStrings.text("example_time"),
            MineHubStrings.text("example_diamond"),
            MineHubStrings.text("example_villager"),
            MineHubStrings.text("example_fly")
        ).forEach { example ->
            Text("• $example", color = GrayText, modifier = Modifier.padding(vertical = 6.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(
            MineHubStrings.text("assistant_note"),
            color = GrayText,
            fontSize = 11.sp
        )
    }
}


@Composable
private fun WorldScreen() {
    val context = LocalContext.current
    val hubDeleteError = MineHubStrings.text("hub_delete_error")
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
        MineHubStrings.text("challenge_summary_1"),
        MineHubStrings.text("challenge_summary_2"),
        MineHubStrings.text("challenge_summary_3"),
        MineHubStrings.text("challenge_summary_4"),
        MineHubStrings.text("challenge_summary_5")
    )

    val worlds = listOf(
        Triple("🏝️", MineHubStrings.text("type_islands"), MineHubStrings.text("world_islands_desc")),
        Triple("🏰", MineHubStrings.text("type_kingdoms"), MineHubStrings.text("world_kingdoms_desc")),
        Triple("🌲", MineHubStrings.text("type_forest"), MineHubStrings.text("world_forest_desc"))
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
            "islands" -> MineHubStrings.text("detail_title_islands")
            "kingdoms" -> MineHubStrings.text("detail_title_kingdoms")
            "forest" -> MineHubStrings.text("detail_title_forest")
            "challenge_1" -> MineHubStrings.text("detail_title_challenge_1")
            "challenge_2" -> MineHubStrings.text("detail_title_challenge_2")
            "challenge_3" -> MineHubStrings.text("detail_title_challenge_3")
            "challenge_4" -> MineHubStrings.text("detail_title_challenge_4")
            "challenge_5" -> MineHubStrings.text("detail_title_challenge_5")
            else -> MineHubStrings.text("detail_title_default")
        }

        val description = challengeData?.first ?: when (selectedDetail) {
            "islands" -> MineHubStrings.text("world_islands_desc")
            "kingdoms" -> MineHubStrings.text("world_kingdoms_desc")
            "forest" -> MineHubStrings.text("world_forest_desc")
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


        val challengeEnglish = mapOf(
            "1|عادي" to (
                "Start without ready-made tools, gather your own resources, and survive for seven days." to listOf(
                    "Gather wood and craft your basic tools.",
                    "Collect food and build a simple shelter.",
                    "Craft armor and protect yourself from monsters.",
                    "Complete seven days of survival."
                )
            ),
            "1|صعب" to (
                "Survive for 14 days with limited resources and without using diamond armor." to listOf(
                    "Do not use ready-made chests or resources.",
                    "Do not sleep more than three times during the challenge.",
                    "Defeat ten hostile mobs at night.",
                    "Complete 14 days without dying."
                )
            ),
            "1|جنوني" to (
                "Challenge yourself to survive for 30 days without dying, without diamond armor or sleeping." to listOf(
                    "Start without tools or ready-made food.",
                    "Sleeping is forbidden throughout the challenge.",
                    "Do not use diamond armor or a Totem of Undying.",
                    "Complete 30 days without dying."
                )
            ),
            "2|عادي" to (
                "Start on a floating island and build a safe home using the available resources." to listOf(
                    "Gather the resources available on the island.",
                    "Create a source of food.",
                    "Expand the island using bridges.",
                    "Build a safe home high in the sky."
                )
            ),
            "2|صعب" to (
                "Live on a small island with limited resources, without using the mainland." to listOf(
                    "Do not travel down to the mainland.",
                    "Use resources carefully and avoid wasting them.",
                    "Create a farm and a steady food supply.",
                    "Expand the island and build a protected base."
                )
            ),
            "2|جنوني" to (
                "Build a floating kingdom without relying on the mainland, with extremely limited resources." to listOf(
                    "Do not use resources from the mainland.",
                    "Do not fall off the island during the challenge.",
                    "Create a farm and a resource storage area.",
                    "Build a complete floating castle."
                )
            ),
            "3|عادي" to (
                "Create a small village, gather villagers, and protect them from monsters." to listOf(
                    "Gather at least two villagers.",
                    "Provide houses and beds.",
                    "Build lighting and fences around the village.",
                    "Protect the villagers from monsters."
                )
            ),
            "3|صعب" to (
                "Build a complete village and protect at least five villagers without losing any of them." to listOf(
                    "Gather at least five villagers.",
                    "Provide different professions for the villagers.",
                    "Build walls and watchtowers.",
                    "Protect all villagers from monster attacks."
                )
            ),
            "3|جنوني" to (
                "Build a fortified villager kingdom and protect its people while facing monster raids." to listOf(
                    "Gather at least ten villagers.",
                    "Provide houses, professions, and food.",
                    "Build strong defenses around the kingdom.",
                    "Face a raid and keep all villagers alive."
                )
            ),
            "4|عادي" to (
                "Explore caves and collect ores and treasures while trying to survive underground." to listOf(
                    "Carry torches and food.",
                    "Craft suitable mining tools.",
                    "Collect iron, coal, and other ores.",
                    "Explore a cave and return safely to your base."
                )
            ),
            "4|صعب" to (
                "Explore caves with limited resources and collect diamonds without returning to the surface." to listOf(
                    "Do not return to the surface.",
                    "Use only iron armor.",
                    "Collect at least five diamonds.",
                    "Find a deep cave and explore it completely."
                )
            ),
            "4|جنوني" to (
                "Stay underground throughout the challenge, explore dangerous caves, and collect rare treasures." to listOf(
                    "Do not sleep or return to the surface.",
                    "Do not use diamond armor.",
                    "Explore a deep cave and a dangerous area.",
                    "Collect ten diamonds and defeat a powerful monster."
                )
            ),
            "5|عادي" to (
                "Test your building skills by creating a beautiful castle within one in-game day." to listOf(
                    "Choose a suitable location for the castle.",
                    "Gather stone and wood.",
                    "Design towers, walls, and a gate.",
                    "Complete the castle within one in-game day."
                )
            ),
            "5|صعب" to (
                "Build a large castle with multiple towers and defensive details within one in-game day." to listOf(
                    "Use at least three types of blocks.",
                    "Build four towers and complete walls.",
                    "Add a defensive gate and interior rooms.",
                    "Complete the castle within one in-game day."
                )
            ),
            "5|جنوني" to (
                "Create a fortified kingdom with a main castle, walls, a village, and complete facilities." to listOf(
                    "Build a huge main castle.",
                    "Create multiple defensive walls and towers.",
                    "Add a village, farms, and organized roads.",
                    "Complete the kingdom within one in-game day."
                )
            )
        )

        val challengeLanguage = androidx.compose.ui.platform.LocalConfiguration.current
            .locales[0]?.language ?: "ar"
        val englishChallenge = if (challengeLanguage == "en" && challengeIndex != null) {
            challengeEnglish["$challengeIndex|$selectedDifficulty"]
        } else null
        val displayedDescription = englishChallenge?.first ?: description
        val displayedTips = englishChallenge?.second ?: tips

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
                Text(MineHubStrings.text("detail_back"))
            }

            Header(title)

            if (challengeIndex != null) {
                SectionTitle(MineHubStrings.text("detail_difficulty"))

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
                                        "عادي" -> "🟢 ${MineHubStrings.text("difficulty_normal")}"
                                        "صعب" -> "🟠 ${MineHubStrings.text("difficulty_hard")}"
                                        else -> "🔴 ${MineHubStrings.text("difficulty_insane")}"
                                    }
                                )
                            }
                        )
                    }
                }

                Text(
                    when (selectedDifficulty) {
                        "عادي" -> MineHubStrings.text("detail_normal_desc")
                        "صعب" -> MineHubStrings.text("detail_hard_desc")
                        else -> MineHubStrings.text("detail_insane_desc")
                    },
                    color = Gold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            SectionTitle(MineHubStrings.text("detail_overview"))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    displayedDescription,
                    color = WhiteText,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }

            SectionTitle(MineHubStrings.text("detail_instructions"))

            displayedTips.forEachIndexed { index, tip ->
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
                "challenge_1" -> MineHubStrings.text("detail_create_1")
                "challenge_2" -> MineHubStrings.text("detail_create_2")
                "challenge_3" -> MineHubStrings.text("detail_create_3")
                "challenge_4" -> MineHubStrings.text("detail_create_4")
                "challenge_5" -> MineHubStrings.text("detail_create_5")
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
        Header(MineHubStrings.text("hub_header"))
        Text(
            MineHubStrings.text("hub_intro"),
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
                    MineHubStrings.text("hub_welcome"),
                    color = Gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    MineHubStrings.text("hub_welcome_desc"),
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
            ) { Text(MineHubStrings.text("hub_explore")) }

            OutlinedButton(
                onClick = rememberSoundClick({ selectedHubSection = "saved" }),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedHubSection == "saved") Emerald else Color.Transparent,
                    contentColor = if (selectedHubSection == "saved") Color.Black else WhiteText
                )
            ) { Text(MineHubStrings.text("hub_saved")) }

            OutlinedButton(
                onClick = rememberSoundClick({ selectedHubSection = "challenges" }),
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedHubSection == "challenges") Emerald else Color.Transparent,
                    contentColor = if (selectedHubSection == "challenges") Color.Black else WhiteText
                )
            ) { Text(MineHubStrings.text("hub_challenges")) }
        }

        Button(
            onClick = rememberSoundClick({ showWorldCreator = true }),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald)
        ) {
            Text(MineHubStrings.text("hub_create"), color = Color.Black, fontWeight = FontWeight.Bold)
        }

        if (selectedHubSection == "worlds" || selectedHubSection.isEmpty()) {
            SectionTitle(MineHubStrings.text("hub_explore_title"))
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
            SectionTitle(MineHubStrings.text("hub_saved_title"))
            savedWorlds.forEach { world ->
                val displayWorldType = when (world.worldType) {
                    "عالم الجزر" -> MineHubStrings.text("type_islands")
                    "عالم الممالك" -> MineHubStrings.text("type_kingdoms")
                    "عالم الغابات" -> MineHubStrings.text("type_forest")
                    "عالم البقاء" -> MineHubStrings.text("type_survival")
                    "عالم الكهوف" -> MineHubStrings.text("type_caves")
                    else -> world.worldType
                }
                val displayDifficulty = when (world.difficulty) {
                    "عادي" -> MineHubStrings.text("difficulty_normal")
                    "صعب" -> MineHubStrings.text("difficulty_hard")
                    "جنوني" -> MineHubStrings.text("difficulty_insane")
                    else -> world.difficulty
                }
                val displayGameMode = when (world.gameMode) {
                    "Survival" -> MineHubStrings.text("game_mode_survival")
                    "Creative" -> MineHubStrings.text("game_mode_creative")
                    "Adventure" -> MineHubStrings.text("game_mode_adventure")
                    else -> world.gameMode
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(world.name, color = WhiteText, fontWeight = FontWeight.Bold)
                        Text(
                            "$displayWorldType • $displayDifficulty • $displayGameMode" +
                                if (world.hardcore) " • ${MineHubStrings.text("hub_hardcore")}" else "",
                            color = GrayText,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = rememberSoundClick({ requestWorldExport(world) })
                            ) {
                                Text(MineHubStrings.text("hub_export"))
                            }
                            OutlinedButton(
                                onClick = rememberSoundClick({
                                    editingWorld = world
                                    showWorldCreator = true
                                })
                            ) {
                                Text(MineHubStrings.text("hub_edit"))
                            }
                            OutlinedButton(
                                onClick = rememberSoundClick({
                                    val deleted = WorldStorage.delete(context, world.name)
                                    refreshSavedWorlds()
                                    if (!deleted) Toast.makeText(context, hubDeleteError, Toast.LENGTH_SHORT).show()
                                })
                            ) {
                                Text(MineHubStrings.text("hub_delete"))
                            }
                        }
                    }
                }
            }
        } else {
            SectionTitle(MineHubStrings.text("hub_saved_empty_title"))
            if (worldLoadError != null) {
                Text(
                    MineHubStrings.text("hub_load_error") +
                        (worldLoadError ?: ""),
                    color = Color(0xFFFF8A80),
                    fontSize = 13.sp
                )
                OutlinedButton(
                    onClick = rememberSoundClick({ refreshSavedWorlds() })
                ) {
                    Text(MineHubStrings.text("hub_retry"))
                }
            } else {
                Text(
                    MineHubStrings.text("hub_no_worlds"),
                    color = GrayText,
                    fontSize = 13.sp
                )
            }
        }
        }

        if (selectedHubSection.isEmpty() || selectedHubSection == "challenges") {
        Text(
            MineHubStrings.text("hub_suggested"),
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
                    Text(MineHubStrings.text("hub_suggest_another"), color = Color.Black)
                }
            }
        }

        SectionTitle(MineHubStrings.text("hub_extra_challenges"))

        challenges.forEachIndexed { index, challenge ->
            FeatureCard("🌍", MineHubStrings.text("hub_challenge") + " ${index + 1}", challenge) {
                chosenChallenge = challenge
                selectedDetail = "challenge_${index + 1}"
            }
        }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            MineHubStrings.text("hub_footer_note"),
            color = GrayText,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun MoreScreen() {
    val context = LocalContext.current
    val overlayPermissionMessage = MineHubStrings.text("more_overlay_permission")
    val floatingStartedMessage = MineHubStrings.text("more_floating_started")
    val floatingStoppedMessage = MineHubStrings.text("more_floating_stopped")
    var notificationsEnabled by remember(context) {
        mutableStateOf(
            UpdateSettings.areNotificationsEnabled(context) &&
                (android.os.Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED)
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        UpdateSettings.setNotificationsEnabled(context, granted)
        notificationsEnabled = granted
    }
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
            Header(MineHubStrings.text("more_header"))

            SectionTitle(MineHubStrings.text("more_villagers"))

            FeatureCard(
                "🌾",
                MineHubStrings.text("more_farmer"),
                MineHubStrings.text("more_farmer_desc")
            ) {
                selectedSection = "farmer"
            }

            FeatureCard(
                "📚",
                MineHubStrings.text("more_librarian"),
                MineHubStrings.text("more_librarian_desc")
            ) {
                selectedSection = "librarian"
            }

            FeatureCard(
                "⚒️",
                MineHubStrings.text("more_smith"),
                MineHubStrings.text("more_smith_desc")
            ) {
                selectedSection = "smith"
            }

            FeatureCard(
                "🗺️",
                MineHubStrings.text("more_cartographer"),
                MineHubStrings.text("more_cartographer_desc")
            ) {
                selectedSection = "cartographer"
            }

            SectionTitle(MineHubStrings.text("more_skins_resources"))

            FeatureCard(
                "🎨",
                MineHubStrings.text("more_skins"),
                MineHubStrings.text("more_skins_desc")
            ) {
                selectedSection = "skins"
            }

            FeatureCard(
                "🧱",
                MineHubStrings.text("more_resources"),
                MineHubStrings.text("more_resources_desc")
            ) {
                selectedSection = "resources"
            }

            SectionTitle(MineHubStrings.text("more_settings"))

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
                            MineHubStrings.text("more_language"),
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
                        Text(MineHubStrings.text("more_choose_language"), color = WhiteText)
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
                            Text(MineHubStrings.text("more_close"), color = Emerald)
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
                        MineHubStrings.text("more_button_sounds"),
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            MineHubStrings.text("more_sound_toggle"),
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
                        MineHubStrings.text("more_sound_desc"),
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
                        MineHubStrings.text("more_notifications"),
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            MineHubStrings.text("more_notifications_toggle"),
                            color = GrayText,
                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (!enabled) {
                                    UpdateSettings.setNotificationsEnabled(context, false)
                                    notificationsEnabled = false
                                } else if (
                                    android.os.Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    )
                                } else {
                                    UpdateSettings.setNotificationsEnabled(context, true)
                                    notificationsEnabled = true
                                }
                            }
                        )
                    }

                    Text(
                        MineHubStrings.text("more_notifications_desc"),
                        color = GrayText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            SectionTitle(MineHubStrings.text("more_floating_title"))

            Card(
                colors = CardDefaults.cardColors(containerColor = CardColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        MineHubStrings.text("more_floating_subtitle"),
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        MineHubStrings.text("more_floating_desc"),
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
                                    overlayPermissionMessage,
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                ContextCompat.startForegroundService(
                                    context,
                                    Intent(context, FloatingCommandService::class.java)
                                )
                                Toast.makeText(
                                    context,
                                    floatingStartedMessage,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                    ) {
                        Text(MineHubStrings.text("more_floating_start"), color = Color.Black)
                    }

                    OutlinedButton(
                        onClick = rememberSoundClick({
                            context.stopService(
                                Intent(context, FloatingCommandService::class.java)
                            )
                            Toast.makeText(
                                context,
                                floatingStoppedMessage,
                                Toast.LENGTH_SHORT
                            ).show()
                        }),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(MineHubStrings.text("more_floating_stop"), color = WhiteText)
                    }

                    Text(
                        MineHubStrings.text("more_floating_note"),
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
                MineHubStrings.text("more_version"),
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
        "farmer" -> MineHubStrings.text("more_farmer")
        "librarian" -> MineHubStrings.text("more_librarian")
        "smith" -> "صانع الأدوات والأسلحة"
        "cartographer" -> MineHubStrings.text("more_cartographer")
        "skins" -> MineHubStrings.text("more_skins")
        "resources" -> MineHubStrings.text("more_resources")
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
