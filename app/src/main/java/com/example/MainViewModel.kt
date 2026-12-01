package com.example

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

// Match draft class for fixture scheduling computations
data class MatchDraft(
    var home: Int,
    var away: Int,
    var venue: String
)

data class StandingRow(
    val teamId: Int,
    val name: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int
)

data class ScorerStat(val name: String, val team: String, val goals: Int)
data class CardStat(val name: String, val team: String, val count: Int)
data class MotmStat(val name: String, val awards: Int)

const val DEFAULT_SEASON_NAME = "MOSSL 2026"

fun normalizeSeasonName(raw: String): String =
    raw.trim().replace(Regex("\\s+"), " ").ifBlank { DEFAULT_SEASON_NAME }

fun formatSeasonHeadline(seasonName: String): String {
    val normalized = normalizeSeasonName(seasonName)
    return if (normalized.endsWith("season", ignoreCase = true)) {
        normalized
    } else {
        "$normalized Season"
    }
}

fun formatShareLeagueHeader(seasonName: String): String {
    val normalized = normalizeSeasonName(seasonName)
    val mosslYearMatch = Regex("""^mossl\s+(\d{4})(?:\s+season)?$""", RegexOption.IGNORE_CASE).matchEntire(normalized)
    return if (mosslYearMatch != null) {
        "Masvingo Organized Social Soccer League(MOSSL) ~${mosslYearMatch.groupValues[1]}"
    } else {
        normalized
    }
}

fun extractSeasonBadgeLabel(seasonName: String): String {
    val normalized = normalizeSeasonName(seasonName)
    val yearMatch = Regex("""\b(20\d{2})\b""").find(normalized)
    return if (yearMatch != null) "Season ${yearMatch.groupValues[1]}" else normalized
}

fun buildSeasonHashtag(seasonName: String): String {
    val clean = normalizeSeasonName(seasonName).replace(Regex("[^A-Za-z0-9]"), "")
    return if (clean.isNotBlank()) "#$clean" else "#MOSSL2026"
}

fun suggestNextSeasonName(currentSeasonName: String): String {
    val normalized = normalizeSeasonName(currentSeasonName)
    val yearMatch = Regex("""\b(20\d{2})\b""").find(normalized)
    return if (yearMatch != null) {
        val nextYear = yearMatch.groupValues[1].toInt() + 1
        normalized.replaceRange(yearMatch.range, nextYear.toString())
    } else {
        val calYear = Calendar.getInstance().get(Calendar.YEAR)
        "MOSSL $calYear"
    }
}

fun buildSeasonBackupFileName(seasonName: String): String {
    val slug = normalizeSeasonName(seasonName)
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "mossl_2026" }
    return "${slug}_backup.json"
}

data class SharedGroundGroup(
    val groundName: String,
    val teams: List<TeamEntity>
)

data class SchedulePrerequisites(
    val totalTeams: Int,
    val isValidTeamCount: Boolean,
    val sharedGroundPairs: List<SharedGroundGroup>,
    val crowdedGroundGroups: List<SharedGroundGroup>,
    val isZeroClashPossible: Boolean
)

data class GeneratedSeasonSchedule(
    val weeks: List<List<MatchDraft>>,
    val maxConsecutiveHome: Int,
    val maxConsecutiveAway: Int,
    val groundClashes: Int,
    val crowdedGroundGroups: List<SharedGroundGroup>
)

fun normalizeGroundKey(ground: String): String =
    ground.trim().lowercase().replace(Regex("\\s+"), " ")

fun analyzeSchedulePrerequisites(teams: List<TeamEntity>): SchedulePrerequisites {
    val grouped = teams
        .filter { it.ground.isNotBlank() }
        .groupBy { normalizeGroundKey(it.ground) }
        .filter { it.value.size > 1 }
        .values
        .map { group ->
            SharedGroundGroup(
                groundName = group.first().ground.trim(),
                teams = group
            )
        }

    val pairs = grouped.filter { it.teams.size == 2 }
    val crowded = grouped.filter { it.teams.size > 2 }

    return SchedulePrerequisites(
        totalTeams = teams.size,
        isValidTeamCount = teams.size == 20,
        sharedGroundPairs = pairs,
        crowdedGroundGroups = crowded,
        isZeroClashPossible = teams.size == 20 && crowded.isEmpty()
    )
}

/**
 * Generates a 38-week double round-robin schedule for 20 teams using the canonical Berger table:
 * 1. Every team plays 19 Home and 19 Away matches (playing every opponent once Home, once Away).
 * 2. Home/Away alternates normally with at most 2 consecutive Home or Away matches (zero HHH/AAA).
 * 3. Leg 2 reverses Leg 1 in reverse round order with Home/Away swapped so no streak crosses Week 19 -> 20.
 * 4. Shared-ground team pairs are assigned to complementary Berger slots so one is Home and one is Away every week.
 */
