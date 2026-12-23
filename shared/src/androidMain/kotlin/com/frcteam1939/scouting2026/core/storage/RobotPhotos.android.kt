package com.frcteam1939.scouting2026.core.storage

import com.frcteam1939.scouting2026.applicationContext
import java.io.File
import java.util.UUID

// Photos taken on a pit form that hasn't been submitted yet
val pendingRobotPhotoDir: File
    get() = File(applicationContext.filesDir, "robot_photos_pending").apply { mkdirs() }

// Fix event names for folder names (folder is named after a hash)
private fun eventPhotoDir(eventName: String): File {
    val folderName = UUID.nameUUIDFromBytes(eventName.toByteArray()).toString()
    return File(applicationContext.filesDir, "robot_photos/$folderName")
}

actual fun getRobotPhotos(eventName: String, team: String): List<String> {
    // Files are named "position_timeTaken.jpg"
    return File(eventPhotoDir(eventName), team).listFiles().orEmpty()
        .sortedBy { it.name.substringBefore('_').toIntOrNull() ?: Int.MAX_VALUE }
        .map { it.path }
}

actual fun saveRobotPhotos(eventName: String, team: String, photos: List<String>) {
    val teamDir = File(eventPhotoDir(eventName), team).apply { mkdirs() }
    (getRobotPhotos(eventName, team) - photos.toSet()).forEach { File(it).delete() }
    photos.map(::File).forEachIndexed { index, photo ->
        photo.renameTo(File(teamDir, "${index}_${photo.name.substringAfter('_')}"))
    }
    clearPendingRobotPhotos()
}

actual fun deleteEventRobotPhotos(eventName: String) {
    eventPhotoDir(eventName).deleteRecursively()
}

actual fun clearPendingRobotPhotos() {
    pendingRobotPhotoDir.deleteRecursively()
}
