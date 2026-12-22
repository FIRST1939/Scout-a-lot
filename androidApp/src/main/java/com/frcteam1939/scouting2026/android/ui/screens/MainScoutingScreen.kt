package com.frcteam1939.scouting2026.android.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.UserInputs
import com.frcteam1939.scouting2026.android.ui.navigation.AppRoutes
import com.frcteam1939.scouting2026.android.ui.templates.ButtonBarTemplate
import com.frcteam1939.scouting2026.android.ui.templates.CheckboxFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.DropdownFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.RebuiltHubScoringFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.RebuiltStartingPositionTemplate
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

private data class MatchTab(val page: String, val icon: ImageVector)
private val matchTabs = listOf(
    MatchTab("Auto", Icons.Default.FlashOn),
    MatchTab("Teleop", Icons.Default.VideogameAsset),
    MatchTab("Endgame", Icons.Default.EmojiEvents),
)

@Composable
fun MatchScoutingScreen(navController: NavController, scoutingViewModel: ScoutingViewModel) {
    val currentPage by scoutingViewModel.currentPage.collectAsState()
    val team by scoutingViewModel.selectedTeam.collectAsState()
    var teamName by remember { mutableStateOf("") }
    var teamAvatar by remember { mutableStateOf<ImageBitmap?>(null) }
    // Keeps each tab's scroll position
    val tabStateHolder = rememberSaveableStateHolder()

    LaunchedEffect(team) {
        teamName = getTeamNameByNumber(team)
        teamAvatar = withContext(Dispatchers.IO) { getTeamAvatar(team) }
    }

    BackHandler(enabled = currentPage != "Auto") {
        scoutingViewModel.changeCurrentPage("Auto")
    }

    Scaffold(
        bottomBar = {
            MatchScoutingBottomBar(
                currentPage = currentPage,
                onPageSelected = { scoutingViewModel.changeCurrentPage(it) }
            )
        }
    ) { innerPadding ->
        tabStateHolder.SaveableStateProvider(currentPage) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MatchScoutingInfoBar(scoutingViewModel, currentPage, team, teamName, teamAvatar)
                when (currentPage) {
                    "Auto" -> ScoutAutoScreen(scoutingViewModel)
                    "Teleop" -> ScoutTeleopScreen(scoutingViewModel)
                    "Endgame" -> ScoutEndgameScreen(navController, scoutingViewModel)
                }
            }
        }
    }
}

@Composable
private fun MatchScoutingBottomBar(currentPage: String, onPageSelected: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 472.dp)
                .fillMaxWidth()
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(
                        radius = 8.dp,
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
                        spread = (-2).dp,
                        offset = DpOffset(x = 0.dp, y = 6.dp)
                    )
                )
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .height(64.dp)
                .padding(horizontal = 8.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            matchTabs.forEach { tab ->
                val selected = currentPage == tab.page
                val contentColor =
                    if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onPageSelected(tab.page) }
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .animateContentSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        // The label is only shown on the selected tab
                        contentDescription = if (selected) null else tab.page,
                        tint = contentColor
                    )
                    if (selected) {
                        Text(
                            text = tab.page,
                            color = contentColor,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1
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

    FlowRow(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = "Scouting $gameSection", style = MaterialTheme.typography.headlineLarge)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TagsAndWarnings.MatchNumberTag(matchNumber, "qm") //TODO: Make this adaptively change by match type
            TagsAndWarnings.RobotAssignmentTag(scoutingViewModel.deviceRobotAssignment)
        }
    }
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp).fillMaxWidth().height(32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(modifier = Modifier.size(32.dp)) {
            teamAvatar?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Team Avatar",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Text(team, style = MaterialTheme.typography.bodyLarge)
        VerticalDivider(color = MaterialTheme.colorScheme.outline)
        Text(
            teamName,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
private fun ScoutEndgameScreen(navController: NavController, scoutingViewModel: ScoutingViewModel) {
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
        UserInputs.TextButtonInput(
            onClick = {
                scoutingViewModel.saveMatchData()
                navController.popBackStack(AppRoutes.MatchScouting.SCOUT_MATCHES, inclusive = false)
            },
            text = "Submit Match Data",
            modifier = Modifier.padding(all = 32.dp)
        )
    }
}