fun generateDoubleRoundRobinSeason(
    teams: List<TeamEntity>,
    random: kotlin.random.Random = kotlin.random.Random.Default
): GeneratedSeasonSchedule {
    val prereqs = analyzeSchedulePrerequisites(teams)
    if (teams.size != 20) {
        return GeneratedSeasonSchedule(
            weeks = emptyList(),
            maxConsecutiveHome = 0,
            maxConsecutiveAway = 0,
            groundClashes = 0,
            crowdedGroundGroups = prereqs.crowdedGroundGroups
        )
    }

    // 10 disjoint complementary slot pairs in the 20-team Berger table:
    // Every pair has strictly opposite Home/Away status in all 18 non-H2H rounds,
    // and plays each other in the remaining round (1 Home, 1 Away).
    val slotPairs = (0 until 9).map { m ->
        ((10 * (2 * m)) % 19) to ((10 * (2 * m + 1)) % 19)
    } + listOf(((10 * 18) % 19) to 19)

    val groundGroups = teams.indices
        .filter { teams[it].ground.isNotBlank() }
        .groupBy { normalizeGroundKey(teams[it].ground) }

    val pairedTeams = mutableListOf<Pair<Int, Int>>()
    val unpairedTeams = mutableListOf<Int>()

    for (idx in teams.indices) {
        if (teams[idx].ground.isBlank()) {
            unpairedTeams.add(idx)
        }
    }
    for (group in groundGroups.values) {
        val shuffled = group.shuffled(random)
        var i = 0
        while (i + 1 < shuffled.size && pairedTeams.size < slotPairs.size) {
            pairedTeams.add(shuffled[i] to shuffled[i + 1])
            i += 2
        }
        while (i < shuffled.size) {
            unpairedTeams.add(shuffled[i])
            i++
        }
    }

    val shuffledSlotPairs = slotPairs.shuffled(random)
    val slotToTeam = IntArray(20) { -1 }

    pairedTeams.forEachIndexed { pairIdx, (teamA, teamB) ->
        val (slot1, slot2) = shuffledSlotPairs[pairIdx]
        if (random.nextBoolean()) {
            slotToTeam[slot1] = teamA
            slotToTeam[slot2] = teamB
        } else {
            slotToTeam[slot1] = teamB
            slotToTeam[slot2] = teamA
        }
    }

    val remainingSlots = shuffledSlotPairs
        .drop(pairedTeams.size)
        .flatMap { listOf(it.first, it.second) }
    val shuffledSingles = unpairedTeams.shuffled(random)

    remainingSlots.forEachIndexed { idx, slot ->
        slotToTeam[slot] = shuffledSingles[idx]
    }

    val flipGlobal = random.nextBoolean()
    val leg1Weeks = (0 until 19).map { r ->
        val pivotOpp = (10 * r) % 19
        val weekMatches = mutableListOf<MatchDraft>()

        var slotH0 = if (r % 2 == 0) pivotOpp else 19
        var slotA0 = if (r % 2 == 0) 19 else pivotOpp
        if (flipGlobal) {
            val tmp = slotH0
            slotH0 = slotA0
            slotA0 = tmp
        }
        val h0 = slotToTeam[slotH0]
        val a0 = slotToTeam[slotA0]
        weekMatches.add(MatchDraft(home = h0, away = a0, venue = teams[h0].ground))

        for (d in 1..9) {
            var slotH = (pivotOpp + d) % 19
            var slotA = (pivotOpp - d + 19) % 19
            if (flipGlobal) {
                val tmp = slotH
                slotH = slotA
                slotA = tmp
            }
            val h = slotToTeam[slotH]
            val a = slotToTeam[slotA]
            weekMatches.add(MatchDraft(home = h, away = a, venue = teams[h].ground))
        }

        weekMatches
    }

    // Round 2 (Gameweeks 20..38): exact reverse fixtures (Home <-> Away swapped) using an odd cyclic shift
    // so GW 20 never immediately repeats GW 19's matchup and no HHH/AAA streak crosses the boundary.
    val oddShift = listOf(3, 5, 7, 9, 11, 13, 15).random(random)
    val leg2Weeks = (0 until 19).map { j ->
        leg1Weeks[(j + oddShift) % 19].map { m ->
            MatchDraft(home = m.away, away = m.home, venue = teams[m.away].ground)
        }
    }

    val fullSeasonWeeks = leg1Weeks + leg2Weeks

    val curH = IntArray(20)
    val curA = IntArray(20)
    var maxH = 0
    var maxA = 0
    var groundClashes = 0

    for (weekMatches in fullSeasonWeeks) {
        val homeGroundUsage = mutableMapOf<String, Int>()
        for (m in weekMatches) {
            curH[m.home]++
            curA[m.home] = 0
            if (curH[m.home] > maxH) maxH = curH[m.home]

            curA[m.away]++
            curH[m.away] = 0
            if (curA[m.away] > maxA) maxA = curA[m.away]

            val gKey = normalizeGroundKey(teams[m.home].ground)
            if (gKey.isNotBlank()) {
                homeGroundUsage[gKey] = (homeGroundUsage[gKey] ?: 0) + 1
            }
        }
        for (count in homeGroundUsage.values) {
            if (count > 1) {
                groundClashes += (count - 1)
            }
        }
    }

    return GeneratedSeasonSchedule(
        weeks = fullSeasonWeeks,
        maxConsecutiveHome = maxH,
        maxConsecutiveAway = maxA,
        groundClashes = groundClashes,
        crowdedGroundGroups = prereqs.crowdedGroundGroups
    )
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao)

    val teamsState = repository.allTeams.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val matchesState = repository.allMatches.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val refereesState = repository.allReferees.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val goalScorersState = repository.allGoalScorers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current viewing week state
    private val _currentWeekState = MutableStateFlow(1)
    val currentWeekState: StateFlow<Int> = _currentWeekState.asStateFlow()

    private val prefs = application.getSharedPreferences("mossl_app_prefs", Context.MODE_PRIVATE)
    private val archivePrefs = application.getSharedPreferences("mossl_season_archives", Context.MODE_PRIVATE)

    private val _seasonArchivesState = MutableStateFlow(
        deserializeSeasonArchives(archivePrefs.getString("archives_json", null))
    )
    val seasonArchivesState: StateFlow<List<SeasonArchiveSnapshot>> = _seasonArchivesState.asStateFlow()

    fun deleteSeasonArchive(archiveId: String) {
        val updated = _seasonArchivesState.value.filterNot { it.id == archiveId }
        _seasonArchivesState.value = updated
        archivePrefs.edit().putString("archives_json", serializeSeasonArchives(updated)).apply()
    }

    // Last shared week in ShareView (persisted across sessions)
    private val _lastSharedWeekState = MutableStateFlow(
        prefs.getInt("last_shared_week", 0).takeIf { it in 1..38 }
    )
    val lastSharedWeekState: StateFlow<Int?> = _lastSharedWeekState.asStateFlow()

    // Active season name (defaults to MOSSL 2026, customizable when starting a new season or renaming)
    private val _seasonNameState = MutableStateFlow(
        normalizeSeasonName(prefs.getString("season_name", DEFAULT_SEASON_NAME) ?: DEFAULT_SEASON_NAME)
    )
    val seasonNameState: StateFlow<String> = _seasonNameState.asStateFlow()

    // Light / Dark theme preference (persisted across sessions)
    private val _isDarkThemeState = MutableStateFlow(
        prefs.getBoolean("is_dark_theme", true)
    )
    val isDarkThemeState: StateFlow<Boolean> = _isDarkThemeState.asStateFlow()

    fun setDarkTheme(isDark: Boolean) {
        _isDarkThemeState.value = isDark
        prefs.edit().putBoolean("is_dark_theme", isDark).apply()
    }

    fun toggleTheme() {
        setDarkTheme(!_isDarkThemeState.value)
    }

    fun updateSeasonName(newName: String) {
        val normalized = normalizeSeasonName(newName)
        _seasonNameState.value = normalized
        prefs.edit().putString("season_name", normalized).apply()
    }

    init {
        // Auto-initialize default 20 MOSSL teams, referees, official 38-week fixtures/results, and top scorers
        viewModelScope.launch {
            val currentTeams = repository.allTeams.first()
            val currentMatches = repository.allMatches.first()
            val currentReferees = repository.allReferees.first()
            val currentScorers = repository.allGoalScorers.first()
            val alreadySeededV3 = prefs.getBoolean("season_2026_v3_seeded", false)
            val alreadySyncedV4 = prefs.getBoolean("season_2026_v4_fixtures_sync", false)

            if (currentTeams.isEmpty() && currentMatches.isEmpty()) {
                // Fresh install: seed complete season dataset once
                preloadMidSeasonData(force = true)
                prefs.edit()
                    .putBoolean("season_2026_v3_seeded", true)
                    .putBoolean("season_2026_v4_fixtures_sync", true)
                    .apply()
            } else if (!alreadySeededV3 || !alreadySyncedV4) {
                // One-time upgrade sync for pre-existing installations (never runs again once marked)
                val needsFullReseed = currentTeams.size != 20 ||
                    currentMatches.size != 380 ||
                    currentReferees.isEmpty() ||
                    currentScorers.isEmpty()

                if (needsFullReseed) {
                    preloadMidSeasonData(force = true)
                } else {
                    PreloadedSeasonData.defaultReferees.forEach { ref ->
                        if (currentReferees.none { it.name.trim().equals(ref.name.trim(), ignoreCase = true) }) {
                            repository.insertReferee(ref)
                        }
                    }
                    currentTeams.forEach { team ->
                        if (team.name == "Chibuku") {
                            repository.updateTeam(team.copy(name = "FC Whispers", ground = "Mucheke B Arena 1"))
                        } else if (team.name == "FC Whispers" && team.ground != "Mucheke B Arena 1") {
                            repository.updateTeam(team.copy(ground = "Mucheke B Arena 1"))
                        }
                    }
                    currentScorers.forEach { scorer ->
                        if (scorer.team == "Chibuku" || scorer.team == "Chibuku FC") {
                            repository.updateGoalScorer(scorer.copy(team = "FC Whispers"))
                        }
                    }

                    val refreshedTeams = repository.allTeams.first()
                    val teamMap = refreshedTeams.associate { it.name.trim().lowercase() to it }
                    val updatedReferees = repository.allReferees.first()
                    val refMap = updatedReferees.associate { it.name.trim().lowercase() to it.id }

                    // Normalize any legacy Chibuku references in existing matches before pairing
                    val normalizedExistingMatches = currentMatches.map { match ->
                        if (match.homeTeamName == "Chibuku" || match.awayTeamName == "Chibuku") {
                            val updated = match.copy(
                                homeTeamName = if (match.homeTeamName == "Chibuku") "FC Whispers" else match.homeTeamName,
                                awayTeamName = if (match.awayTeamName == "Chibuku") "FC Whispers" else match.awayTeamName
                            )
                            repository.updateMatch(updated)
                            updated
                        } else {
                            match
                        }
                    }

                    // Key existing second-leg matches (Weeks 20-38) by (homeTeam, awayTeam) so we can safely
                    // re-assign updated matchweeks and official results while preserving scorers/cards/MOTM/referees.
                    val existingSecondLegByPair = normalizedExistingMatches
                        .filter { it.week >= 20 }
                        .associateBy {
                            it.homeTeamName.trim().lowercase() to it.awayTeamName.trim().lowercase()
                        }

                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val cal = Calendar.getInstance()
                    val calBase = Calendar.getInstance().apply {
                        set(2026, Calendar.APRIL, 11)
                    }

                    PreloadedSeasonData.allSeasonMatches
                        .filter { it.week >= 20 }
                        .forEach { pm ->
                            val existing = existingSecondLegByPair[
                                pm.homeTeamName.trim().lowercase() to pm.awayTeamName.trim().lowercase()
                            ]
                            cal.time = calBase.time
                            cal.add(Calendar.DAY_OF_YEAR, (pm.week - 1) * 7)
                            val dateStr = sdf.format(cal.time)
                            val defaultRefId = pm.defaultRefereeName?.let { refMap[it.trim().lowercase()] }

                            if (existing != null) {
                                val resolvedHGoals = pm.hGoals ?: if (existing.week == pm.week) existing.hGoals else null
                                val resolvedAGoals = pm.aGoals ?: if (existing.week == pm.week) existing.aGoals else null
                                val resolvedAbandoned = if (pm.hGoals != null) false else if (existing.week == pm.week) existing.isAbandoned else false
                                val resolvedWalkover = if (pm.hGoals != null) false else if (existing.week == pm.week) existing.isWalkover else false
                                val resolvedRefId = existing.refereeId ?: defaultRefId

                                val updated = existing.copy(
                                    week = pm.week,
                                    dateStr = dateStr,
                                    hGoals = resolvedHGoals,
                                    aGoals = resolvedAGoals,
                                    isAbandoned = resolvedAbandoned,
                                    isWalkover = resolvedWalkover,
                                    refereeId = resolvedRefId
                                )
                                if (updated != existing) {
                                    repository.updateMatch(updated)
                                }
                            } else {
                                val homeTeam = teamMap[pm.homeTeamName.trim().lowercase()]
                                val awayTeam = teamMap[pm.awayTeamName.trim().lowercase()]
                                val venue = PreloadedSeasonData.teamGroundMap[pm.homeTeamName] ?: (homeTeam?.ground ?: "Home Ground")
                                repository.insertMatch(
                                    MatchEntity(
                                        week = pm.week,
                                        dateStr = dateStr,
                                        homeTeamId = homeTeam?.id ?: 0,
                                        awayTeamId = awayTeam?.id ?: 0,
                                        homeTeamName = pm.homeTeamName,
                                        awayTeamName = pm.awayTeamName,
                                        venue = venue,
                                        refereeId = defaultRefId,
                                        hGoals = pm.hGoals,
                                        aGoals = pm.aGoals,
                                        isAbandoned = false
                                    )
                                )
                            }
                        }
                }
                prefs.edit()
                    .putBoolean("season_2026_v3_seeded", true)
                    .putBoolean("season_2026_v4_fixtures_sync", true)
                    .apply()
            }
        }

        // Set initial viewing week once when matches first load (without overriding user-selected weeks on later updates)
        viewModelScope.launch {
            matchesState
                .filter { it.isNotEmpty() }
                .take(1)
                .collect { matches ->
                    _currentWeekState.value = computeDefaultActiveWeek(matches)
                }
        }
    }

    private fun computeDefaultActiveWeek(matches: List<MatchEntity>): Int {
        return computeDefaultSeasonWeek(matches)
    }

    fun preloadMidSeasonData(force: Boolean = false) {
        viewModelScope.launch {
            if (force) {
                repository.clearAllMatches()
                repository.clearAllTeams()
                repository.clearAllReferees()
                repository.clearAllGoalScorers()
                updateSeasonName(DEFAULT_SEASON_NAME)
            }

            var currentTeams = repository.allTeams.first()
            if (currentTeams.size != 20) {
                repository.clearAllTeams()
                repository.insertAllTeams(PreloadedSeasonData.defaultTeams)
                currentTeams = repository.allTeams.first()
            }

            var currentReferees = repository.allReferees.first()
            if (currentReferees.isEmpty()) {
                PreloadedSeasonData.defaultReferees.forEach { ref ->
                    repository.insertReferee(ref)
                }
                currentReferees = repository.allReferees.first()
            }

            var currentScorers = repository.allGoalScorers.first()
            if (currentScorers.isEmpty()) {
                repository.insertAllGoalScorers(PreloadedSeasonData.defaultGoalScorers)
            }

            val teamMap = currentTeams.associate { it.name.trim().lowercase() to it }
            val refMap = currentReferees.associate { it.name.trim().lowercase() to it.id }

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            // Set base season start date so Week 20 corresponds to Saturday 22/08/2026
            val calBase = Calendar.getInstance().apply {
                set(2026, Calendar.APRIL, 11)
            }

            val entities = PreloadedSeasonData.allSeasonMatches.map { pm ->
                cal.time = calBase.time
                cal.add(Calendar.DAY_OF_YEAR, (pm.week - 1) * 7)
                val dateStr = sdf.format(cal.time)

                val homeTeam = teamMap[pm.homeTeamName.trim().lowercase()]
                val awayTeam = teamMap[pm.awayTeamName.trim().lowercase()]

                val homeId = homeTeam?.id ?: 0
                val awayId = awayTeam?.id ?: 0
                val venue = PreloadedSeasonData.teamGroundMap[pm.homeTeamName] ?: (homeTeam?.ground ?: "Home Ground")
                val assignedRefId = pm.defaultRefereeName?.let { refMap[it.trim().lowercase()] }

                MatchEntity(
                    week = pm.week,
                    dateStr = dateStr,
                    homeTeamId = homeId,
                    awayTeamId = awayId,
                    homeTeamName = pm.homeTeamName,
                    awayTeamName = pm.awayTeamName,
                    venue = venue,
                    refereeId = assignedRefId,
                    hGoals = pm.hGoals,
                    aGoals = pm.aGoals,
                    isAbandoned = false
                )
            }

            repository.clearAllMatches()
            repository.insertAllMatches(entities)
            _currentWeekState.value = computeDefaultActiveWeek(entities)
            _lastSharedWeekState.value = null
            prefs.edit().remove("last_shared_week").apply()
        }
    }

    private suspend fun preloadDefaultTeams() {
        repository.insertAllTeams(PreloadedSeasonData.defaultTeams)
    }

    fun selectWeek(week: Int) {
        _currentWeekState.value = week
    }

    fun recordLastSharedWeek(week: Int) {
        val valid = week.coerceIn(1, 38)
        _lastSharedWeekState.value = valid
        prefs.edit().putInt("last_shared_week", valid).apply()
    }

    // Fixture Generation following MOSSL rules:
    // 1. 20 teams -> 38 weeks (19 Home, 19 Away per team)
    // 2. Normally alternate Home/Away, max 2 consecutive Home or Away
    // 3. Zero 3-in-a-row (HHH / AAA strictly disallowed)
    // 4. Shared-ground teams play opposite each other (1 Home, 1 Away) every week
    fun generateFixtures(startDateStr: String, newSeasonName: String? = null) {
        viewModelScope.launch {
            val currentTeams = teamsState.value
            if (currentTeams.size != 20) return@launch

            val schedule = generateDoubleRoundRobinSeason(currentTeams)
            if (schedule.weeks.isEmpty()) return@launch

            // Automatically save a read-only Season Archive snapshot before resetting fixtures
            val oldMatches = repository.allMatches.first()
            val currentScorers = statsState.value.first
            val snapshot = buildSeasonArchiveSnapshot(
                seasonName = _seasonNameState.value,
                teams = currentTeams,
                matches = oldMatches,
                scorers = currentScorers
            )
            if (snapshot != null) {
                val updatedArchives = listOf(snapshot) + _seasonArchivesState.value
                _seasonArchivesState.value = updatedArchives
                archivePrefs.edit().putString("archives_json", serializeSeasonArchives(updatedArchives)).apply()
            }

            if (!newSeasonName.isNullOrBlank()) {
                updateSeasonName(newSeasonName)
            }

            repository.clearAllMatches()

            val fullSeasonWeeks = schedule.weeks

            // Calculate calendar Saturdays starting at 15:00 hrs
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val startDate = try {
                sdf.parse(startDateStr) ?: Date()
            } catch (e: Exception) {
                Date()
            }

            val cal = Calendar.getInstance()
            val entities = mutableListOf<MatchEntity>()

            for (w in fullSeasonWeeks.indices) {
                cal.time = startDate
                cal.add(Calendar.DAY_OF_YEAR, w * 7)
                val currentDateStr = sdf.format(cal.time)

                val matches = fullSeasonWeeks[w]
                for (m in matches) {
                    val hT = currentTeams[m.home]
                    val aT = currentTeams[m.away]
                    entities.add(
                        MatchEntity(
                            week = w + 1,
                            dateStr = currentDateStr,
                            homeTeamId = hT.id,
                            awayTeamId = aT.id,
                            homeTeamName = hT.name,
                            awayTeamName = aT.name,
                            venue = m.venue
                        )
                    )
                }
            }

            repository.insertAllMatches(entities)
            _currentWeekState.value = 1
            _lastSharedWeekState.value = null
            prefs.edit().remove("last_shared_week").apply()
        }
    }

    // Teams Control
    fun addTeam(name: String, ground: String) {
        viewModelScope.launch {
            if (teamsState.value.size < 20) {
                repository.insertTeam(TeamEntity(name = name, ground = ground))
            }
        }
    }

    fun updateTeam(id: Int, name: String, ground: String) {
        viewModelScope.launch {
            repository.updateTeam(TeamEntity(id = id, name = name, ground = ground))
        }
    }

    fun removeTeam(team: TeamEntity) {
        viewModelScope.launch {
            repository.deleteTeam(team)
        }
    }

    // Assign Referee (Enforces 1 game per referee per gameweek rule)
    fun assignReferee(matchId: Int, refereeId: Int?) {
        viewModelScope.launch {
            val match = matchesState.value.find { it.id == matchId }
            if (match != null) {
                if (refereeId != null) {
                    val conflictingMatch = matchesState.value.find {
                        it.week == match.week && it.id != matchId && it.refereeId == refereeId
                    }
                    if (conflictingMatch != null) {
                        repository.updateMatch(conflictingMatch.copy(refereeId = null))
                    }
                }
                repository.updateMatch(match.copy(refereeId = refereeId))
            }
        }
    }

    // Reschedule a postponed or unplayed fixture to a new date (and optionally clear postponed flag)
    fun rescheduleMatch(matchId: Int, newDateStr: String, clearPostponed: Boolean = true) {
        viewModelScope.launch {
            val match = repository.allMatches.first().find { it.id == matchId }
            if (match != null) {
                repository.updateMatch(
                    match.copy(
                        dateStr = newDateStr.trim(),
                        isPostponed = if (clearPostponed) false else match.isPostponed
                    )
                )
            }
        }
    }

    // Referees panel
    fun addReferee(name: String) {
        viewModelScope.launch {
            repository.insertReferee(RefereeEntity(name = name))
        }
    }

    fun removeReferee(referee: RefereeEntity) {
        viewModelScope.launch {
            repository.deleteReferee(referee)
        }
    }

    // Save Game Result with scorers, cards, MOTM, and extended status options
    fun saveMatchResult(
        matchId: Int,
        hGoals: Int?,
        aGoals: Int?,
        isAbandoned: Boolean,
        abandonedMinute: Int? = null,
        isPostponed: Boolean = false,
        isNoResult: Boolean = false,
        isWalkover: Boolean = false,
        scorers: List<Scorer>,
        yellows: List<Card>,
        reds: List<Card>,
        motm: String
    ) {
        viewModelScope.launch {
            val match = repository.allMatches.first().find { it.id == matchId }
            if (match != null) {
                repository.updateMatch(
                    match.copy(
                        hGoals = hGoals,
                        aGoals = aGoals,
                        isAbandoned = isAbandoned,
                        abandonedMinute = if (isAbandoned) abandonedMinute else null,
                        isPostponed = isPostponed,
                        isNoResult = isNoResult,
                        isWalkover = isWalkover,
                        scorersRaw = MatchConverters.scorersToString(scorers),
                        yellowsRaw = MatchConverters.cardsToString(yellows),
                        redsRaw = MatchConverters.cardsToString(reds),
                        motm = motm
                    )
                )
            }
        }
    }

    // Clear Match Score & Stats (e.g. DPC overrule due to match/scorer inconsistency)
    fun clearMatchScore(matchId: Int, clearStatsToo: Boolean = true) {
        viewModelScope.launch {
            val match = repository.allMatches.first().find { it.id == matchId }
            if (match != null) {
                repository.updateMatch(
                    match.copy(
                        hGoals = null,
                        aGoals = null,
                        isAbandoned = false,
                        abandonedMinute = null,
                        isPostponed = false,
                        isNoResult = false,
                        isWalkover = false,
                        scorersRaw = if (clearStatsToo) "" else match.scorersRaw,
                        yellowsRaw = if (clearStatsToo) "" else match.yellowsRaw,
                        redsRaw = if (clearStatsToo) "" else match.redsRaw,
                        motm = if (clearStatsToo) "" else match.motm
                    )
                )
            }
        }
    }

    // Reactive League Table Computation
    val standingsState = combine(matchesState, teamsState) { matches, teams ->
        computeStandings(matches, teams)
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = emptyList())

    // Player Stats aggregation (combines official Weeks 1-19 goal scorers database with dynamic match log events)
    val statsState = combine(matchesState, goalScorersState) { matches, dbScorers ->
        val scorers = mutableMapOf<String, ScorerStat>()
        val yellows = mutableMapOf<String, CardStat>()
        val reds = mutableMapOf<String, CardStat>()
        val motms = mutableMapOf<String, MotmStat>()

        // 1. Load base goal scorers from database
        dbScorers.forEach { gs ->
            val key = "${gs.name.trim().lowercase()}__${gs.team.trim().lowercase()}"
            scorers[key] = ScorerStat(gs.name.trim(), gs.team.trim(), gs.goals)
        }

        // 2. Aggregate additional match events from match logs (standard played & abandoned-in-progress events)
        matches.forEach { m ->
            if (m.isStandardResult || m.isAbandoned) {
                // Scorers
                val listScorers = MatchConverters.stringToScorers(m.scorersRaw)
                listScorers.forEach { s ->
                    val key = "${s.name.trim().lowercase()}__${s.team.trim().lowercase()}"
                    val existing = scorers[key]
                    scorers[key] = ScorerStat(
                        name = existing?.name ?: s.name.trim(),
                        team = existing?.team ?: s.team.trim(),
                        goals = (existing?.goals ?: 0) + 1
                    )
                }

                // Yellows
                val listYellows = MatchConverters.stringToCards(m.yellowsRaw)
                listYellows.forEach { c ->
                    val key = "${c.name.trim().lowercase()}__${c.team.trim().lowercase()}"
                    val existing = yellows[key]
                    yellows[key] = CardStat(c.name.trim(), c.team.trim(), (existing?.count ?: 0) + 1)
                }

                // Reds
                val listReds = MatchConverters.stringToCards(m.redsRaw)
                listReds.forEach { c ->
                    val key = "${c.name.trim().lowercase()}__${c.team.trim().lowercase()}"
                    val existing = reds[key]
                    reds[key] = CardStat(c.name.trim(), c.team.trim(), (existing?.count ?: 0) + 1)
                }

                // MoTM
                if (m.motm.isNotBlank()) {
                    val key = m.motm.trim()
                    val existing = motms[key]
                    motms[key] = MotmStat(key, (existing?.awards ?: 0) + 1)
                }
            }
        }

        val allScorers = scorers.values.sortedWith(
            compareByDescending<ScorerStat> { it.goals }
                .thenBy { it.name.lowercase() }
        )
        val topYellows = yellows.values.sortedByDescending { it.count }
        val topReds = reds.values.sortedByDescending { it.count }
        val topMotms = motms.values.sortedByDescending { it.awards }

        Triple(allScorers, topYellows, Pair(topReds, topMotms))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Triple(emptyList(), emptyList(), Pair(emptyList(), emptyList()))
    )

    fun addGoalScorer(name: String, team: String, goals: Int) {
        viewModelScope.launch {
            repository.insertGoalScorer(GoalScorerEntity(name = name.trim(), team = team.trim(), goals = goals))
        }
    }

    fun updateGoalScorer(scorer: GoalScorerEntity) {
        viewModelScope.launch {
            repository.updateGoalScorer(scorer)
        }
    }

    fun deleteGoalScorer(scorer: GoalScorerEntity) {
        viewModelScope.launch {
            repository.deleteGoalScorer(scorer)
        }
    }

    // Adjust or clear a player's tabulated base goal tally (useful when DPC overrules scorers)
    fun setOrDeleteBaseScorer(name: String, team: String, newTotalGoals: Int) {
        viewModelScope.launch {
            val allDbScorers = repository.allGoalScorers.first()
            val allMatches = repository.allMatches.first()

            val matchLoggedGoals = allMatches
                .filter { it.isStandardResult || it.isAbandoned }
                .sumOf { m ->
                    MatchConverters.stringToScorers(m.scorersRaw).count { s ->
                        s.name.trim().equals(name.trim(), ignoreCase = true) &&
                            (team.isBlank() || s.team.trim().equals(team.trim(), ignoreCase = true))
                    }
                }

            val targetDbGoals = (newTotalGoals - matchLoggedGoals).coerceAtLeast(0)
            val existing = allDbScorers.firstOrNull {
                it.name.trim().equals(name.trim(), ignoreCase = true) &&
                    it.team.trim().equals(team.trim(), ignoreCase = true)
            }

            if (targetDbGoals <= 0) {
                if (existing != null) {
                    repository.deleteGoalScorer(existing)
                }
            } else {
                if (existing != null) {
                    repository.updateGoalScorer(existing.copy(goals = targetDbGoals))
                } else {
                    repository.insertGoalScorer(
                        GoalScorerEntity(name = name.trim(), team = team.trim(), goals = targetDbGoals)
                    )
                }
            }
        }
    }

    // Batch apply parsed match results (and optional inline scorers/cards/MOTM/referees) from uploaded text
    fun applyImportedMatchResults(
        updates: List<TextImportParser.ParsedMatchUpdate>,
        onComplete: (Int) -> Unit
    ) {
        viewModelScope.launch {
            if (updates.isEmpty()) {
                onComplete(0)
                return@launch
            }
            val currentMatches = repository.allMatches.first().associateBy { it.id }
            var currentReferees = repository.allReferees.first()
            val refMap = currentReferees.associate { it.name.trim().lowercase() to it.id }.toMutableMap()

            var updatedCount = 0
            for (u in updates) {
                val match = currentMatches[u.matchId] ?: continue

                var resolvedRefId = match.refereeId
                if (!u.refereeName.isNullOrBlank()) {
                    val refKey = u.refereeName.trim().lowercase()
                    var rid = refMap[refKey]
                    if (rid == null) {
                        repository.insertReferee(RefereeEntity(name = u.refereeName.trim()))
                        currentReferees = repository.allReferees.first()
                        currentReferees.forEach { r -> refMap[r.name.trim().lowercase()] = r.id }
                        rid = refMap[refKey]
                    }
                    if (rid != null) {
                        resolvedRefId = rid
                    }
                }

                if (u.isClearScore) {
                    repository.updateMatch(
                        match.copy(
                            hGoals = null,
                            aGoals = null,
                            isAbandoned = false,
                            abandonedMinute = null,
                            isPostponed = false,
                            isNoResult = false,
                            isWalkover = false,
                            scorersRaw = "",
                            yellowsRaw = "",
                            redsRaw = "",
                            motm = "",
                            refereeId = resolvedRefId
                        )
                    )
                    updatedCount++
                } else {
                    val newScorersRaw = if (u.scorers.isNotEmpty()) MatchConverters.scorersToString(u.scorers) else match.scorersRaw
                    val newYellowsRaw = if (u.yellows.isNotEmpty()) MatchConverters.cardsToString(u.yellows) else match.yellowsRaw
                    val newRedsRaw = if (u.reds.isNotEmpty()) MatchConverters.cardsToString(u.reds) else match.redsRaw
                    val newMotm = if (u.motm.isNotBlank()) u.motm else match.motm
                    val clearEvents = u.isPostponed || u.isNoResult || u.isWalkover

                    repository.updateMatch(
                        match.copy(
                            hGoals = u.hGoals,
                            aGoals = u.aGoals,
                            isAbandoned = u.isAbandoned,
                            abandonedMinute = if (u.isAbandoned) u.abandonedMinute else null,
                            isPostponed = u.isPostponed,
                            isNoResult = u.isNoResult,
                            isWalkover = u.isWalkover,
                            scorersRaw = if (clearEvents) "" else newScorersRaw,
                            yellowsRaw = if (clearEvents) "" else newYellowsRaw,
                            redsRaw = if (clearEvents) "" else newRedsRaw,
                            motm = if (clearEvents) "" else newMotm,
                            refereeId = resolvedRefId
                        )
                    )
                    updatedCount++
                }
            }

            if (updates.isNotEmpty()) {
                _currentWeekState.value = updates.first().week
            }
            onComplete(updatedCount)
        }
    }

    // Batch apply parsed top goal scorers from uploaded text
    fun applyImportedScorers(
        updates: List<TextImportParser.ParsedScorerUpdate>,
        replaceTotal: Boolean,
        onComplete: (Int) -> Unit
    ) {
        viewModelScope.launch {
            if (updates.isEmpty()) {
                onComplete(0)
                return@launch
            }
            val dbScorers = repository.allGoalScorers.first().toMutableList()
            val allTeams = repository.allTeams.first()
            val allMatches = repository.allMatches.first()
            var applied = 0

            for (u in updates) {
                val cleanName = u.playerName.trim()
                val canonicalTeam = TextImportParser.resolveTeamName(u.teamName, allTeams) ?: u.teamName.trim()

                val existing = dbScorers.firstOrNull { gs ->
                    val gsTeamCanonical = TextImportParser.resolveTeamName(gs.team, allTeams) ?: gs.team.trim()
                    gs.name.trim().equals(cleanName, ignoreCase = true) &&
                        (gs.team.trim().equals(u.teamName.trim(), ignoreCase = true) ||
                            gsTeamCanonical.equals(canonicalTeam, ignoreCase = true))
                }

                if (replaceTotal) {
                    val matchLoggedGoals = allMatches
                        .filter { it.isStandardResult || it.isAbandoned }
                        .sumOf { m ->
                            MatchConverters.stringToScorers(m.scorersRaw).count { s ->
                                val sTeamCanonical = TextImportParser.resolveTeamName(s.team, allTeams) ?: s.team.trim()
                                s.name.trim().equals(cleanName, ignoreCase = true) &&
                                    sTeamCanonical.equals(canonicalTeam, ignoreCase = true)
                            }
                        }
                    val targetDbGoals = (u.goals - matchLoggedGoals).coerceAtLeast(0)
                    if (existing != null) {
                        if (targetDbGoals <= 0) {
                            repository.deleteGoalScorer(existing)
                            dbScorers.remove(existing)
                        } else {
                            val updated = existing.copy(team = canonicalTeam, goals = targetDbGoals)
                            repository.updateGoalScorer(updated)
                            val idx = dbScorers.indexOf(existing)
                            if (idx >= 0) dbScorers[idx] = updated
                        }
                    } else if (targetDbGoals > 0) {
                        val newEntity = GoalScorerEntity(name = cleanName, team = canonicalTeam, goals = targetDbGoals)
                        repository.insertGoalScorer(newEntity)
                        dbScorers.add(newEntity)
                    }
                    applied++
                } else {
                    // Incremental add
                    if (existing != null) {
                        val updated = existing.copy(goals = (existing.goals + u.goals).coerceAtLeast(0))
                        repository.updateGoalScorer(updated)
                        val idx = dbScorers.indexOf(existing)
                        if (idx >= 0) dbScorers[idx] = updated
                    } else if (u.goals > 0) {
                        val newEntity = GoalScorerEntity(name = cleanName, team = canonicalTeam, goals = u.goals)
                        repository.insertGoalScorer(newEntity)
                        dbScorers.add(newEntity)
                    }
                    applied++
                }
            }
            onComplete(applied)
        }
    }

    // Batch apply parsed referee names from uploaded text
    fun applyImportedReferees(
        names: List<String>,
        onComplete: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val existing = repository.allReferees.first()
            val existingKeys = existing.map { it.name.trim().lowercase() }.toMutableSet()
            var added = 0
            for (name in names) {
                val clean = name.trim()
                if (clean.isNotBlank() && existingKeys.add(clean.lowercase())) {
                    repository.insertReferee(RefereeEntity(name = clean))
                    added++
                }
            }
            onComplete(added)
        }
    }

    // Export Entire Database state directly from Room into JSON (synchronous fallback)
    fun exportBackup(): String {
        return exportBackupJson(
            teams = teamsState.value,
            matches = matchesState.value,
            referees = refereesState.value,
            goalScorers = goalScorersState.value,
            currentWeek = currentWeekState.value,
            seasonName = _seasonNameState.value
        )
    }

    // Export Entire Database state directly from Room on IO dispatcher (guarantees 100% live DB snapshot)
    fun exportBackupAsync(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = withContext(Dispatchers.IO) {
                val dbTeams = repository.allTeams.first()
                val dbMatches = repository.allMatches.first()
                val dbRefs = repository.allReferees.first()
                val dbScorers = repository.allGoalScorers.first()
                exportBackupJson(
                    teams = dbTeams,
                    matches = dbMatches,
                    referees = dbRefs,
                    goalScorers = dbScorers,
                    currentWeek = _currentWeekState.value,
                    seasonName = _seasonNameState.value
                )
            }
            onReady(json)
        }
    }

    // Restore Entire Database state from JSON (preserving teams, referees & match referee links, scorers, results, stats, and viewing week)
    fun restoreBackup(json: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val parsedResult = withContext(Dispatchers.Default) {
                parseBackupJson(json)
            }
            if (parsedResult == null || parsedResult.teams.isEmpty()) {
                onComplete(false)
                return@launch
            }

            withContext(Dispatchers.IO) {
                // Wipe all 4 database tables cleanly
                repository.clearAllMatches()
                repository.clearAllTeams()
                repository.clearAllReferees()
                repository.clearAllGoalScorers()

                // 1. Insert restored teams & build canonical ID map
                repository.insertAllTeams(parsedResult.teams)
                val insertedTeams = repository.allTeams.first()
                val teamMap = insertedTeams.associate { it.name.lowercase().trim() to it.id }

                // 2. Insert referees & build name -> new DB ID map
                for (ref in parsedResult.referees) {
                    repository.insertReferee(RefereeEntity(name = ref.name))
                }
                val insertedRefs = repository.allReferees.first()
                val refNameToNewId = insertedRefs.associate { it.name.lowercase().trim() to it.id }

                // Legacy fallback map: old refereeId (if exported) -> referee name
                val oldRefIdToName = parsedResult.legacyRefereeIdToName

                // 3. Insert goal scorers
                if (parsedResult.goalScorers.isNotEmpty()) {
                    repository.insertAllGoalScorers(
                        parsedResult.goalScorers.map {
                            GoalScorerEntity(name = it.name, team = it.team, goals = it.goals)
                        }
                    )
                }

                // 4. Match Team ID & Referee ID alignment + Insert all matches
                val finalMatches = parsedResult.matches.mapIndexed { index, m ->
                    val homeId = teamMap[m.homeTeamName.lowercase().trim()] ?: 0
                    val awayId = teamMap[m.awayTeamName.lowercase().trim()] ?: 0

                    val explicitRefName = parsedResult.matchRefereeNames.getOrNull(index)
                    val resolvedRefName = explicitRefName
                        ?: m.refereeId?.let { oldRefIdToName[it] }
                    val newRefId = resolvedRefName?.let { refNameToNewId[it.lowercase().trim()] }

                    m.copy(
                        id = 0,
                        homeTeamId = homeId,
                        awayTeamId = awayId,
                        refereeId = newRefId
                    )
                }
                repository.insertAllMatches(finalMatches)

                // Restore active week if stored in backup, otherwise compute active week
                val restoredWeek = parsedResult.currentWeek ?: computeDefaultActiveWeek(finalMatches)
                _currentWeekState.value = restoredWeek.coerceIn(1, 38)
                parsedResult.seasonName?.let { updateSeasonName(it) }

                // Prevent init from ever overwriting restored data on future launches
                prefs.edit()
                    .putBoolean("season_2026_v3_seeded", true)
                    .putBoolean("season_2026_v4_fixtures_sync", true)
                    .apply()
            }

            onComplete(true)
        }
    }
}

