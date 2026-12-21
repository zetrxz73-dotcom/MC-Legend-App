package com.legend.mc

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CreatorBackground = Color(0xFF0B100E)
private val CreatorCard = Color(0xFF17221C)
private val CreatorGreen = Color(0xFF00C878)
private val CreatorGold = Color(0xFFFFC857)
private val CreatorWhite = Color(0xFFF2F5F2)

data class WorldCreatorConfig(
    val name: String,
    val worldType: String,
    val difficulty: String,
    val gameMode: String,
    val seed: String,
    val hardcore: Boolean
)

@Composable
fun WorldCreatorScreen(
    onBack: () -> Unit,
    onCreate: (WorldCreatorConfig) -> Unit,
    initialConfig: WorldCreatorConfig? = null
) {
    var worldName by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.name ?: "")
    }
    var worldType by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.worldType ?: "عالم الجزر")
    }
    var difficulty by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.difficulty ?: "عادي")
    }
    var gameMode by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.gameMode ?: "Survival")
    }
    var seed by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.seed ?: "")
    }
    var hardcore by rememberSaveable(initialConfig?.name) {
        mutableStateOf(initialConfig?.hardcore ?: false)
    }
    var showNameError by remember { mutableStateOf(false) }

    val worldTypes = listOf(
        "عالم الجزر",
        "عالم الممالك",
        "عالم الغابات",
        "عالم البقاء",
        "عالم الكهوف"
    )

    val difficulties = listOf("عادي", "صعب", "جنوني")
    val gameModes = listOf("Survival", "Creative", "Adventure")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreatorBackground)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(MineHubStrings.text("creator_back"))
        }

        Spacer(Modifier.height(18.dp))

        Text(
            if (initialConfig == null) MineHubStrings.text("creator_title_new") else MineHubStrings.text("creator_title_edit"),
            color = CreatorGold,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            MineHubStrings.text("creator_intro"),
            color = CreatorWhite,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))

        CreatorSection(MineHubStrings.text("creator_world_name"))

        OutlinedTextField(
            value = worldName,
            onValueChange = {
                worldName = it
                showNameError = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(MineHubStrings.text("creator_name_hint")) },
            singleLine = true,
            isError = showNameError
        )

        if (showNameError) {
            Text(
                MineHubStrings.text("creator_name_error"),
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        CreatorSection(MineHubStrings.text("creator_world_type"))

        CreatorOptions(
            options = worldTypes,
            selected = worldType,
            onSelect = { worldType = it }
        )

        CreatorSection(MineHubStrings.text("creator_difficulty"))

        CreatorOptions(
            options = difficulties,
            selected = difficulty,
            onSelect = {
                difficulty = it
                if (it != "جنوني") hardcore = false
            }
        )

        CreatorSection(MineHubStrings.text("creator_game_mode"))

        CreatorOptions(
            options = gameModes,
            selected = gameMode,
            onSelect = {
                gameMode = it
                if (it != "Survival") hardcore = false
            }
        )

        CreatorSection(MineHubStrings.text("creator_seed"))

        OutlinedTextField(
            value = seed,
            onValueChange = { seed = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(MineHubStrings.text("creator_seed_hint")) },
            singleLine = true
        )

        CreatorSection(MineHubStrings.text("creator_hardcore"))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = CreatorCard
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(15.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        MineHubStrings.text("creator_hardcore_title"),
                        color = CreatorGold,
                        fontWeight = FontWeight.Bold
                    )

                    Switch(
                        checked = hardcore,
                        onCheckedChange = {
                            hardcore = it
                            if (it) difficulty = "جنوني"
                        },
                        enabled = difficulty == "جنوني" && gameMode == "Survival"
                    )
                }

                Text(
                    MineHubStrings.text("creator_hardcore_desc"),
                    color = CreatorWhite,
                    fontSize = 12.sp,
                    lineHeight = 20.sp
                )

                if (difficulty != "جنوني" || gameMode != "Survival") {
                    Text(
                        MineHubStrings.text("creator_hardcore_requirement"),
                        color = CreatorGold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                if (worldName.isBlank()) {
                    showNameError = true
                } else {
                    onCreate(
                        WorldCreatorConfig(
                            name = worldName.trim(),
                            worldType = worldType,
                            difficulty = difficulty,
                            gameMode = gameMode,
                            seed = seed.trim(),
                            hardcore = hardcore
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CreatorGreen
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                if (initialConfig == null) MineHubStrings.text("creator_continue") else MineHubStrings.text("creator_save_changes"),
                color = Color.Black,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            if (initialConfig == null)
                MineHubStrings.text("creator_after_create")
            else
                MineHubStrings.text("creator_after_edit"),
            color = CreatorWhite.copy(alpha = 0.65f),
            fontSize = 11.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun CreatorSection(title: String) {
    Text(
        title,
        color = CreatorGold,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 20.dp, bottom = 9.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatorOptions(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = { Text(creatorOptionLabel(option)) }
            )
        }
    }
}


@Composable
private fun creatorOptionLabel(option: String): String = when (option) {
    "عالم الجزر" -> MineHubStrings.text("type_islands")
    "عالم الممالك" -> MineHubStrings.text("type_kingdoms")
    "عالم الغابات" -> MineHubStrings.text("type_forest")
    "عالم البقاء" -> MineHubStrings.text("type_survival")
    "عالم الكهوف" -> MineHubStrings.text("type_caves")
    "عادي" -> MineHubStrings.text("difficulty_normal")
    "صعب" -> MineHubStrings.text("difficulty_hard")
    "جنوني" -> MineHubStrings.text("difficulty_insane")
    "Survival" -> MineHubStrings.text("game_mode_survival")
    "Creative" -> MineHubStrings.text("game_mode_creative")
    "Adventure" -> MineHubStrings.text("game_mode_adventure")
    else -> option
}
