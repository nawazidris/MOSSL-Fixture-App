package com.example

import com.example.data.MatchEntity
import com.example.data.TeamEntity
import com.example.data.TextImportParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StandingsLogicTest {

    @Test
    fun `abandoned matches record scoreline as-is and award points based on scoreline`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Prison Warriors", ground = "Vic High"),
            TeamEntity(id = 2, name = "FC Whispers", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Flesk FC", ground = "Teachers"),
            TeamEntity(id = 4, name = "ZRP Masvingo", ground = "ZRP")
        )
        val matches = listOf(
            // Standard win: Prison Warriors 2 - 1 FC Whispers
            MatchEntity(
                id = 1, week = 1, dateStr = "2026-04-11",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Prison Warriors", awayTeamName = "FC Whispers",
                venue = "Vic High", hGoals = 2, aGoals = 1
            ),
            // Abandoned win: Flesk FC 1 - 0 ZRP Masvingo (68') -> +3 pts Flesk, 0 pts ZRP
            MatchEntity(
                id = 2, week = 2, dateStr = "2026-04-18",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Flesk FC", awayTeamName = "ZRP Masvingo",
                venue = "Teachers", hGoals = 1, aGoals = 0,
                isAbandoned = true, abandonedMinute = 68
            ),
            // Abandoned draw: Prison Warriors 1 - 1 Flesk FC (55') -> +1 pt each
            MatchEntity(
                id = 3, week = 3, dateStr = "2026-04-25",
                homeTeamId = 1, awayTeamId = 3,
                homeTeamName = "Prison Warriors", awayTeamName = "Flesk FC",
                venue = "Vic High", hGoals = 1, aGoals = 1,
                isAbandoned = true, abandonedMinute = 55
            ),
            // Postponed: 0 played, 0 pts
            MatchEntity(
                id = 4, week = 4, dateStr = "2026-05-02",
                homeTeamId = 2, awayTeamId = 4,
                homeTeamName = "FC Whispers", awayTeamName = "ZRP Masvingo",
                venue = "Mucheke B Arena 1", isPostponed = true
            ),
            // No Result: +1 played, 0 pts
            MatchEntity(
                id = 5, week = 5, dateStr = "2026-05-09",
                homeTeamId = 2, awayTeamId = 4,
                homeTeamName = "FC Whispers", awayTeamName = "ZRP Masvingo",
                venue = "Mucheke B Arena 1", isNoResult = true
            )
        )

        val table = computeStandings(matches, teams).associateBy { it.name }

        val prison = table.getValue("Prison Warriors")
        assertEquals(2, prison.played)
        assertEquals(1, prison.won)
        assertEquals(1, prison.drawn)
        assertEquals(0, prison.lost)
        assertEquals(3, prison.goalsFor)
        assertEquals(2, prison.goalsAgainst)
        assertEquals(1, prison.goalDifference)
        assertEquals(4, prison.points)

        val flesk = table.getValue("Flesk FC")
        assertEquals(2, flesk.played)
        assertEquals(1, flesk.won)
        assertEquals(1, flesk.drawn)
        assertEquals(0, flesk.lost)
        assertEquals(2, flesk.goalsFor)
        assertEquals(1, flesk.goalsAgainst)
        assertEquals(1, flesk.goalDifference)
        assertEquals(4, flesk.points)

        val whispers = table.getValue("FC Whispers")
        assertEquals(2, whispers.played)
        assertEquals(0, whispers.won)
        assertEquals(0, whispers.drawn)
        assertEquals(1, whispers.lost)
        assertEquals(1, whispers.goalsFor)
        assertEquals(2, whispers.goalsAgainst)
        assertEquals(0, whispers.points)

        val zrp = table.getValue("ZRP Masvingo")
        assertEquals(2, zrp.played)
        assertEquals(0, zrp.won)
        assertEquals(0, zrp.drawn)
        assertEquals(1, zrp.lost)
        assertEquals(0, zrp.goalsFor)
        assertEquals(1, zrp.goalsAgainst)
        assertEquals(0, zrp.points)
    }

    @Test
    fun `walkover awards 3 points and 3 goals to non-defaulting team`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Flesk FC", ground = "Teachers"),
            TeamEntity(id = 2, name = "Steers FC", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Tango FC", ground = "Poly"),
            TeamEntity(id = 4, name = "Cotrad", ground = "Cotrad")
        )
        val matches = listOf(
            // Away team did not fulfil -> Home wins 3-0 by walkover
            MatchEntity(
                id = 1, week = 1, dateStr = "2026-04-11",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Flesk FC", awayTeamName = "Steers FC",
                venue = "Teachers", hGoals = 3, aGoals = 0,
                isWalkover = true
            ),
            // Home team did not fulfil -> Away wins 0-3 by walkover
            MatchEntity(
                id = 2, week = 1, dateStr = "2026-04-11",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Tango FC", awayTeamName = "Cotrad",
                venue = "Poly", hGoals = 0, aGoals = 3,
                isWalkover = true
            )
        )

        val table = computeStandings(matches, teams).associateBy { it.name }

        val flesk = table.getValue("Flesk FC")
        assertEquals(1, flesk.played)
        assertEquals(1, flesk.won)
        assertEquals(0, flesk.lost)
        assertEquals(3, flesk.goalsFor)
        assertEquals(0, flesk.goalsAgainst)
        assertEquals(3, flesk.goalDifference)
        assertEquals(3, flesk.points)

        val steers = table.getValue("Steers FC")
        assertEquals(1, steers.played)
        assertEquals(0, steers.won)
        assertEquals(1, steers.lost)
        assertEquals(0, steers.goalsFor)
        assertEquals(3, steers.goalsAgainst)
        assertEquals(-3, steers.goalDifference)
        assertEquals(0, steers.points)

        val cotrad = table.getValue("Cotrad")
        assertEquals(1, cotrad.played)
        assertEquals(1, cotrad.won)
        assertEquals(3, cotrad.goalsFor)
        assertEquals(0, cotrad.goalsAgainst)
        assertEquals(3, cotrad.goalDifference)
        assertEquals(3, cotrad.points)

        val tango = table.getValue("Tango FC")
        assertEquals(1, tango.played)
        assertEquals(0, tango.won)
        assertEquals(1, tango.lost)
        assertEquals(0, tango.goalsFor)
        assertEquals(3, tango.goalsAgainst)
        assertEquals(-3, tango.goalDifference)
        assertEquals(0, tango.points)
    }

    @Test
    fun `walkover share formatting attaches tag to defaulting team and shows 3 vs 0`() {
        val awayDefaultMatch = MatchEntity(
            id = 10, week = 6, dateStr = "2026-05-16",
            homeTeamId = 1, awayTeamId = 2,
            homeTeamName = "Flesk FC", awayTeamName = "Steers FC",
            venue = "Teachers", hGoals = 3, aGoals = 0,
            isWalkover = true
        )
        val homeDefaultMatch = MatchEntity(
            id = 11, week = 6, dateStr = "2026-05-16",
            homeTeamId = 3, awayTeamId = 4,
            homeTeamName = "Tango FC", awayTeamName = "Cotrad",
            venue = "Poly", hGoals = 0, aGoals = 3,
            isWalkover = true
        )

        assertEquals(
            "Flesk FC 3 vs Steers FC (Walkover) 0",
            formatWalkoverShareScoreline(awayDefaultMatch)
        )
        assertEquals(
            "Tango FC (Walkover) 0 vs Cotrad 3",
            formatWalkoverShareScoreline(homeDefaultMatch)
        )

        val quickShare = formatSingleFixtureShareMessage(awayDefaultMatch, refName = null)
        assertTrue(quickShare.contains("Flesk FC 3 vs Steers FC (Walkover) 0"))

        val detailedShare = formatDetailedMatchShareMessage(homeDefaultMatch, refName = "Mr Moyo")
        assertTrue(detailedShare.contains("RESULT (WALKOVER): Tango FC (Walkover) 0 vs Cotrad 3"))
    }

    @Test
    fun `text import parser parses walkover scorelines`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Flesk FC", ground = "Teachers"),
            TeamEntity(id = 2, name = "Steers FC", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Tango FC", ground = "Poly"),
            TeamEntity(id = 4, name = "Cotrad", ground = "Cotrad")
        )
        val matches = listOf(
            MatchEntity(
                id = 1, week = 4, dateStr = "2026-05-02",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Flesk FC", awayTeamName = "Steers FC",
                venue = "Teachers"
            ),
            MatchEntity(
                id = 2, week = 4, dateStr = "2026-05-02",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Tango FC", awayTeamName = "Cotrad",
                venue = "Poly"
            )
        )

        val raw = """
            WK 4 Results
            *1.Flesk FC 3 vs Steers FC (Walkover) 0*
            *2.Tango FC (Walkover) 0 vs Cotrad 3*
        """.trimIndent()

        val preview = TextImportParser.parseMatchResultsText(
            rawText = raw,
            teams = teams,
            matches = matches,
            defaultWeek = 4,
            autoDetectWeek = true
        )

        assertEquals(0, preview.warnings.size)
        assertEquals(2, preview.updates.size)

        val u1 = preview.updates[0]
        assertTrue(u1.isWalkover)
        assertEquals(3, u1.hGoals)
        assertEquals(0, u1.aGoals)

        val u2 = preview.updates[1]
        assertTrue(u2.isWalkover)
        assertEquals(0, u2.hGoals)
        assertEquals(3, u2.aGoals)
    }

    @Test
    fun `games in hand checks active week and below and excludes upcoming fixtures`() {
        val matches = listOf(
            // Week 30: Completed standard match -> excluded
            MatchEntity(
                id = 1, week = 30, dateStr = "2026-10-31",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Flesk FC", awayTeamName = "Steers FC",
                venue = "Teachers", hGoals = 2, aGoals = 1
            ),
            // Week 32: Postponed -> included
            MatchEntity(
                id = 2, week = 32, dateStr = "2026-11-14",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Tango FC", awayTeamName = "Cotrad",
                venue = "Poly", isPostponed = true
            ),
            // Week 34: Abandoned -> included
            MatchEntity(
                id = 3, week = 34, dateStr = "2026-11-28",
                homeTeamId = 1, awayTeamId = 3,
                homeTeamName = "Flesk FC", awayTeamName = "Tango FC",
                venue = "Teachers", hGoals = 1, aGoals = 0,
                isAbandoned = true, abandonedMinute = 70
            ),
            // Week 35: Not played yet -> included when on week 35
            MatchEntity(
                id = 4, week = 35, dateStr = "2026-12-05",
                homeTeamId = 2, awayTeamId = 4,
                homeTeamName = "Steers FC", awayTeamName = "Cotrad",
                venue = "Mucheke B Arena 1"
            ),
            // Week 35: Walkover -> excluded (completed)
            MatchEntity(
                id = 5, week = 35, dateStr = "2026-12-05",
                homeTeamId = 5, awayTeamId = 6,
                homeTeamName = "GZU FC", awayTeamName = "ZRP Masvingo",
                venue = "Mucheke", hGoals = 3, aGoals = 0, isWalkover = true
            ),
            // Week 35: No Result -> excluded (completed)
            MatchEntity(
                id = 6, week = 35, dateStr = "2026-12-05",
                homeTeamId = 7, awayTeamId = 8,
                homeTeamName = "Vic High", awayTeamName = "Rujeko",
                venue = "Vic High", isNoResult = true
            ),
            // Week 36 & 37: Upcoming fixtures -> MUST be excluded when checking week 35
            MatchEntity(
                id = 7, week = 36, dateStr = "2026-12-12",
                homeTeamId = 1, awayTeamId = 4,
                homeTeamName = "Flesk FC", awayTeamName = "Cotrad",
                venue = "Teachers"
            ),
            MatchEntity(
                id = 8, week = 37, dateStr = "2026-12-19",
                homeTeamId = 2, awayTeamId = 3,
                homeTeamName = "Steers FC", awayTeamName = "Tango FC",
                venue = "Mucheke B Arena 1", isPostponed = true
            )
        )

        val summary = computeGamesInHand(matches, throughWeek = 35)

        assertEquals(listOf(2), summary.postponed.map { it.id })
        assertEquals(listOf(3), summary.abandoned.map { it.id })
        assertEquals(listOf(4), summary.notPlayed.map { it.id })
        assertEquals(listOf(2, 3, 4), summary.allGamesInHand.map { it.id })
    }

    @Test
    fun `season archive snapshot builds champion golden boot and round-trips json`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Prison Warriors", ground = "Vic High"),
            TeamEntity(id = 2, name = "FC Whispers", ground = "Mucheke B Arena 1")
        )
        val matches = listOf(
            MatchEntity(
                id = 1, week = 1, dateStr = "2026-04-11",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Prison Warriors", awayTeamName = "FC Whispers",
                venue = "Vic High", hGoals = 3, aGoals = 1
            )
        )
        val scorers = listOf(
            ScorerStat(name = "T. Moyo", team = "Prison Warriors", goals = 2)
        )

        val snapshot = buildSeasonArchiveSnapshot(
            seasonName = "2026 Season",
            teams = teams,
            matches = matches,
            scorers = scorers,
            archivedAtDate = "2026-11-30"
        )!!

        assertEquals("2026 Season", snapshot.seasonName)
        assertEquals("Prison Warriors", snapshot.championName)
        assertEquals(3, snapshot.championPoints)
        assertEquals("FC Whispers", snapshot.runnerUpName)
        assertEquals("T. Moyo", snapshot.goldenBootName)
        assertEquals(2, snapshot.goldenBootGoals)
        assertEquals(1, snapshot.playedMatchesCount)
        assertEquals(4, snapshot.totalGoalsScored)

        val json = serializeSeasonArchives(listOf(snapshot))
        val restored = deserializeSeasonArchives(json)
        assertEquals(1, restored.size)
        assertEquals(snapshot.id, restored[0].id)
        assertEquals(snapshot.championName, restored[0].championName)
        assertEquals(snapshot.standings.size, restored[0].standings.size)
        assertEquals(snapshot.topScorers.size, restored[0].topScorers.size)
    }

    @Test
    fun `club profile computes last 5 form, home vs away splits, and remaining fixtures`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Prison Warriors", ground = "Vic High"),
            TeamEntity(id = 2, name = "FC Whispers", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Flesk FC", ground = "Teachers")
        )
        val matches = listOf(
            MatchEntity(
                id = 1, week = 1, dateStr = "2026-04-11",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Prison Warriors", awayTeamName = "FC Whispers",
                venue = "Vic High", hGoals = 2, aGoals = 0,
                yellowsRaw = "J. Dube,Prison Warriors"
            ),
            MatchEntity(
                id = 2, week = 2, dateStr = "2026-04-18",
                homeTeamId = 3, awayTeamId = 1,
                homeTeamName = "Flesk FC", awayTeamName = "Prison Warriors",
                venue = "Teachers", hGoals = 1, aGoals = 1,
                redsRaw = "K. Shumba,Prison Warriors"
            ),
            MatchEntity(
                id = 3, week = 3, dateStr = "2026-04-25",
                homeTeamId = 1, awayTeamId = 3,
                homeTeamName = "Prison Warriors", awayTeamName = "Flesk FC",
                venue = "Vic High", isPostponed = true
            )
        )
        val standings = computeStandings(matches, teams)
        val prisonRow = standings.first { it.name == "Prison Warriors" }
        val profile = computeClubProfileData(
            standing = prisonRow,
            rank = 1,
            teams = teams,
            matches = matches,
            allScorers = listOf(ScorerStat("J. Dube", "Prison Warriors", 2))
        )

        assertEquals("Vic High", profile.homeGround)
        assertEquals(listOf('W', 'D'), profile.lastFiveForm.map { it.resultChar })
        assertEquals(1, profile.homeRecord.played)
        assertEquals(3, profile.homeRecord.points)
        assertEquals(1, profile.awayRecord.played)
        assertEquals(1, profile.awayRecord.points)
        assertEquals(1, profile.yellowCardsCount)
        assertEquals(1, profile.redCardsCount)
        assertEquals(1, profile.remainingFixtures.size)
        assertEquals(1, profile.clubScorers.size)
    }

    @Test
    fun `club games in hand debt and reschedule conflict detection work accurately`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Flesk FC", ground = "Teachers"),
            TeamEntity(id = 2, name = "Steers FC", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Tango FC", ground = "Poly"),
            TeamEntity(id = 4, name = "Cotrad", ground = "Teachers") // shares Teachers ground
        )
        val postponedMatch = MatchEntity(
            id = 10, week = 2, dateStr = "2026-04-18",
            homeTeamId = 1, awayTeamId = 2,
            homeTeamName = "Flesk FC", awayTeamName = "Steers FC",
            venue = "Teachers", isPostponed = true
        )
        val sameGroundScheduled = MatchEntity(
            id = 11, week = 3, dateStr = "2026-04-25",
            homeTeamId = 4, awayTeamId = 3,
            homeTeamName = "Cotrad", awayTeamName = "Tango FC",
            venue = "Teachers"
        )
        val completedMatch = MatchEntity(
            id = 12, week = 1, dateStr = "2026-04-11",
            homeTeamId = 1, awayTeamId = 3,
            homeTeamName = "Flesk FC", awayTeamName = "Tango FC",
            venue = "Teachers", hGoals = 2, aGoals = 0
        )
        val allMatches = listOf(postponedMatch, sameGroundScheduled, completedMatch)
        val standings = computeStandings(allMatches, teams)

        val debts = computeClubGamesInHandDebt(allMatches, standings, throughWeek = 3)
        val fleskDebt = debts.first { it.teamName == "Flesk FC" }
        assertEquals(1, fleskDebt.totalInHand)
        assertEquals(1, fleskDebt.postponedCount)
        assertEquals(3, fleskDebt.currentPoints)
        assertEquals(6, fleskDebt.maxPointsWithGamesInHand)

        val conflictOnApr25 = findRescheduleConflicts(allMatches, postponedMatch, "2026-04-25")
        assertTrue(conflictOnApr25.hasAnyConflict)
        assertEquals(listOf(11), conflictOnApr25.groundConflicts.map { it.id })
        assertTrue(conflictOnApr25.teamConflicts.isEmpty())

        val clearOnMay02 = findRescheduleConflicts(allMatches, postponedMatch, "2026-05-02")
        assertTrue(!clearOnMay02.hasAnyConflict)
    }
}