fun computeDefaultSeasonWeek(matches: List<MatchEntity>): Int {
    if (matches.isEmpty()) return 1
    val maxPlayedWeek = matches
        .filter { it.hGoals != null || it.isAbandoned || it.isNoResult || it.isWalkover }
        .maxOfOrNull { it.week }
    if (maxPlayedWeek != null) {
        val weekMatches = matches.filter { it.week == maxPlayedWeek }
        val playedCount = weekMatches.count { it.hGoals != null || it.isAbandoned || it.isNoResult || it.isWalkover }
        val isEarlyInProgress = weekMatches.isNotEmpty() && playedCount < (weekMatches.size + 1) / 2
        return if (isEarlyInProgress) {
            maxPlayedWeek
        } else {
            (maxPlayedWeek + 1).coerceAtMost(38)
        }
    }
    return matches.filter { it.isAwaitingPlay }.minOfOrNull { it.week } ?: 1
}

fun computeDefaultShareWeek(
    matches: List<MatchEntity>,
    msgType: String,
    lastSharedWeek: Int?,
    currentViewingWeek: Int
): Int {
    if (lastSharedWeek != null && lastSharedWeek in 1..38) {
        return lastSharedWeek
    }
    if (matches.isEmpty()) return currentViewingWeek.coerceIn(1, 38)

    val maxPlayedWeek = matches
        .filter { it.hGoals != null || it.isAbandoned || it.isNoResult || it.isWalkover }
        .maxOfOrNull { it.week }

    if (msgType == "results") {
        return (maxPlayedWeek ?: currentViewingWeek).coerceIn(1, 38)
    }

    return computeDefaultSeasonWeek(matches).coerceIn(1, 38)
}

