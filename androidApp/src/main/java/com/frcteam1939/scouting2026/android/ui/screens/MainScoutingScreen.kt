package com.frcteam1939.scouting2026.android.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.ui.CompactTypography
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.isCompactWidth
import com.frcteam1939.scouting2026.android.ui.navigation.AppRoutes
import com.frcteam1939.scouting2026.android.ui.navigation.BottomBarTab
import com.frcteam1939.scouting2026.android.ui.navigation.ScoutingBottomBar
import com.frcteam1939.scouting2026.android.ui.navigation.TAB_ANIMATION_MILLIS
import com.frcteam1939.scouting2026.android.ui.templates.ButtonBarTemplate
import com.frcteam1939.scouting2026.android.ui.templates.CheckboxFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.DiscardAnswersDialog
import com.frcteam1939.scouting2026.android.ui.templates.DropdownFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.FormPageHeader
import com.frcteam1939.scouting2026.android.ui.templates.RebuiltHubScoringFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.RebuiltStartingPositionTemplate
import com.frcteam1939.scouting2026.android.ui.templates.SubmitFormButton
import com.frcteam1939.scouting2026.android.ui.templates.SwitchFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.TextboxFieldTemplate
import com.frcteam1939.scouting2026.android.utils.getTeamAvatar
import com.frcteam1939.scouting2026.feature.events.getTeamNameByNumber
import com.frcteam1939.scouting2026.feature.forms.model.ButtonBar
import com.frcteam1939.scouting2026.feature.forms.model.Checkbox
import com.frcteam1939.scouting2026.feature.forms.model.Dropdown
import com.frcteam1939.scouting2026.feature.forms.model.RebuiltHubScoring
import com.frcteam1939.scouting2026.feature.forms.model.RebuiltStartingPosition
import com.frcteam1939.scouting2026.feature.forms.model.Switch
import com.frcteam1939.scouting2026.feature.forms.model.Textbox
import com.frcteam1939.scouting2026.feature.scouting.ScoutingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val matchTabs = listOf(
    BottomBarTab("Auto", Icons.Default.FlashOn),
    BottomBarTab("Teleop", Icons.Default.VideogameAsset),
    BottomBarTab("Endgame", Icons.Default.EmojiEvents),
)

