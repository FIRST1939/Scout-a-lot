package com.frcteam1939.scouting2026.android.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.ui.CompactTypography
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.isCompactWidth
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
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class MatchTab(val page: String, val icon: ImageVector)
private val matchTabs = listOf(
    MatchTab("Auto", Icons.Default.FlashOn),
    MatchTab("Teleop", Icons.Default.VideogameAsset),
    MatchTab("Endgame", Icons.Default.EmojiEvents),
)

private const val TAB_ANIMATION_MILLIS = 220

@Composable
fun MatchScoutingScreen(navController: NavController, scoutingViewModel: ScoutingViewModel) {
    val currentPage by scoutingViewModel.currentPage.collectAsState()
    val team by scoutingViewModel.selectedTeam.collectAsState()
    var teamName by remember { mutableStateOf("") }
    var teamAvatar by remember { mutableStateOf<ImageBitmap?>(null) }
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

    BackHandler(enabled = selectedPage != "Auto") {
        selectedPage = "Auto"
    }

    MaterialTheme(
        typography = if (isCompactWidth()) CompactTypography else MaterialTheme.typography
    ) {
        Scaffold(
            bottomBar = {
                MatchScoutingBottomBar(
                    selectedPage = selectedPage,
                    onPageSelected = { selectedPage = it }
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
                        "Endgame" -> ScoutEndgameScreen(navController, scoutingViewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchScoutingBottomBar(selectedPage: String, onPageSelected: (String) -> Unit) {
    // How selected each tab is, from 0 to 1. Only read during layout and drawing to stay smooth.
    val selection = matchTabs.map { tab ->
        animateFloatAsState(
            targetValue = if (tab.page == selectedPage) 1f else 0f,
            animationSpec = tween(TAB_ANIMATION_MILLIS, easing = FastOutSlowInEasing),
            label = tab.page
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Layout(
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
            content = {
                Box(Modifier.background(MaterialTheme.colorScheme.primary, CircleShape))
                matchTabs.forEachIndexed { index, tab ->
                    MatchScoutingTab(
                        tab = tab,
                        selected = tab.page == selectedPage,
                        selection = { selection[index].value },
                        onClick = { onPageSelected(tab.page) }
                    )
                }
            }
        ) { measurables, constraints ->
            val tabs = measurables.drop(1).map { it.measure(Constraints(maxHeight = constraints.maxHeight)) }
            val gap = (constraints.maxWidth - tabs.sumOf { it.width }) / (tabs.size + 1f)
            val tabStarts = tabs.indices.map { index ->
                gap * (index + 1) + tabs.take(index).sumOf { it.width }
            }

            // The pill sits between the tabs, weighted by how selected each one is
            val weights = selection.map { it.value }
            val totalWeight = weights.sum().coerceAtLeast(0.01f)
            val pillStart = weights.indices.sumOf { (weights[it] * tabStarts[it]).toDouble() } / totalWeight
            val pillWidth = weights.indices.sumOf { (weights[it] * tabs[it].width).toDouble() } / totalWeight
            val pill = measurables.first().measure(
                Constraints.fixed(pillWidth.roundToInt(), tabs.maxOf { it.height })
            )

            layout(constraints.maxWidth, constraints.maxHeight) {
                pill.place(pillStart.roundToInt(), (constraints.maxHeight - pill.height) / 2)
                tabs.forEachIndexed { index, tab ->
                    tab.place(tabStarts[index].roundToInt(), (constraints.maxHeight - tab.height) / 2)
                }
            }
        }
    }
}

@Composable
private fun MatchScoutingTab(
    tab: MatchTab,
    selected: Boolean,
    selection: () -> Float,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(TAB_ANIMATION_MILLIS),
        label = "tab color"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = tab.page }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = tab.icon, contentDescription = null, tint = contentColor)
        Text(
            text = tab.page,
            color = contentColor,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .clearAndSetSemantics { }
                .graphicsLayer { alpha = selection() }
                // The label takes up more room as its tab gets selected
                .layout { measurable, constraints ->
                    val label = measurable.measure(constraints.copy(minWidth = 0))
                    val spacing = 8.dp.roundToPx()
                    val width = ((label.width + spacing) * selection()).roundToInt()
                    layout(width, label.height) { label.place(spacing, 0) }
                }
        )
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            // The short title leaves room for the tags on phones
            text = if (isCompactWidth()) gameSection else "Scouting $gameSection",
            style = MaterialTheme.typography.headlineLarge
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TagsAndWarnings.MatchNumberTag(matchNumber, "qm") //TODO: Make this adaptively change by match type
            TagsAndWarnings.RobotAssignmentTag(scoutingViewModel.deviceRobotAssignment)
        }
    }
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp).fillMaxWidth().height(32.dp),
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
    val team by scoutingViewModel.selectedTeam.collectAsState()
    val matchNumber by scoutingViewModel.matchNumber.collectAsState()
    var confirmSubmit by rememberSaveable { mutableStateOf(false) }

    if (confirmSubmit) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Submit match data?") },
            text = { Text("This saves your answers for team $team in match $matchNumber.") },
            confirmButton = {
                Button(
                    onClick = dropUnlessResumed {
                        confirmSubmit = false
                        scoutingViewModel.saveMatchData()
                        navController.popBackStack(AppRoutes.MatchScouting.SCOUT_MATCHES, inclusive = false)
                    }
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSubmit = false }) {
                    Text("Keep editing")
                }
            }
        )
    }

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
        Button(
            onClick = { confirmSubmit = true },
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Text(text = "Submit Match Data", style = MaterialTheme.typography.labelLarge)
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