fun computeStandings(matches: List<MatchEntity>, teams: List<TeamEntity>): List<StandingRow> {
    val map = teams.associate { it.name to StandingRow(it.id, it.name, 0, 0, 0, 0, 0, 0, 0, 0) }.toMutableMap()

    matches.forEach { m ->
        if (m.countsForStandingsScoreline) {
            val h = map[m.homeTeamName] ?: StandingRow(m.homeTeamId, m.homeTeamName, 0, 0, 0, 0, 0, 0, 0, 0)
            val a = map[m.awayTeamName] ?: StandingRow(m.awayTeamId, m.awayTeamName, 0, 0, 0, 0, 0, 0, 0, 0)

            val hg = m.hGoals!!
            val ag = m.aGoals!!

            val hWon = hg > ag
            val aWon = ag > hg
            val draw = hg == ag

            map[m.homeTeamName] = h.copy(
                played = h.played + 1,
                won = h.won + if (hWon) 1 else 0,
                drawn = h.drawn + if (draw) 1 else 0,
                lost = h.lost + if (aWon) 1 else 0,
                goalsFor = h.goalsFor + hg,
                goalsAgainst = h.goalsAgainst + ag,
                goalDifference = h.goalDifference + (hg - ag),
                points = h.points + (if (hWon) 3 else if (draw) 1 else 0)
            )

            map[m.awayTeamName] = a.copy(
                played = a.played + 1,
                won = a.won + if (aWon) 1 else 0,
                drawn = a.drawn + if (draw) 1 else 0,
                lost = a.lost + if (hWon) 1 else 0,
                goalsFor = a.goalsFor + ag,
                goalsAgainst = a.goalsAgainst + hg,
                goalDifference = a.goalDifference + (ag - hg),
                points = a.points + (if (aWon) 3 else if (draw) 1 else 0)
            )
        } else if (m.isNoResult) {
            // Recorded as played without any result: +1 Played for both teams, 0 points, no replay
            val h = map[m.homeTeamName] ?: StandingRow(m.homeTeamId, m.homeTeamName, 0, 0, 0, 0, 0, 0, 0, 0)
            val a = map[m.awayTeamName] ?: StandingRow(m.awayTeamId, m.awayTeamName, 0, 0, 0, 0, 0, 0, 0, 0)
            map[m.homeTeamName] = h.copy(played = h.played + 1)
            map[m.awayTeamName] = a.copy(played = a.played + 1)
        }
    }

    return map.values.sortedWith(
        compareByDescending<StandingRow> { it.points }
            .thenByDescending { it.goalDifference }
            .thenByDescending { it.goalsFor }
            .thenBy { it.name.lowercase() }
    )
}

