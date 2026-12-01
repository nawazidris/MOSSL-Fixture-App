package com.example

import com.example.data.MatchConverters
import com.example.data.MatchEntity
import com.example.data.TeamEntity
import com.example.data.countsForStandingsScoreline
import com.example.data.hasLoggedOutcome
import com.example.data.isStandardResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SeasonArchiveSnapshot(
    val id: String,
    val seasonName: String,
    val archivedAtDate: String,
    val championName: String,
    val championPoints: Int,
    val runnerUpName: String,
    val runnerUpPoints: Int,
    val goldenBootName: String,
    val goldenBootTeam: String,
    val goldenBootGoals: Int,
    val playedMatchesCount: Int,
    val totalGoalsScored: Int,
    val standings: List<StandingRow>,
    val topScorers: List<ScorerStat>
)

data class ClubSplitRecord(
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int
) {
    val goalDifference: Int get() = goalsFor - goalsAgainst
}

data class ClubFormItem(
    val match: MatchEntity,
    val opponentName: String,
    val isHome: Boolean,
    val teamGoals: Int,
    val opponentGoals: Int,
    val resultChar: Char // 'W', 'D', 'L'
)

data class ClubProfileData(
    val teamName: String,
    val homeGround: String,
    val standing: StandingRow,
    val rank: Int,
    val lastFiveForm: List<ClubFormItem>,
    val homeRecord: ClubSplitRecord,
    val awayRecord: ClubSplitRecord,
    val clubScorers: List<ScorerStat>,
    val yellowCardsCount: Int,
    val redCardsCount: Int,
    val topCardedPlayers: List<Pair<String, String>>, // Player -> "2Y / 1R"
    val remainingFixtures: List<MatchEntity>
)

data class ClubGamesInHandDebt(
    val teamName: String,
    val currentPoints: Int,
    val totalInHand: Int,
    val postponedCount: Int,
    val abandonedCount: Int,
    val unplayedCount: Int,
    val maxPointsWithGamesInHand: Int
)

data class RescheduleConflictResult(
    val groundConflicts: List<MatchEntity>,
    val teamConflicts: List<MatchEntity>
) {
    val hasAnyConflict: Boolean get() = groundConflicts.isNotEmpty() || teamConflicts.isNotEmpty()
}

fun buildSeasonArchiveSnapshot(
    seasonName: String,
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    scorers: List<ScorerStat>,
    archivedAtDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
): SeasonArchiveSnapshot? {
    val playedMatches = matches.filter { it.hasLoggedOutcome }
    if (playedMatches.isEmpty()) return null

    val standings = computeStandings(matches, teams)
    val champion = standings.firstOrNull()
    val runnerUp = standings.getOrNull(1)
    val topScorer = scorers.firstOrNull()
    val totalGoals = matches
        .filter { it.countsForStandingsScoreline }
        .sumOf { (it.hGoals ?: 0) + (it.aGoals ?: 0) }

    return SeasonArchiveSnapshot(
        id = "${System.currentTimeMillis()}_${normalizeSeasonName(seasonName).hashCode()}",
        seasonName = normalizeSeasonName(seasonName),
        archivedAtDate = archivedAtDate,
        championName = champion?.name ?: "TBD",
        championPoints = champion?.points ?: 0,
        runnerUpName = runnerUp?.name ?: "TBD",
        runnerUpPoints = runnerUp?.points ?: 0,
        goldenBootName = topScorer?.name ?: "N/A",
        goldenBootTeam = topScorer?.team ?: "",
        goldenBootGoals = topScorer?.goals ?: 0,
        playedMatchesCount = playedMatches.size,
        totalGoalsScored = totalGoals,
        standings = standings,
        topScorers = scorers.take(10)
    )
}

private val archiveMoshi: Moshi by lazy {
    Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
}

private val archiveListAdapter by lazy {
    val type = Types.newParameterizedType(List::class.java, SeasonArchiveSnapshot::class.java)
    archiveMoshi.adapter<List<SeasonArchiveSnapshot>>(type)
}

fun serializeSeasonArchives(archives: List<SeasonArchiveSnapshot>): String {
    return archiveListAdapter.toJson(archives)
}

