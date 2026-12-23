package com.frcteam1939.scouting2026.feature.scouting

// TODO: decouple this status indicator from the permanent form, make dynamic

enum class PitDataStatus { NOT_STARTED, INCOMPLETE, COMPLETE }

data class PitTeam(val number: String, val name: String, val status: PitDataStatus)

// Scouter names, pickup locations, fuel capacity, travel and drivetrain
// The other fields can be blank
private val REQUIRED_PIT_FIELDS = setOf(0, 1, 2, 3, 4)

private val UNCHECKED_OPTIONS = Regex("""\[(false(, ?)?)*]""")

// Unchecking every option leaves "[false, false]", which is the same as never answering
private fun Field.isAnswered(): Boolean =
    fieldContent.isNotBlank() && fieldContent != "null" && !UNCHECKED_OPTIONS.matches(fieldContent)

fun getPitDataStatus(pitData: List<Field>, hasPhotos: Boolean): PitDataStatus {
    val (required, optional) = pitData.partition { it.id in REQUIRED_PIT_FIELDS }
    return when {
        required.all { it.isAnswered() } -> PitDataStatus.COMPLETE
        hasPhotos || (required + optional).any { it.isAnswered() } -> PitDataStatus.INCOMPLETE
        else -> PitDataStatus.NOT_STARTED
    }
}
