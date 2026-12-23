package com.frcteam1939.scouting2026.feature.scouting

// android ViewModel import can be replaced with a general ViewModel class later, im too lazy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.frcteam1939.scouting2026.feature.settings.model.AppSettings
import com.frcteam1939.scouting2026.core.database.entity.Event
import com.frcteam1939.scouting2026.core.database.entity.ScoutedData
import com.frcteam1939.scouting2026.core.storage.clearPendingRobotPhotos
import com.frcteam1939.scouting2026.core.storage.getRobotPhotos
import com.frcteam1939.scouting2026.core.storage.saveRobotPhotos
import com.frcteam1939.scouting2026.feature.events.EventsRepository
import com.frcteam1939.scouting2026.feature.scouting.ScoutedDataRepository
import com.frcteam1939.scouting2026.feature.settings.SettingsRepository
import com.frcteam1939.scouting2026.core.network.dto.TBAMatch
import com.frcteam1939.scouting2026.showAlert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Field(
    val id: Int,
    val fieldName: String,
    val fieldType: String,
    val fieldContent: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class ScoutingViewModel(
    private val settingsRepository: SettingsRepository,
    private val eventsRepository: EventsRepository,
    private val scoutedDataRepository: ScoutedDataRepository,
) : ViewModel() {
    // Can be "Auto", "Teleop", "Endgame", or "Pit"
    private val _currentPage = MutableStateFlow("Auto")
    val currentPage: StateFlow<String> = _currentPage.asStateFlow()
    fun changeCurrentPage(newCurrentPage: String) {
        _currentPage.value = newCurrentPage
    }

    val DEFAULT_FORM_MATCH_AUTO_JSON = """
[
  { "id": 0, "fieldName": "Scouter Name", "fieldType": "textbox", "fieldContent": "" },
  { "id": 1, "fieldName": "Starting Position", "fieldType": "starting_position", "fieldContent": "null" },
  { "id": 2, "fieldName": "Robot is preloaded?", "fieldType": "switch", "fieldContent": "false" },
  { "id": 3, "fieldName": "Robot picks up from...", "fieldType": "checkbox", "fieldContent": "" },
  { "id": 4, "fieldName": "Hub Scoring", "fieldType": "hub_scoring_auto", "fieldContent": "null" },
  { "id": 5, "fieldName": "Robot climbs tower?", "fieldType": "switch", "fieldContent": "false" }
]
""".trimIndent()
    val DEFAULT_FORM_MATCH_TELEOP_JSON = """
[
  { "id": 0, "fieldName": "Travel", "fieldType": "checkbox", "fieldContent": "" },
  { "id": 1, "fieldName": "Difficulty travelling", "fieldType": "switch", "fieldContent": "false" },
  { "id": 2, "fieldName": "Plays defense", "fieldType": "switch", "fieldContent": "false" },
  { "id": 3, "fieldName": "Robot picks up from...", "fieldType": "checkbox", "fieldContent": "" },
  { "id": 4, "fieldName": "Pushes fuel into outpost", "fieldType": "switch", "fieldContent": "false" },
  { "id": 5, "fieldName": "Ferry volume", "fieldType": "button_bar", "fieldContent": "null" },
  { "id": 6, "fieldName": "Hub Scoring", "fieldType": "hub_scoring_teleop", "fieldContent": "null" }
]
""".trimIndent()
    val DEFAULT_FORM_MATCH_ENDGAME_JSON = """
[
  { "id": 0, "fieldName": "Tower level", "fieldType": "dropdown", "fieldContent": "" },
  { "id": 1, "fieldName": "Robot died during match?", "fieldType": "switch", "fieldContent": "false" },
  { "id": 2, "fieldName": "Qualitative notes", "fieldType": "textbox", "fieldContent": "" }
]
""".trimIndent()
    val DEFAULT_FORM_PIT_JSON = """
[
  { "id": 0, "fieldName": "Scouter Names", "fieldType": "textbox", "fieldContent": "" },
  { "id": 1, "fieldName": "Robot picks up from...", "fieldType": "checkbox", "fieldContent": "[]" },
  { "id": 2, "fieldName": "Approximate Fuel Capacity", "fieldType": "textbox", "fieldContent": "" },
  { "id": 3, "fieldName": "Where can the robot travel", "fieldType": "checkbox", "fieldContent": "[]" },
  { "id": 4, "fieldName": "Robot's Drivetrain", "fieldType": "textbox", "fieldContent": "" },
  { "id": 5, "fieldName": "What levels can it climb?", "fieldType": "checkbox", "fieldContent": "[]" },
  { "id": 6, "fieldName": "Auto Capabilities?", "fieldType": "textbox", "fieldContent": "" },
  { "id": 7, "fieldName": "Any other notes go here:", "fieldType": "textbox", "fieldContent": "" }
]
    """.trimIndent()

    private val _matchAutoJson = MutableStateFlow(Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_AUTO_JSON))
    val matchAutoJson: StateFlow<List<Field>> = _matchAutoJson.asStateFlow()
    fun changeMatchAutoJson(newMatchAutoJson: List<Field>) {
        _matchAutoJson.value = newMatchAutoJson
    }

    private val _matchTeleopJson = MutableStateFlow(Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_TELEOP_JSON))
    val matchTeleopJson: StateFlow<List<Field>> = _matchTeleopJson.asStateFlow()
    fun changeMatchTeleopJson(newMatchTeleopJson: List<Field>) {
        _matchTeleopJson.value = newMatchTeleopJson
    }

    private val _matchEndgameJson = MutableStateFlow(Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_ENDGAME_JSON))
    val matchEndgameJson: StateFlow<List<Field>> = _matchEndgameJson.asStateFlow()
    fun changeMatchEndgameJson(newMatchEndgameJson: List<Field>) {
        _matchEndgameJson.value = newMatchEndgameJson
    }

    private val _pitJson = MutableStateFlow(Json.decodeFromString<List<Field>>(DEFAULT_FORM_PIT_JSON))
    val pitJson: StateFlow<List<Field>> = _pitJson.asStateFlow()
    fun changePitJson(newPitJson: List<Field>) {
        _pitJson.value = newPitJson
    }

    // File paths for robot photos
    private val _robotPhotos = MutableStateFlow<List<String>>(emptyList())
    val robotPhotos: StateFlow<List<String>> = _robotPhotos.asStateFlow()
    fun addRobotPhoto(photo: String) {
        _robotPhotos.value += photo
    }
    fun makeRobotPhotoPrimary(photo: String) {
        _robotPhotos.value = listOf(photo) + (_robotPhotos.value - photo)
    }

    // The file itself is only deleted on submit, so that canceling the form keeps it
    fun removeRobotPhoto(photo: String) {
        _robotPhotos.value -= photo
    }

    fun loadRobotPhotos() {
        clearPendingRobotPhotos()
        _robotPhotos.value = getRobotPhotos(currentEvent, selectedTeam.value)
    }

    fun resetFormJsons() {
        _matchAutoJson.value = Json.decodeFromString(DEFAULT_FORM_MATCH_AUTO_JSON)
        _matchTeleopJson.value = Json.decodeFromString(DEFAULT_FORM_MATCH_TELEOP_JSON)
        _matchEndgameJson.value = Json.decodeFromString(DEFAULT_FORM_MATCH_ENDGAME_JSON)
        _pitJson.value = Json.decodeFromString(DEFAULT_FORM_PIT_JSON)
    }

    fun saveFieldValue(id: Int, fieldContent: String) {
        val updateList: (List<Field>) -> List<Field> = { list ->
            list.map { field ->
                if (field.id == id) field.copy(fieldContent = fieldContent) else field
            }
        }

        when (currentPage.value) {
            "Auto" -> _matchAutoJson.value = updateList(_matchAutoJson.value)
            "Teleop" -> _matchTeleopJson.value = updateList(_matchTeleopJson.value)
            "Endgame" -> _matchEndgameJson.value = updateList(_matchEndgameJson.value)
            "Pit" -> _pitJson.value = updateList(_pitJson.value)
            else -> println("ERROR: Invalid page, could not save field data!")
        }
    }

    fun getFieldJson(): StateFlow<List<Field>> {
        return when (currentPage.value) {
            "Auto" -> _matchAutoJson
            "Teleop" -> _matchTeleopJson
            "Endgame" -> _matchEndgameJson
            "Pit" -> _pitJson
            else -> _matchAutoJson // default
        }
    }

    val settings: StateFlow<AppSettings?> = settingsRepository.settings
    val currentEvent: String
        get() = settings.value?.currentEvent ?: ""
    val deviceRobotAssignment: String?
        get() = settings.value?.deviceRobotAssignment
    val alliance: String?
        get() = deviceRobotAssignment?.dropLast(2)
    private val _matchNumber = MutableStateFlow("")
    val matchNumber: StateFlow<String> = _matchNumber.asStateFlow()
    fun changeMatchNumber(newMatchNumber: String) {
        _matchNumber.value = newMatchNumber
    }

    private val _selectedTeam = MutableStateFlow("")
    val selectedTeam: StateFlow<String> = _selectedTeam.asStateFlow()
    fun changeSelectedTeam(newTeam: String) {
        _selectedTeam.value = newTeam
    }

    val robotNumber: Int?
        get() = deviceRobotAssignment?.takeLast(1)?.toIntOrNull()

    suspend fun getPitTeamList(): List<String> {
        val deviceName = settings.value?.deviceRobotAssignment
        val eventName = settings.value?.currentEvent
        if (eventName == null || eventName == "") {
            showAlert("Error getting event teams:", "Current event not found. Make sure you select an event!")
            return emptyList()
        }
        val teamList = eventsRepository.getEventByName(eventName).first()?.eventTeamList ?: emptyList()
        return assignPitTeams(teamList, deviceName ?: "")
    }

    suspend fun getCurrentForm(currentEvent: String, formType: String): String {
        val event = eventsRepository.getEventByName(currentEvent).first() ?: return "None Selected"
        return when (formType) {
            "pit" -> event.pitForm
            "match" -> event.matchForm
            else -> "ERROR: Invalid form type"
        }
    }

    suspend fun getPitDataStatus(team: String): String {
        val rawPitData = scoutedDataRepository.getPitData(team, "OKC Pit Form 2026", currentEvent).first()?.scoutedData
            ?: return "Not Started"

        val pitData = Json.decodeFromString<List<Field>>(rawPitData)

        val isIncomplete = pitData.any { field ->
            field.fieldContent.isBlank() || field.fieldContent == "[]" || field.fieldContent == "null"
        }

        return if (isIncomplete) "Incomplete" else "Complete"
    }

    suspend fun getCurrentTeam(): String {
        val event = eventsRepository.getEventByName(settings.value?.currentEvent ?: "")
        val jsonString = event.first()?.matchInfo
        val matches = Json.decodeFromString<List<TBAMatch>>(jsonString ?: "")

        val currentAlliance = this.alliance ?: return "Could not find team"
        val currentRobotNumber = this.robotNumber ?: return "Could not find team"

        for (match in matches) {
            val isPlayoff = match.compLevel != "qm"

            // check if the match is the one we're looking for: type AND number
            if (isPlayoff == (settings.value?.playoffsActive ?: false) && match.matchNumber.toString() == matchNumber.value) {
                if (currentAlliance == "Red") {
                    return match.alliances.red.teamKeys[currentRobotNumber - 1].substring(3)
                }
                if (currentAlliance == "Blue") {
                    return match.alliances.blue.teamKeys[currentRobotNumber - 1].substring(3)
                }
            }
        }
        return "ERROR: Could not find team"
    }

    // Everything below is loaded ahead of time and kept up to date
    // The values are null until they have loaded.
    private val eventData: Flow<Event?> = settings.filterNotNull()
        .map { it.currentEvent }
        .distinctUntilChanged()
        .flatMapLatest { eventsRepository.getEventByName(it) }
        .distinctUntilChanged()
        .shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

    // Blank if the event has no match form
    val matchForm: StateFlow<String?> = eventData
        .map { it?.matchForm ?: "" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val eventMatches: Flow<Pair<Event?, List<TBAMatch>>> = eventData
        .map { event -> event to parseMatches(event) }
        .flowOn(Dispatchers.Default)
        .shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

    // The team this device scouts in the entered match
    val matchTeam: StateFlow<MatchTeam?> = combine(
        eventMatches,
        settings.filterNotNull(),
        matchNumber
    ) { (event, matches), settings, matchNumber ->
        findAssignedTeam(
            matches, matchNumber.toIntOrNull(), settings.playoffsActive, settings.deviceRobotAssignment
        )?.let { MatchTeam(it, event.teamName(it)) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Null during playoffs, because playoff matches don't have unique numbers
    val matchProgress: StateFlow<MatchProgress?> = eventMatches
        .flatMapLatest { (event, matches) ->
            if (event == null) return@flatMapLatest flowOf(null)
            combine(
                settings.filterNotNull(),
                scoutedDataRepository.getScoutedMatchNumbers("OKC Match Form 2026", event.customEventName)
            ) { settings, scoutedNumbers ->
                if (settings.playoffsActive) null
                else getQualsProgress(
                    matches, scoutedNumbers.mapNotNull { it.toIntOrNull() }.toSet(), settings.deviceRobotAssignment
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val pitTeams: StateFlow<List<PitTeam>?> = eventData
        .flatMapLatest { event ->
            if (event == null) return@flatMapLatest flowOf(emptyList())
            combine(
                settings.filterNotNull().map { it.deviceRobotAssignment }.distinctUntilChanged(),
                scoutedDataRepository.getAllPitData("OKC Pit Form 2026", event.customEventName)
            ) { assignment, pitData ->
                assignPitTeams(event.eventTeamList, assignment).map { team ->
                    val savedData = pitData.firstOrNull { it.team == team }?.scoutedData
                    val status = if (savedData == null) PitDataStatus.NOT_STARTED else getPitDataStatus(
                        pitData = Json.decodeFromString(savedData),
                        hasPhotos = getRobotPhotos(event.customEventName, team).isNotEmpty()
                    )
                    PitTeam(team, event.teamName(team), status)
                }
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private fun parseMatches(event: Event?): List<TBAMatch> {
        if (event == null || event.matchInfo.isBlank()) return emptyList()
        return try {
            Json.decodeFromString(event.matchInfo)
        } catch (e: IllegalArgumentException) {
            emptyList()
        }
    }

    private fun Event?.teamName(team: String): String =
        this?.eventTeamNameList?.getOrNull(eventTeamList.indexOf(team)) ?: ""

    fun savePitData(team: String) {
        // Photos go first because the team's status is updated as soon as the data is saved
        saveRobotPhotos(currentEvent, team, robotPhotos.value)
        scoutedDataRepository.insertPitData(
            ScoutedData(
                id = 0,
                eventName = currentEvent,
                team = team,
                matchNumber = "0",
                formName = "OKC Pit Form 2026",
                formType = "pit",
                scoutedData = Json.encodeToString(pitJson.value)
            ),
            eventName = currentEvent
        )
    }

    suspend fun loadPreviousPitData() {
        val oldData = scoutedDataRepository.getPitData(selectedTeam.value, "OKC Pit Form 2026", currentEvent).first()?.scoutedData
        if (oldData != null) {
            changePitJson(newPitJson = Json.decodeFromString(oldData))
        }
    }

    suspend fun hasUnsavedPitData(): Boolean {
        val savedData = scoutedDataRepository.getPitData(selectedTeam.value, "OKC Pit Form 2026", currentEvent).first()?.scoutedData
        return pitJson.value != Json.decodeFromString<List<Field>>(savedData ?: DEFAULT_FORM_PIT_JSON) ||
            robotPhotos.value != getRobotPhotos(currentEvent, selectedTeam.value)
    }

    fun hasUnsavedMatchData(): Boolean {
        return matchAutoJson.value != Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_AUTO_JSON) ||
            matchTeleopJson.value != Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_TELEOP_JSON) ||
            matchEndgameJson.value != Json.decodeFromString<List<Field>>(DEFAULT_FORM_MATCH_ENDGAME_JSON)
    }

    fun saveMatchData() {
        scoutedDataRepository.insertMatchData(
            ScoutedData(
                id = 0,
                eventName = settings.value?.currentEvent ?: "MOKC 2026",
                team = selectedTeam.value,
                matchNumber = matchNumber.value,
                formName = "OKC Match Form 2026",
                formType = "match",
                scoutedData = listOf(
                    Json.encodeToString(matchAutoJson.value),
                    Json.encodeToString(matchTeleopJson.value),
                    Json.encodeToString(matchEndgameJson.value)
                ).toString()
            )
        )
    }
}
