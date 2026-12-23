package com.frcteam1939.scouting2026.android.ui.screens

import android.graphics.drawable.Drawable
import android.text.format.DateFormat
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.R
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.TeamIdentity
import com.frcteam1939.scouting2026.android.ui.UserInputs
import com.frcteam1939.scouting2026.android.ui.isCompactWidth
import com.frcteam1939.scouting2026.android.ui.navigation.AppRoutes
import com.frcteam1939.scouting2026.android.ui.navigation.navigateToTopLevel
import com.frcteam1939.scouting2026.android.ui.scoutColors
import com.frcteam1939.scouting2026.android.utils.getTeamAvatar
import com.frcteam1939.scouting2026.android.utils.getTeamImage
import com.frcteam1939.scouting2026.feature.events.getTeamNameByNumber
import com.frcteam1939.scouting2026.feature.scouting.MatchProgress
import com.frcteam1939.scouting2026.feature.scouting.ScoutingViewModel
import com.frcteam1939.scouting2026.feature.scouting.UpcomingMatch
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalLayoutApi::class)
// This is the first scouting screen
fun ScoutMatchesScreen(
    navController: NavController,
    scoutingViewModel: ScoutingViewModel,
    onOpenSettings: () -> Unit
) {
    val settings = scoutingViewModel.settings.collectAsState().value ?: return
    val matchNumber by scoutingViewModel.matchNumber.collectAsState()
    val matchTeam by scoutingViewModel.matchTeam.collectAsState()
    val matchForm by scoutingViewModel.matchForm.collectAsState()
    val matchProgress by scoutingViewModel.matchProgress.collectAsState()
    val context = LocalContext.current

    val keyboardOpen = WindowInsets.isImeVisible

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // This page doesn't scroll so everything gets smaller when there is little room
        BoxWithConstraints(Modifier.weight(1f)) {
            val compact = maxHeight < scaledWithText(500.dp)
            val avatarSize = if (compact) 44.dp else if (isCompactWidth()) 52.dp else 64.dp

            Column(
                modifier = Modifier.padding(vertical = if (compact) 4.dp else 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
            ) {
                if (settings.currentEvent.isEmpty()) {
                    TagsAndWarnings.WarningCard(
                        title = "No event selected",
                        text = "Choose one in Settings",
                        onClick = onOpenSettings
                    )
                } else {
                    // Gets the leftover space on the screen
                    CurrentEventHero(
                        event = settings.currentEvent,
                        playoffsActive = settings.playoffsActive,
                        progress = matchProgress,
                        selectedMatch = matchNumber.toIntOrNull(),
                        onSelectMatch = { scoutingViewModel.changeMatchNumber("$it") },
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                HomeCard("Match Number", compact) {
                    MatchNumberStepper(
                        matchNumber = matchNumber,
                        compact = compact,
                        onMatchNumberChange = { scoutingViewModel.changeMatchNumber(it) }
                    )
                }
                HomeCard("You are scouting", compact) {
                    matchTeam?.let { TeamIdentity(it.number, it.name, avatarSize = avatarSize) } ?: Box(
                        // Keeps the card the same height
                        modifier = Modifier.heightIn(min = avatarSize),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = if (matchNumber.isEmpty()) "Enter a match number to see your team"
                            else "No team found for this match",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // The keyboard leaves no room for warnings on small phones
                if (compact && keyboardOpen) return@Column
                if (settings.currentEvent.isNotEmpty() && matchForm?.isEmpty() == true) {
                    TagsAndWarnings.WarningCard(
                        title = "No match form selected",
                        text = "Choose one in Edit Forms",
                        onClick = dropUnlessResumed { navController.navigateToTopLevel(AppRoutes.EditForms.EDIT_FORMS) }
                    )
                }
            }
        }

        Button(
            onClick = dropUnlessResumed {
                // Check if scouting is allowed to happen
                val problem = when {
                    settings.currentEvent.isEmpty() -> "Please select an event to start scouting!"
                    matchNumber.isEmpty() -> "Please enter a valid match number!"
                    matchTeam == null -> "Could not find your team for this match!"
                    else -> null
                }
                if (problem != null) {
                    makeText(context, problem, Toast.LENGTH_SHORT).show()
                } else {
                    scoutingViewModel.resetFormJsons()
                    navController.navigate(AppRoutes.MatchScouting.TEAM_CONFIRMATION)
                }
            },
            modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text("Scout Match", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// Text can be enlarged in the Android settings, which takes up more height
@Composable
private fun scaledWithText(height: Dp): Dp = height * LocalDensity.current.fontScale.coerceAtLeast(1f)

@Composable
private fun HomeCard(label: String, compact: Boolean, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

// Shows how far along this device is, which match to scout next, among other helpful info
@Composable
private fun CurrentEventHero(
    event: String,
    playoffsActive: Boolean,
    progress: MatchProgress?,
    selectedMatch: Int?,
    onSelectMatch: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // for silly bunny
    val flipCount = remember { mutableIntStateOf(0) }

    BoxWithConstraints(modifier) {
        // Whatever fits on screen
        val twoLines = maxHeight >= scaledWithText(64.dp)
        val nextMatchRow = maxHeight >= scaledWithText(136.dp)
        val progressBar = maxHeight >= scaledWithText(176.dp)
        if (maxHeight < scaledWithText(48.dp)) return@BoxWithConstraints

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = if (nextMatchRow) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.large,
            color = MaterialTheme.scoutColors.hero,
            contentColor = MaterialTheme.scoutColors.onHero
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = if (nextMatchRow) 20.dp else 16.dp,
                    vertical = if (progressBar) 16.dp else if (nextMatchRow) 12.dp else 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (progressBar) 12.dp else 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = event,
                            style = if (nextMatchRow) MaterialTheme.typography.headlineMedium
                            else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (twoLines) {
                            Text(
                                text = when {
                                    flipCount.intValue >= 4 -> "👿 Don't play with me. 👿"
                                    playoffsActive -> "Playoffs"
                                    progress == null -> "Quals · No match schedule"
                                    else -> "Quals · ${progress.scouted} of ${progress.total} scouted"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Bunny(flipCount, if (nextMatchRow) 56.dp else 36.dp)
                }
                if (progress != null) {
                    if (progressBar) MatchProgressBar(progress)
                    if (nextMatchRow) NextMatchRow(progress.next, selectedMatch, onSelectMatch)
                }
            }
        }
    }
}

// Y'know this is just kinda me having fun at this point this isn't even helpful
@Composable
private fun MatchProgressBar(progress: MatchProgress) {
    val fraction by animateFloatAsState(progress.scouted.toFloat() / progress.total, label = "match progress")
    val color = MaterialTheme.scoutColors.onHero

    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .drawBehind {
                drawRect(color.copy(alpha = 0.25f))
                drawRoundRect(
                    color = color,
                    size = size.copy(width = size.width * fraction),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            }
    )
}

@Composable
private fun NextMatchRow(next: UpcomingMatch?, selectedMatch: Int?, onSelectMatch: (Int) -> Unit) {
    Row(
        modifier = Modifier.heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (next == null) {
            Text("No more matches to scout", style = MaterialTheme.typography.titleLarge)
            return@Row
        }
        Column(Modifier.weight(1f)) {
            // Long numbers don't fit next to the button on phones otherwise
            val team = next.team?.let { if (isCompactWidth()) " · $it" else " · Team $it" } ?: ""
            val time = next.time?.let { rememberMatchTime(it) }
            Text(
                text = if (time == null) "Up next" else "Up next · $time",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Match ${next.number}$team",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selectedMatch == next.number) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Selected")
        } else {
            Button(
                onClick = { onSelectMatch(next.number) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.scoutColors.onHero,
                    contentColor = MaterialTheme.scoutColors.hero
                ),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text("Select", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

// Like "Fri 2:45 PM", or "Fri 14:45" on devices that use 24-hour time
@Composable
private fun rememberMatchTime(seconds: Long): String {
    val context = LocalContext.current
    return remember(seconds) {
        val date = Date(seconds * 1000)
        val day = SimpleDateFormat("EEE", Locale.getDefault()).format(date)
        "$day ${DateFormat.getTimeFormat(context).format(date)}"
    }
}

// this is my favorite part :3
// I made this when procrastinating writing other more important features
@Composable
private fun Bunny(flipCount: MutableIntState, size: Dp) {
    val context = LocalContext.current

    // for silly bunny spin
    val mutableInteractionSource = remember { MutableInteractionSource() }
    val isPressed by mutableInteractionSource.collectIsPressedAsState()
    val isBunnyAngry = flipCount.intValue >= 4

    LaunchedEffect(isPressed) {
        if (isPressed && !isBunnyAngry && (1..20).random() == 1) {
            flipCount.intValue++
            when (flipCount.intValue) {
                1 -> makeText(context, "🐰Hey!", Toast.LENGTH_SHORT).show()
                2 -> makeText(context, "🐰Don't do that!", Toast.LENGTH_SHORT).show()
                3 -> makeText(context, "🐰I'm warning you...", Toast.LENGTH_SHORT).show()
                4 -> makeText(context, "👿BARK! BINT! EVIL EVIL BINT!👿", Toast.LENGTH_SHORT).show()
            }
        }
        if (isPressed && (flipCount.intValue >= 4)) {
            val intimidatingMessage = (1..20).random()
            when (intimidatingMessage) {
                1 -> makeText(context, "👿NO MORE!👿", Toast.LENGTH_SHORT).show()
                2 -> makeText(context, "👿IT'S OVER!👿", Toast.LENGTH_SHORT).show()
                3 -> makeText(context, "👿YOU WENT TOO FAR!👿", Toast.LENGTH_SHORT).show()
                4 -> makeText(context, "👿JUST GET BACK TO SCOUTING!👿", Toast.LENGTH_SHORT).show()
                5 -> makeText(context, "👿DON'T YOU HAVE SCOUTING TO DO???👿", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // logic for silly bunny movement
    val targetOffsetY = if (isPressed && !isBunnyAngry) (-24).dp else 0.dp
    val bunnyOffsetY by animateDpAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "bunny hop"
    )

    val rotation by animateFloatAsState(
        targetValue = flipCount.intValue * 360f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "backflip"
    )

    Image(
        painter = painterResource(id = R.drawable.bunny),
        contentDescription = "bunny",
        colorFilter = if (isBunnyAngry) ColorFilter.tint(Color.Red, BlendMode.SrcIn) else null,
        modifier = Modifier
            .size(size)
            .offset(y = bunnyOffsetY)
            .graphicsLayer(rotationZ = rotation)
            .clickable(
                interactionSource = mutableInteractionSource,
                indication = null
            ) { }
    )
}

@Composable
private fun MatchNumberStepper(matchNumber: String, compact: Boolean, onMatchNumberChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val number = matchNumber.toIntOrNull() ?: 0
    val buttonSize = if (compact) 52.dp else 64.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperButton(
            icon = Icons.Default.Remove,
            description = "Previous match",
            size = buttonSize,
            enabled = number > 1,
            onClick = { onMatchNumberChange("${number - 1}") }
        )
        BasicTextField(
            value = matchNumber,
            onValueChange = { onMatchNumberChange(it.filter(Char::isDigit).take(3)) },
            modifier = Modifier.weight(1f).semantics { contentDescription = "Match Number" },
            textStyle = MaterialTheme.typography.displaySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            ),
            singleLine = true,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            decorationBox = { textField ->
                Box(
                    modifier = Modifier
                        .height(if (compact) 56.dp else 72.dp)
                        .border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    textField()
                }
            }
        )
        StepperButton(
            icon = Icons.Default.Add,
            description = "Next match",
            size = buttonSize,
            enabled = number < 999,
            onClick = { onMatchNumberChange("${number + 1}") }
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    description: String,
    size: Dp,
    enabled: Boolean,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(size),
        enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Icon(imageVector = icon, contentDescription = description, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun TeamConfirmationScreen(navController: NavController, scoutingViewModel: ScoutingViewModel) {
    val matchNumber by scoutingViewModel.matchNumber.collectAsState()
    var team by remember { mutableStateOf("") }
    var teamName by remember { mutableStateOf("") }

    var teamImage by remember { mutableStateOf<Drawable?>(null) }

    LaunchedEffect(matchNumber) {
        team = scoutingViewModel.getCurrentTeam()
        teamName = getTeamNameByNumber(team)
        teamImage = withContext(Dispatchers.IO) { getTeamImage(team, scoutingViewModel.currentEvent) }
    }

    var noShowPopup by remember { mutableStateOf(false) }

    if (noShowPopup) {
        AlertDialog(
            onDismissRequest = { noShowPopup = false },
            title = {
                Text(
                    "Why did the robot not show up?",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,

            // Robot no-showed
            confirmButton = {
                UserInputs.TextButtonInput(
                    onClick = {
                        noShowPopup = false
                        navController.popBackStack(AppRoutes.ScoutingTabs.TABS, inclusive = false)
                    },
                    text = "Robot no-show",
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            },

            // Robot not part of this match
            dismissButton = {
                UserInputs.TextButtonInput(
                    onClick = {
                        noShowPopup = false
                        navController.popBackStack(AppRoutes.ScoutingTabs.TABS, inclusive = false)
                    },
                    text = "Team not in match",
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            },
        )
    }

    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.background).fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = rememberDrawablePainter(teamImage),
            contentDescription = "robot image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .padding(start = 50.dp, end = 50.dp, bottom = 25.dp, top = 50.dp)
                .weight(1f, fill = false)
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.large)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                bitmap = getTeamAvatar(team),
                contentDescription = "Team Avatar",
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "$team - $teamName",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(all = 16.dp),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(text = "Can you locate this robot on the field?")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            // Yes button
            UserInputs.TextButtonInput(
                onClick = dropUnlessResumed {
                    scoutingViewModel.changeSelectedTeam(team)
                    scoutingViewModel.changeCurrentPage(newCurrentPage = "Auto")
                    navController.navigate(AppRoutes.MatchScouting.SCOUT_MATCH_FORM)
                },
                text = "Yes",
                modifier = Modifier.padding(all = 25.dp),
                containerColor = MaterialTheme.colorScheme.primary
            )

            // No button
            UserInputs.TextButtonInput(
                onClick = { noShowPopup = true },
                text = "No",
                modifier = Modifier.padding(all = 25.dp),
            )
        }
    }
}
