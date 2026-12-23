package com.frcteam1939.scouting2026.android.utils

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.frcteam1939.scouting2026.DataDependencyContainer.frcEvents
import com.frcteam1939.scouting2026.android.R
import com.frcteam1939.scouting2026.applicationContext
import java.io.File
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun loadTeamAvatarsByEvent(eventKey: String) {
    frcEvents.pullTeamAvatarsByEvent(eventKey).forEach {
        val team = it.first
        val avatarData = it.second
        val fileName = "frc${team}avatar"

        val file = File(applicationContext.filesDir, fileName)

        if (file.exists()) {
            println("icon for team $team already exists")
        } else {
            try {
                applicationContext.openFileOutput(fileName, Context.MODE_PRIVATE).use { outputStream ->
                    outputStream.write(avatarData)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}

fun getTeamAvatar(team: String): ImageBitmap {
    return try {
        val file = File(applicationContext.filesDir, "frc${team}avatar")

        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: BitmapFactory.decodeResource(applicationContext.resources, R.drawable.noicon)

        bitmap.asImageBitmap()
    } catch (e: IOException) {
        e.printStackTrace()
        BitmapFactory.decodeResource(applicationContext.resources, R.drawable.noicon).asImageBitmap()
    }
}

// Drawing screens need images quickly... so we cache them
private val avatarCache = ConcurrentHashMap<String, ImageBitmap>()

// Null until the logo has been read
@Composable
fun rememberTeamAvatar(team: String): ImageBitmap? {
    val avatar by produceState(avatarCache[team], team) {
        value = avatarCache[team] ?: withContext(Dispatchers.IO) {
            // The placeholder isn't kept
            getTeamAvatar(team).also { if (hasTeamAvatar(team)) avatarCache[team] = it }
        }
    }
    return avatar
}

private fun hasTeamAvatar(team: String): Boolean = File(applicationContext.filesDir, "frc${team}avatar").exists()
