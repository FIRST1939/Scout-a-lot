package com.frcteam1939.scouting2026.android.ui.templates

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed

// Parts shared by the match and pit scouting pages

@Composable
fun FormPageHeader(
    title: String,
    team: String,
    teamName: String,
    teamAvatar: ImageBitmap?,
    tags: @Composable RowScope.() -> Unit
) {
    FlowRow(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineLarge)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = tags
        )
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

// Discard sits on the left, away from where Submit is in the submit popup
@Composable
fun DiscardAnswersDialog(
    title: String,
    text: String,
    onDismiss: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = { Icon(imageVector = Icons.Default.Warning, contentDescription = null) },
        iconContentColor = MaterialTheme.colorScheme.error,
        titleContentColor = MaterialTheme.colorScheme.error,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Keep editing")
            }
        },
        dismissButton = {
            Button(
                onClick = dropUnlessResumed {
                    onDismiss()
                    onDiscard()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Discard")
            }
        }
    )
}

@Composable
fun SubmitFormButton(
    text: String,
    confirmTitle: String,
    confirmText: String,
    onSubmit: () -> Unit
) {
    var confirmSubmit by rememberSaveable { mutableStateOf(false) }

    if (confirmSubmit) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(confirmTitle) },
            text = { Text(confirmText) },
            confirmButton = {
                Button(
                    onClick = dropUnlessResumed {
                        confirmSubmit = false
                        onSubmit()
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

    Button(
        onClick = { confirmSubmit = true },
        modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