data class GamesInHandSummary(
    val postponed: List<MatchEntity>,
    val abandoned: List<MatchEntity>,
    val notPlayed: List<MatchEntity>,
    val allGamesInHand: List<MatchEntity>
)

/**
 * Returns Games in Hand (postponed, abandoned, and unplayed fixtures) from [throughWeek] and below,
 * excluding upcoming future fixtures with week > [throughWeek].
 */
fun computeGamesInHand(matches: List<MatchEntity>, throughWeek: Int): GamesInHandSummary {
    val eligible = matches
        .filter { it.week <= throughWeek }
        .sortedWith(compareBy({ it.week }, { it.dateStr }, { it.id }))
    val postponed = eligible.filter { it.isPostponed }
    val abandoned = eligible.filter { it.isAbandoned }
    val notPlayed = eligible.filter {
        !it.isPostponed && !it.isAbandoned && !it.isNoResult && !it.isWalkover && it.hGoals == null
    }
    val allGamesInHand = eligible.filter {
        it.isPostponed || it.isAbandoned || (!it.isNoResult && !it.isWalkover && it.hGoals == null)
    }
    return GamesInHandSummary(
        postponed = postponed,
        abandoned = abandoned,
        notPlayed = notPlayed,
        allGamesInHand = allGamesInHand
    )
}

