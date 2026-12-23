package com.frcteam1939.scouting2026.android.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.ui.CompactTypography
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.WarningBox
import com.frcteam1939.scouting2026.android.ui.isCompactWidth
import com.frcteam1939.scouting2026.android.ui.navigation.AppRoutes
import com.frcteam1939.scouting2026.android.ui.templates.CheckboxFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.DiscardAnswersDialog
import com.frcteam1939.scouting2026.android.ui.templates.FormPageHeader
import com.frcteam1939.scouting2026.android.ui.templates.RobotPhotoFieldTemplate
import com.frcteam1939.scouting2026.android.ui.templates.SubmitFormButton
import com.frcteam1939.scouting2026.android.ui.templates.TextboxFieldTemplate
import com.frcteam1939.scouting2026.android.utils.getTeamAvatar
import com.frcteam1939.scouting2026.feature.events.getTeamNameByNumber
import com.frcteam1939.scouting2026.feature.forms.model.Checkbox
import com.frcteam1939.scouting2026.feature.forms.model.RobotPhoto
import com.frcteam1939.scouting2026.feature.forms.model.Textbox
import com.frcteam1939.scouting2026.feature.scouting.ScoutingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun ScoutPitScreen(scoutingViewModel: ScoutingViewModel, navController: NavController) {
    var teamList by remember { mutableStateOf<List<String>>(emptyList()) }
    val deviceRobotAssignment = scoutingViewModel.settings.collectAsState().value?.deviceRobotAssignment
    val robotAssignmentColor = when (deviceRobotAssignment?.take(3)) {
        "Red" -> Color.Red
        "Blu" -> Color.Blue
        else -> MaterialTheme.colorScheme.error
    }

    LaunchedEffect(true) {
        teamList = scoutingViewModel.getPitTeamList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val coroutineScope = rememberCoroutineScope()
        Row(
            modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pit scouting assignments for ",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = deviceRobotAssignment ?: "Error",
                style = MaterialTheme.typography.headlineMedium,
                color = robotAssignmentColor
            )
        }
        Divider(thickness = 1.dp)
        if (teamList.isEmpty()) {
            WarningBox("Could not generate pit scouting assignments. Have you created and selected an event?")
        }
        teamList.forEach { team ->
            var pitDataStatus by remember { mutableStateOf("Fetching...") }
            coroutineScope.launch { pitDataStatus = scoutingViewModel.getPitDataStatus(team) }

            var teamName by remember { mutableStateOf("") }
            coroutineScope.launch { teamName = getTeamNameByNumber(team) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = getTeamAvatar(team),
                        contentDescription = "Team Avatar",
                        modifier = Modifier.size(48.dp).padding(end = 8.dp)
                    )
                    Text(
                        text = "$team - $teamName",
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // pit form status indicator
                    val pitDataStatusColor = when (pitDataStatus) {
                        "Fetching..." -> Color(0xFFFFC107)
                        "Not Started" -> Color(0xFFD50000)
                        "Incomplete" -> Color(0xFFFFC107)
                        "Complete" -> Color(0xFF078502)
                        else -> Color(0xFFD50000)
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = pitDataStatusColor,
                                shape = MaterialTheme.shapes.extraLarge
                            )
                            .padding(ButtonDefaults.ContentPadding)
                    ) {
                        Text(
                            text = pitDataStatus,
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = dropUnlessResumed {
                            scoutingViewModel.resetFormJsons()
                            scoutingViewModel.changeSelectedTeam(team)
                            scoutingViewModel.changeCurrentPage(newCurrentPage = "Pit")
                            coroutineScope.launch {
                                scoutingViewModel.loadPreviousPitData()
                            }
                            scoutingViewModel.loadRobotPhotos()
                            navController.navigate(AppRoutes.PitScouting.SCOUT_PITS_FORM)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = ""
                        )
                    }
                }
            }
            Divider(thickness = 1.dp)
        }
    }
}