fun deserializeSeasonArchives(json: String?): List<SeasonArchiveSnapshot> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
        archiveListAdapter.fromJson(json) ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }
}

fun computeClubProfileData(
    standing: StandingRow,
    rank: Int,
    teams: List<TeamEntity>,
    matches: List<MatchEntity>,
    allScorers: List<ScorerStat>
): ClubProfileData {
    val teamName = standing.name
    val ground = teams.firstOrNull { it.name.equals(teamName, ignoreCase = true) }?.ground ?: "Home Ground"

    val teamMatches = matches
        .filter {
            it.homeTeamName.equals(teamName, ignoreCase = true) ||
                it.awayTeamName.equals(teamName, ignoreCase = true)
        }
        .sortedWith(compareBy({ it.week }, { it.dateStr }, { it.id }))

    val completedScoreMatches = teamMatches.filter { it.countsForStandingsScoreline }

    val formList = completedScoreMatches.takeLast(5).map { m ->
        val isHome = m.homeTeamName.equals(teamName, ignoreCase = true)
        val tg = if (isHome) (m.hGoals ?: 0) else (m.aGoals ?: 0)
        val og = if (isHome) (m.aGoals ?: 0) else (m.hGoals ?: 0)
        val opp = if (isHome) m.awayTeamName else m.homeTeamName
        val ch = when {
            tg > og -> 'W'
            tg == og -> 'D'
            else -> 'L'
        }
        ClubFormItem(
            match = m,
            opponentName = opp,
            isHome = isHome,
            teamGoals = tg,
            opponentGoals = og,
            resultChar = ch
        )
    }

    var hP = 0; var hW = 0; var hD = 0; var hL = 0; var hGF = 0; var hGA = 0; var hPts = 0
    var aP = 0; var aW = 0; var aD = 0; var aL = 0; var aGF = 0; var aGA = 0; var aPts = 0

    completedScoreMatches.forEach { m ->
        val isHome = m.homeTeamName.equals(teamName, ignoreCase = true)
        val tg = if (isHome) (m.hGoals ?: 0) else (m.aGoals ?: 0)
        val og = if (isHome) (m.aGoals ?: 0) else (m.hGoals ?: 0)
        val w = if (tg > og) 1 else 0
        val d = if (tg == og) 1 else 0
        val l = if (tg < og) 1 else 0
        val pts = if (tg > og) 3 else if (tg == og) 1 else 0
        if (isHome) {
            hP++; hW += w; hD += d; hL += l; hGF += tg; hGA += og; hPts += pts
        } else {
            aP++; aW += w; aD += d; aL += l; aGF += tg; aGA += og; aPts += pts
        }
    }

    val clubScorers = allScorers
        .filter { it.team.equals(teamName, ignoreCase = true) }
        .sortedByDescending { it.goals }

    var yellowCount = 0
    var redCount = 0
    val playerCards = mutableMapOf<String, Pair<Int, Int>>() // Name -> (yellows, reds)

    teamMatches.forEach { m ->
        if (m.isStandardResult || m.isAbandoned) {
            MatchConverters.stringToCards(m.yellowsRaw).forEach { c ->
                if (c.team.equals(teamName, ignoreCase = true)) {
                    yellowCount++
                    val prev = playerCards[c.name.trim()] ?: (0 to 0)
                    playerCards[c.name.trim()] = (prev.first + 1) to prev.second
                }
            }
            MatchConverters.stringToCards(m.redsRaw).forEach { c ->
                if (c.team.equals(teamName, ignoreCase = true)) {
                    redCount++
                    val prev = playerCards[c.name.trim()] ?: (0 to 0)
                    playerCards[c.name.trim()] = prev.first to (prev.second + 1)
                }
            }
        }
    }

    val topCarded = playerCards.entries
        .sortedByDescending { it.value.second * 3 + it.value.first }
        .take(5)
        .map { (player, counts) ->
            val label = buildString {
                if (counts.first > 0) append("${counts.first}Y")
                if (counts.first > 0 && counts.second > 0) append(" / ")
                if (counts.second > 0) append("${counts.second}R")
            }
            player to label
        }

    val remaining = teamMatches.filter {
        it.isPostponed || it.isAbandoned || (!it.hasLoggedOutcome)
    }

    return ClubProfileData(
        teamName = teamName,
        homeGround = ground,
        standing = standing,
        rank = rank,
        lastFiveForm = formList,
        homeRecord = ClubSplitRecord(hP, hW, hD, hL, hGF, hGA, hPts),
        awayRecord = ClubSplitRecord(aP, aW, aD, aL, aGF, aGA, aPts),
        clubScorers = clubScorers,
        yellowCardsCount = yellowCount,
        redCardsCount = redCount,
        topCardedPlayers = topCarded,
        remainingFixtures = remaining
    )
}