// Global standalone RFC-compliant JSON serializer and parser for database backup export & restore
fun exportBackupJson(
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    referees: List<RefereeEntity>,
    goalScorers: List<GoalScorerEntity> = emptyList(),
    currentWeek: Int = 1,
    seasonName: String = DEFAULT_SEASON_NAME
): String {
    val refIdToName = referees.associate { it.id to it.name }

    val root = JSONObject()
    root.put("backupVersion", 2)
    root.put("exportedAt", System.currentTimeMillis())
    root.put("currentWeek", currentWeek)
    root.put("seasonName", normalizeSeasonName(seasonName))

    val tArr = JSONArray()
    teams.forEach { t ->
        tArr.put(JSONObject().apply {
            put("id", t.id)
            put("name", t.name)
            put("ground", t.ground)
        })
    }
    root.put("teams", tArr)

    val rArr = JSONArray()
    referees.forEach { r ->
        rArr.put(JSONObject().apply {
            put("id", r.id)
            put("name", r.name)
        })
    }
    root.put("referees", rArr)

    val sArr = JSONArray()
    goalScorers.forEach { s ->
        sArr.put(JSONObject().apply {
            put("id", s.id)
            put("name", s.name)
            put("team", s.team)
            put("goals", s.goals)
        })
    }
    root.put("goalScorers", sArr)

    val mArr = JSONArray()
    matches.forEach { m ->
        mArr.put(JSONObject().apply {
            put("week", m.week)
            put("dateStr", m.dateStr)
            put("homeTeamName", m.homeTeamName)
            put("awayTeamName", m.awayTeamName)
            put("venue", m.venue)
            put("refereeId", m.refereeId ?: JSONObject.NULL)
            put("refereeName", m.refereeId?.let { refIdToName[it] } ?: JSONObject.NULL)
            put("hGoals", m.hGoals ?: JSONObject.NULL)
            put("aGoals", m.aGoals ?: JSONObject.NULL)
            put("isAbandoned", m.isAbandoned)
            put("abandonedMinute", m.abandonedMinute ?: JSONObject.NULL)
            put("isPostponed", m.isPostponed)
            put("isNoResult", m.isNoResult)
            put("isWalkover", m.isWalkover)
            put("scorersRaw", m.scorersRaw)
            put("yellowsRaw", m.yellowsRaw)
            put("redsRaw", m.redsRaw)
            put("motm", m.motm)
        })
    }
    root.put("fixtures", mArr)

    return root.toString()
}