@Composable
fun MatchScoutingScreen(navController: NavController, scoutingViewModel: ScoutingViewModel) {
    val currentPage by scoutingViewModel.currentPage.collectAsState()
    val team by scoutingViewModel.selectedTeam.collectAsState()
    var teamName by remember { mutableStateOf("") }
    var teamAvatar by remember { mutableStateOf<ImageBitmap?>(null) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    // Keeps each tab's scroll position
    val tabStateHolder = rememberSaveableStateHolder()

    // The bar follows selectedPage right away. The form fades out first and only then swaps,
    // because building it would freeze the pill halfway.
    var selectedPage by remember { mutableStateOf(currentPage) }
    val formAlpha = remember { Animatable(1f) }

    LaunchedEffect(selectedPage) {
        if (selectedPage != scoutingViewModel.currentPage.value) {
            formAlpha.animateTo(0f, tween(TAB_ANIMATION_MILLIS))
            scoutingViewModel.changeCurrentPage(selectedPage)
            // Let the new form draw once before fading it in
            repeat(2) { withFrameNanos { } }
        }
        formAlpha.animateTo(1f, tween(TAB_ANIMATION_MILLIS))
    }

    LaunchedEffect(team) {
        teamName = getTeamNameByNumber(team)
        teamAvatar = withContext(Dispatchers.IO) { getTeamAvatar(team) }
    }

    fun exitMatch() {
        navController.popBackStack(AppRoutes.MatchScouting.SCOUT_MATCHES, inclusive = false)
    }

    BackHandler {
        when {
            selectedPage != "Auto" -> selectedPage = "Auto"
            scoutingViewModel.hasUnsavedMatchData() -> confirmDiscard = true
            else -> navController.popBackStack()
        }
    }

    MaterialTheme(
        typography = if (isCompactWidth()) CompactTypography else MaterialTheme.typography
    ) {
        if (confirmDiscard) {
            DiscardAnswersDialog(
                title = "Exit without saving?",
                text = "Everything you entered for team $team in this match will be deleted.",
                onDismiss = { confirmDiscard = false },
                onDiscard = { exitMatch() }
            )
        }

        Scaffold(
            bottomBar = {
                ScoutingBottomBar(
                    tabs = matchTabs,
                    selectedIndex = matchTabs.indexOfFirst { it.label == selectedPage },
                    onTabSelected = { selectedPage = matchTabs[it].label }
                )
            }
        ) { innerPadding ->
            tabStateHolder.SaveableStateProvider(currentPage) {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .graphicsLayer { alpha = formAlpha.value }
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MatchScoutingInfoBar(scoutingViewModel, currentPage, team, teamName, teamAvatar)
                    when (currentPage) {
                        "Auto" -> ScoutAutoScreen(scoutingViewModel)
                        "Teleop" -> ScoutTeleopScreen(scoutingViewModel)
                        "Endgame" -> ScoutEndgameScreen(
                            navController = navController,
                            scoutingViewModel = scoutingViewModel,
                            onExit = {
                                if (scoutingViewModel.hasUnsavedMatchData()) confirmDiscard = true else exitMatch()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchScoutingInfoBar(
    scoutingViewModel: ScoutingViewModel,
    gameSection: String,
    team: String,
    teamName: String,
    teamAvatar: ImageBitmap?
) {
    val matchNumber by scoutingViewModel.matchNumber.collectAsState()

    FormPageHeader(
        // The short title leaves room for the tags on phones
        title = if (isCompactWidth()) gameSection else "Scouting $gameSection",
        team = team,
        teamName = teamName,
        teamAvatar = teamAvatar
    ) {
        TagsAndWarnings.MatchNumberTag(matchNumber, "qm") //TODO: Make this adaptively change by match type
        TagsAndWarnings.RobotAssignmentTag(scoutingViewModel.deviceRobotAssignment)
    }
}

@Composable
private fun ScoutAutoScreen(scoutingViewModel: ScoutingViewModel) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 0,
                label = "Scouter Name",
                singleLine = true,
                forceNumberInput = false
            )
        )
        RebuiltStartingPositionTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = RebuiltStartingPosition(
                id = 1,
                label = "Starting Position"
            )
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 2,
                label = "Robot is preloaded?"
            )
        )
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 3,
                label = "Robot picks up from...",
                options = listOf("Depot", "Outpost", "Alliance Zone (Ground)", "Neutral Zone")
            )
        )
        RebuiltHubScoringFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = RebuiltHubScoring(
                id = 4,
                label = "Hub Scoring"
            ),
            auto = true
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 5,
                label = "Robot climbs tower?"
            )
        )
    }
}

@Composable
private fun ScoutTeleopScreen(scoutingViewModel: ScoutingViewModel) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 0,
                label = "Travel",
                options = listOf("Under trench?", "Over bump?")
            )
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 1,
                label = "Difficulty travelling (explain in qualitative)"
            )
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 2,
                label = "Plays defense"
            )
        )
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 3,
                label = "Robot picks up from...",
                options = listOf("Depot", "Outpost", "Ground")
            )
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 4,
                label = "Pushes fuel into outpost"
            )
        )
        ButtonBarTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = ButtonBar(
                id = 5,
                label = "Ferry volume",
                options = listOf("Low", "Medium", "High", "Very High")
            )
        )
        RebuiltHubScoringFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = RebuiltHubScoring(
                id = 6,
                label = "Hub Scoring"
            ),
            auto = false
        )
    }
}

@Composable
private fun ScoutEndgameScreen(
    navController: NavController,
    scoutingViewModel: ScoutingViewModel,
    onExit: () -> Unit
) {
    val team by scoutingViewModel.selectedTeam.collectAsState()
    val matchNumber by scoutingViewModel.matchNumber.collectAsState()

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DropdownFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Dropdown(
                id = 0,
                label = "Tower level",
                options = listOf("Did not climb", "Level 1", "Level 2", "Level 3")
            )
        )
        SwitchFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Switch(
                id = 1,
                label = "Robot died during match?"
            )
        )
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 2,
                label = "Qualitative notes",
                singleLine = false,
                forceNumberInput = false
            )
        )
        SubmitFormButton(
            text = "Submit Match Data",
            confirmTitle = "Submit match data?",
            confirmText = "This saves your answers for team $team in match $matchNumber.",
            onSubmit = {
                scoutingViewModel.saveMatchData()
                navController.popBackStack(AppRoutes.MatchScouting.SCOUT_MATCHES, inclusive = false)
            }
        )
        OutlinedButton(
            onClick = dropUnlessResumed { onExit() },
            modifier = Modifier.padding(top = 24.dp).heightIn(min = 48.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(text = "Exit without saving", style = MaterialTheme.typography.labelMedium)
        }
    }
}
