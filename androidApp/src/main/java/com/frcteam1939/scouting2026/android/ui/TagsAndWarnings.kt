package com.frcteam1939.scouting2026.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.frcteam1939.scouting2026.feature.scouting.PitDataStatus

@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color,
    contentColor: Color,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(contentPadding),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}

object TagsAndWarnings {
    @Composable
    fun RobotAssignmentTag(
        deviceRobotAssignment: String?
    ) {
        var robotAssignmentPillColor = MaterialTheme.colorScheme.surfaceVariant
        var robotAssignmentPillContentColor = MaterialTheme.colorScheme.outline
        when (deviceRobotAssignment?.dropLast(2)) {
            "Red" -> {
                robotAssignmentPillColor = MaterialTheme.scoutColors.allianceRed
                robotAssignmentPillContentColor = MaterialTheme.scoutColors.onAllianceRed
            }
            "Blue" -> {
                robotAssignmentPillColor = MaterialTheme.scoutColors.allianceBlue
                robotAssignmentPillContentColor = MaterialTheme.scoutColors.onAllianceBlue
            }
        }

        Tag(
            text = deviceRobotAssignment ?: "Unassigned",
            color = robotAssignmentPillColor,
            contentColor = robotAssignmentPillContentColor
        )
    }

    @Composable
    fun MatchNumberTag(
        matchNumber: String,
        matchType: String
    ) {
        val matchTypeText = when (matchType) {
            "f" -> "Finals"
            "sf" -> "Semifinals"
            "qf" -> "Quarterfinals"
            "qm" -> "Quals"
            else -> "Match"
        }

        Tag(
            text = "$matchTypeText $matchNumber",
            color = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    @Composable
    fun PitStatusTag(status: PitDataStatus) {
        val (text, color, contentColor) = when (status) {
            PitDataStatus.NOT_STARTED -> Triple(
                "Not started",
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant
            )
            PitDataStatus.INCOMPLETE -> Triple(
                "Incomplete",
                MaterialTheme.scoutColors.warningContainer,
                MaterialTheme.scoutColors.onWarningContainer
            )
            PitDataStatus.COMPLETE -> Triple(
                "Complete",
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Tag(
            text = text,
            shape = MaterialTheme.shapes.small,
            color = color,
            contentColor = contentColor,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
        )
    }

    // A warning that opens the page where it can be fixed
    @Composable
    fun WarningCard(title: String, text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.scoutColors.warningContainer,
            contentColor = MaterialTheme.scoutColors.onWarningContainer
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.WarningAmber, contentDescription = null)
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelLarge)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }

    @Composable
    fun WarningBox(warningText: String) {
        Box(
            modifier = Modifier
                .padding(all = 16.dp)
                .background(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium
                )
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "warning icon",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(all = 16.dp)
                )
                Text(
                    text = warningText,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(end = 16.dp).padding(vertical = 16.dp)
                )
            }
        }
    }
}