data class ParsedBackup(
    val teams: List<TeamEntity>,
    val referees: List<RefereeEntity>,
    val matches: List<MatchEntity>,
    val goalScorers: List<GoalScorerEntity>,
    val matchRefereeNames: List<String?> = emptyList(),
    val legacyRefereeIdToName: Map<Int, String> = emptyMap(),
    val currentWeek: Int? = null,
    val seasonName: String? = null
)

fun parseBackupJson(json: String): ParsedBackup? {
    return try {
        val root = JSONObject(json.trim())
        val teams = mutableListOf<TeamEntity>()
        val referees = mutableListOf<RefereeEntity>()
        val matches = mutableListOf<MatchEntity>()
        val scorers = mutableListOf<GoalScorerEntity>()
        val matchRefNames = mutableListOf<String?>()
        val legacyRefIdToName = mutableMapOf<Int, String>()

        val currentWeek = if (root.has("currentWeek") && !root.isNull("currentWeek")) {
            root.optInt("currentWeek", 0).takeIf { it in 1..38 }
        } else null
        val seasonName = if (root.has("seasonName") && !root.isNull("seasonName")) {
            root.optString("seasonName", "").trim().takeIf { it.isNotBlank() }
        } else null

        // 1. Teams
        val tArr = root.optJSONArray("teams") ?: JSONArray()
        for (i in 0 until tArr.length()) {
            val obj = tArr.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            val ground = obj.optString("ground", "").trim()
            if (name.isNotBlank()) {
                teams.add(TeamEntity(name = name, ground = ground))
            }
        }

        // 2. Referees
        val rArr = root.optJSONArray("referees") ?: JSONArray()
        for (i in 0 until rArr.length()) {
            val obj = rArr.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            if (name.isNotBlank()) {
                referees.add(RefereeEntity(name = name))
                val oldId = if (obj.has("id") && !obj.isNull("id")) obj.optInt("id", -1) else (i + 1)
                if (oldId > 0) {
                    legacyRefIdToName[oldId] = name
                }
            }
        }

        // 3. Goal Scorers
        val sArr = root.optJSONArray("goalScorers") ?: JSONArray()
        for (i in 0 until sArr.length()) {
            val obj = sArr.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            val team = obj.optString("team", "").trim()
            val goals = obj.optInt("goals", 0)
            if (name.isNotBlank()) {
                scorers.add(GoalScorerEntity(name = name, team = team, goals = goals))
            }
        }

        // 4. Fixtures / Matches
        val mArr = root.optJSONArray("fixtures") ?: JSONArray()
        for (i in 0 until mArr.length()) {
            val obj = mArr.optJSONObject(i) ?: continue
            val week = obj.optInt("week", 1)
            val dateStr = obj.optString("dateStr", "")
            val homeTeamName = obj.optString("homeTeamName", "")
            val awayTeamName = obj.optString("awayTeamName", "")
            val venue = obj.optString("venue", "")
            val refereeId = if (obj.has("refereeId") && !obj.isNull("refereeId")) obj.optInt("refereeId") else null
            val refName = if (obj.has("refereeName") && !obj.isNull("refereeName")) {
                obj.optString("refereeName", "").takeIf { it.isNotBlank() }
            } else null
            val hGoals = if (obj.has("hGoals") && !obj.isNull("hGoals")) obj.optInt("hGoals") else null
            val aGoals = if (obj.has("aGoals") && !obj.isNull("aGoals")) obj.optInt("aGoals") else null
            val abandoned = obj.optBoolean("isAbandoned", false)
            val abandonedMinute = if (obj.has("abandonedMinute") && !obj.isNull("abandonedMinute")) obj.optInt("abandonedMinute") else null
            val postponed = obj.optBoolean("isPostponed", false)
            val noResult = obj.optBoolean("isNoResult", false)
            val walkover = obj.optBoolean("isWalkover", false)
            val scorersRaw = obj.optString("scorersRaw", "")
            val yellowsRaw = obj.optString("yellowsRaw", "")
            val redsRaw = obj.optString("redsRaw", "")
            val motm = obj.optString("motm", "")

            matches.add(
                MatchEntity(
                    week = week,
                    dateStr = dateStr,
                    homeTeamId = 0,
                    awayTeamId = 0,
                    homeTeamName = homeTeamName,
                    awayTeamName = awayTeamName,
                    venue = venue,
                    refereeId = refereeId,
                    hGoals = hGoals,
                    aGoals = aGoals,
                    isAbandoned = abandoned,
                    abandonedMinute = abandonedMinute,
                    isPostponed = postponed,
                    isNoResult = noResult,
                    isWalkover = walkover,
                    scorersRaw = scorersRaw,
                    yellowsRaw = yellowsRaw,
                    redsRaw = redsRaw,
                    motm = motm
                )
            )
            matchRefNames.add(refName)
        }

        ParsedBackup(
            teams = teams,
            referees = referees,
            matches = matches,
            goalScorers = scorers,
            matchRefereeNames = matchRefNames,
            legacyRefereeIdToName = legacyRefIdToName,
            currentWeek = currentWeek,
            seasonName = seasonName
        )
    } catch (e: Exception) {
        null
    }
}