fun computeClubGamesInHandDebt(
    matches: List<MatchEntity>,
    standings: List<StandingRow>,
    throughWeek: Int
): List<ClubGamesInHandDebt> {
    val summary = computeGamesInHand(matches, throughWeek)
    val pointsByTeam = standings.associate { it.name.lowercase() to it.points }
    val displayNameByKey = standings.associate { it.name.lowercase() to it.name }.toMutableMap()

    val counts = mutableMapOf<String, Triple<Int, Int, Int>>() // key -> (postponed, abandoned, unplayed)

    fun addCount(teamName: String, type: Int) {
        val key = teamName.trim().lowercase()
        if (!displayNameByKey.containsKey(key)) displayNameByKey[key] = teamName
        val prev = counts[key] ?: Triple(0, 0, 0)
        counts[key] = when (type) {
            0 -> Triple(prev.first + 1, prev.second, prev.third)
            1 -> Triple(prev.first, prev.second + 1, prev.third)
            else -> Triple(prev.first, prev.second, prev.third + 1)
        }
    }

    summary.postponed.forEach { m ->
        addCount(m.homeTeamName, 0)
        addCount(m.awayTeamName, 0)
    }
    summary.abandoned.forEach { m ->
        addCount(m.homeTeamName, 1)
        addCount(m.awayTeamName, 1)
    }
    summary.notPlayed.forEach { m ->
        addCount(m.homeTeamName, 2)
        addCount(m.awayTeamName, 2)
    }

    return counts.entries.map { (key, triple) ->
        val total = triple.first + triple.second + triple.third
        val pts = pointsByTeam[key] ?: 0
        ClubGamesInHandDebt(
            teamName = displayNameByKey[key] ?: key,
            currentPoints = pts,
            totalInHand = total,
            postponedCount = triple.first,
            abandonedCount = triple.second,
            unplayedCount = triple.third,
            maxPointsWithGamesInHand = pts + (total * 3)
        )
    }.sortedWith(
        compareByDescending<ClubGamesInHandDebt> { it.totalInHand }
            .thenByDescending { it.maxPointsWithGamesInHand }
            .thenBy { it.teamName.lowercase() }
    )
}

fun findRescheduleConflicts(
    matches: List<MatchEntity>,
    targetMatch: MatchEntity,
    newDateStr: String
): RescheduleConflictResult {
    val trimmedDate = newDateStr.trim()
    if (trimmedDate.isBlank()) return RescheduleConflictResult(emptyList(), emptyList())

    val targetGround = normalizeGroundKey(targetMatch.venue)
    val sameDateMatches = matches.filter {
        it.id != targetMatch.id &&
            it.dateStr.trim() == trimmedDate &&
            !it.isPostponed
    }

    val groundConflicts = sameDateMatches.filter {
        targetGround.isNotBlank() && normalizeGroundKey(it.venue) == targetGround
    }

    val teamConflicts = sameDateMatches.filter {
        it.homeTeamName.equals(targetMatch.homeTeamName, ignoreCase = true) ||
            it.awayTeamName.equals(targetMatch.homeTeamName, ignoreCase = true) ||
            it.homeTeamName.equals(targetMatch.awayTeamName, ignoreCase = true) ||
            it.awayTeamName.equals(targetMatch.awayTeamName, ignoreCase = true)
    }

    return RescheduleConflictResult(
        groundConflicts = groundConflicts,
        teamConflicts = teamConflicts
    )
}