@Composable
fun ScoutPitForm(scoutingViewModel: ScoutingViewModel, navController: NavController) {
    val team by scoutingViewModel.selectedTeam.collectAsState()
    var teamName by remember { mutableStateOf("") }
    var teamAvatar by remember { mutableStateOf<ImageBitmap?>(null) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var cameraOpen by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    fun leaveForm() {
        navController.popBackStack(AppRoutes.PitScouting.SCOUT_PITS, inclusive = false)
    }

    fun cancelForm() {
        coroutineScope.launch {
            if (scoutingViewModel.hasUnsavedPitData()) confirmDiscard = true else leaveForm()
        }
    }

    // Fix the scroll position when a photo is added (move to bottom)
    fun addPhoto(photo: String) {
        scoutingViewModel.addRobotPhoto(photo)
        coroutineScope.launch {
            val newBottom = withTimeoutOrNull(1000) {
                snapshotFlow { scrollState.maxValue }.drop(1).first()
            }
            if (newBottom != null) scrollState.scrollTo(newBottom)
        }
    }

    BackHandler { cancelForm() }

    LaunchedEffect(team) {
        teamName = getTeamNameByNumber(team)
        teamAvatar = withContext(Dispatchers.IO) { getTeamAvatar(team) }
    }

    MaterialTheme(
        typography = if (isCompactWidth()) CompactTypography else MaterialTheme.typography
    ) {
        if (confirmDiscard) {
            DiscardAnswersDialog(
                title = "Discard your answers?",
                text = "Your changes for team $team haven't been submitted.",
                onDismiss = { confirmDiscard = false },
                onDiscard = { leaveForm() }
            )
        }

        Scaffold { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FormPageHeader(
                    title = "Pit Scouting",
                    team = team,
                    teamName = teamName,
                    teamAvatar = teamAvatar
                ) {
                    TagsAndWarnings.RobotAssignmentTag(scoutingViewModel.deviceRobotAssignment)
                    OutlinedButton(
                        onClick = dropUnlessResumed { cancelForm() },
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Text("Cancel", style = MaterialTheme.typography.labelMedium)
                    }
                }
                PitFormFields(scoutingViewModel, team, navController, onTakePhoto = { cameraOpen = true })
            }
        }

        // Drawn over the form so that the form keeps its place
        if (cameraOpen) {
            RobotCameraScreen(
                team = team,
                onPhotoSaved = { addPhoto(it) },
                onClose = { cameraOpen = false }
            )
        }
    }
}

@Composable
private fun PitFormFields(
    scoutingViewModel: ScoutingViewModel,
    team: String,
    navController: NavController,
    onTakePhoto: () -> Unit
) {
    val robotPhotos by scoutingViewModel.robotPhotos.collectAsState()

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 0,
                label = "Scouter name(s)",
                singleLine = true
            )
        )
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 1,
                label = "Robot picks up from...",
                options = listOf("Depot", "Outpost", "Ground")
            )
        )
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 2,
                label = "Approximate fuel capacity (be realistic)",
                singleLine = true,
                forceNumberInput = true,
                characterLimit = 3
            )
        )
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 3,
                label = "Where can the robot travel?",
                options = listOf("Under trench", "Over bump")
            )
        )
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 4,
                label = "Drivetrain",
                singleLine = true
            )
        )
        CheckboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Checkbox(
                id = 5,
                label = "What tower levels can it climb?",
                options = listOf("1", "2", "3")
            )
        )
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 6,
                label = "Auto capabilities",
                singleLine = false
            )
        )
        TextboxFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = Textbox(
                id = 7,
                label = "Any other notes",
                singleLine = false
            )
        )
        RobotPhotoFieldTemplate(
            scoutingViewModel = scoutingViewModel,
            fieldContent = RobotPhoto(id = 8, label = "Robot photos"),
            onTakePhoto = onTakePhoto
        )
        SubmitFormButton(
            text = "Submit Pit Data",
            confirmTitle = "Submit pit data?",
            confirmText = if (robotPhotos.isEmpty()) {
                "This saves your answers for team $team without a robot photo."
            } else {
                "This saves your answers and robot photos for team $team."
            },
            onSubmit = {
                scoutingViewModel.savePitData(team)
                navController.popBackStack(AppRoutes.PitScouting.SCOUT_PITS, inclusive = false)
            }
        )
    }
}
