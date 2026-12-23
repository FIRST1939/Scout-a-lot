package com.frcteam1939.scouting2026.feature.scouting

import com.frcteam1939.scouting2026.core.network.dto.TBAMatch

data class MatchTeam(val number: String, val name: String)

// The time is in seconds since 1970 or null
data class UpcomingMatch(val number: Int, val team: String?, val time: Long?)

data class MatchProgress(val scouted: Int, val total: Int, val next: UpcomingMatch?)

/**
 * This is info for the scouting status card on Scout Matches screen
 * Match scouting progress and last scouted match + 1 (next match)
 * Returns null if there are no quals matches
 */
fun getQualsProgress(
    matches: List<TBAMatch>,
    scoutedNumbers: Set<Int>,
    deviceRobotAssignment: String
): MatchProgress? {
    val quals = matches.filter { it.compLevel == "qm" }.sortedBy { it.matchNumber }
    if (quals.isEmpty()) return null
    val scouted = quals.filter { it.matchNumber in scoutedNumbers }
    // Matches that were skipped earlier have already been played ): can't rewind time
    val next = quals.firstOrNull { it.matchNumber > (scouted.lastOrNull()?.matchNumber ?: 0) }
    return MatchProgress(
        scouted = scouted.size,
        total = quals.size,
        next = next?.let {
            UpcomingMatch(
                number = it.matchNumber,
                team = findAssignedTeam(quals, it.matchNumber, false, deviceRobotAssignment),
                time = it.time.toLong().takeIf { time -> time > 0 }
            )
        }
    )
}

/**
 * Finds the team number this device scouts in a match, or null if the match or the assignment doesn't exist
 * Assignments look like "Red 1" honestly I wish I had designed a better ID system
 */
fun findAssignedTeam(
    matches: List<TBAMatch>,
    matchNumber: Int?,
    playoffsActive: Boolean,
    deviceRobotAssignment: String
): String? {
    val match = matches.find {
        (it.compLevel != "qm") == playoffsActive && it.matchNumber == matchNumber
    } ?: return null
    val alliance = when (deviceRobotAssignment.dropLast(2)) {
        "Red" -> match.alliances.red
        "Blue" -> match.alliances.blue
        else -> return null
    }
    val robotNumber = deviceRobotAssignment.takeLast(1).toIntOrNull() ?: return null
    return alliance.teamKeys.getOrNull(robotNumber - 1)?.removePrefix("frc")
}
