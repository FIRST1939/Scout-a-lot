package com.frcteam1939.scouting2026.core.storage

// Photo file paths for one team at one event, primary photo first
expect fun getRobotPhotos(eventName: String, team: String): List<String>

// Makes the saved photos match the given list (saved ones that aren't listed are deleted)
expect fun saveRobotPhotos(eventName: String, team: String, photos: List<String>)

expect fun deleteEventRobotPhotos(eventName: String)

expect fun clearPendingRobotPhotos()
