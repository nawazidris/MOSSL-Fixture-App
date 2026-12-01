package com.example

import com.example.data.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupAndTextImportTest {

    @Test
    fun `exportBackupJson and parseBackupJson preserve all tables, referee links, stats, and special chars`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Prison Warriors", ground = "Vic High \"Main\" Ground"),
            TeamEntity(id = 2, name = "FC Whispers", ground = "Mucheke B Arena 1")
        )
        val referees = listOf(
            RefereeEntity(id = 7, name = "Mr Nyahunda"),
            RefereeEntity(id = 12, name = "Mr Kante")
        )
        val scorers = listOf(
            GoalScorerEntity(id = 3, name = "Tatenda Moyo", team = "Flesk FC", goals = 14)
        )
        val matches = listOf(
            MatchEntity(
                id = 101,
                week = 24,
                dateStr = "2026-09-19",
                homeTeamId = 1,
                awayTeamId = 2,
                homeTeamName = "Prison Warriors",
                awayTeamName = "FC Whispers",
                venue = "Vic High \"Main\" Ground",
                refereeId = 12,
                hGoals = 3,
                aGoals = 1,
                isAbandoned = false,
                scorersRaw = "Moyo,Prison Warriors,14;Banda,FC Whispers,65",
                yellowsRaw = "Sithole,Prison Warriors",
                redsRaw = "Chikwanda,FC Whispers",
                motm = "Moyo (Prison Warriors)"
            ),
            MatchEntity(
                id = 102,
                week = 25,
                dateStr = "2026-09-26",
                homeTeamId = 2,
                awayTeamId = 1,
                homeTeamName = "FC Whispers",
                awayTeamName = "Prison Warriors",
                venue = "Mucheke B Arena 1",
                refereeId = null,
                hGoals = null,
                aGoals = null,
                isAbandoned = false
            )
        )

        val json = exportBackupJson(
            teams = teams,
            matches = matches,
            referees = referees,
            goalScorers = scorers,
            currentWeek = 24,
            seasonName = "MOSSL 2027"
        )
        val parsed = parseBackupJson(json)

        assertNotNull(parsed)
        parsed!!
        assertEquals(24, parsed.currentWeek)
        assertEquals("MOSSL 2027", parsed.seasonName)
        assertEquals(2, parsed.teams.size)
        assertEquals("Vic High \"Main\" Ground", parsed.teams[0].ground)
        assertEquals(2, parsed.referees.size)
        assertEquals(1, parsed.goalScorers.size)
        assertEquals(14, parsed.goalScorers[0].goals)
        assertEquals(2, parsed.matches.size)
        assertEquals("Mr Kante", parsed.matchRefereeNames[0])
        assertNull(parsed.matchRefereeNames[1])
        assertEquals(3, parsed.matches[0].hGoals)
        assertEquals(1, parsed.matches[0].aGoals)
        assertEquals("Moyo,Prison Warriors,14;Banda,FC Whispers,65", parsed.matches[0].scorersRaw)
        assertEquals("Sithole,Prison Warriors", parsed.matches[0].yellowsRaw)
        assertEquals("Chikwanda,FC Whispers", parsed.matches[0].redsRaw)
        assertEquals("Moyo (Prison Warriors)", parsed.matches[0].motm)
        assertNull(parsed.matches[1].hGoals)
    }

    @Test
    fun `parseMatchResultsText handles WhatsApp results, inline scorers, referees, and DPC clear`() {
        val teams = PreloadedSeasonData.defaultTeams
        val matches = listOf(
            MatchEntity(id = 1, week = 24, dateStr = "2026-09-19", homeTeamId = 1, awayTeamId = 2, homeTeamName = "Prison Warriors", awayTeamName = "Safeguard Stars", venue = "Vic High"),
            MatchEntity(id = 2, week = 24, dateStr = "2026-09-19", homeTeamId = 3, awayTeamId = 4, homeTeamName = "Flesk FC", awayTeamName = "ZRP Masvingo", venue = "Teachers"),
            MatchEntity(id = 3, week = 24, dateStr = "2026-09-19", homeTeamId = 5, awayTeamId = 6, homeTeamName = "Steers FC", awayTeamName = "Cotrad", venue = "Pangolin", hGoals = 2, aGoals = 0)
        )

        val text = """
            *WK 24 Results ~19/09/26*
            *1.Prison Warriors 2 vs Safeguard Stars 1 ~🏟️ Vic High*
            *Ref. ~ 🟨 Mr Nyahunda*
            Goals: Moyo 18', Chikwanda (Safeguard) 74'
            Flesk FC 0 - 3 ZRP Masvingo
            Steers FC vs Cotrad (DPC)
        """.trimIndent()

        val preview = TextImportParser.parseMatchResultsText(
            rawText = text,
            teams = teams,
            matches = matches,
            defaultWeek = 20,
            autoDetectWeek = true
        )

        assertTrue(preview.warnings.isEmpty())
        assertEquals(3, preview.updates.size)

        val u1 = preview.updates[0]
        assertEquals(1, u1.matchId)
        assertEquals(24, u1.week)
        assertEquals(2, u1.hGoals)
        assertEquals(1, u1.aGoals)
        assertEquals("Mr Nyahunda", u1.refereeName)
        assertEquals(2, u1.scorers.size)
        assertEquals("Safeguard Stars", u1.scorers[1].team)

        val u2 = preview.updates[1]
        assertEquals(0, u2.hGoals)
        assertEquals(3, u2.aGoals)

        val u3 = preview.updates[2]
        assertTrue(u3.isClearScore)
        assertNull(u3.hGoals)
        assertNull(u3.aGoals)
    }

    @Test
    fun `parseTopScorersText handles grouped WhatsApp and delimited formats`() {
        val teams = PreloadedSeasonData.defaultTeams
        val text = """
            *⚽ 15 GOALS*
            • Tatenda Moyo — Flesk FC
            Brian Chikwanda - Tango - 11
            John Sithole (Prison) 9 goals
        """.trimIndent()

        val preview = TextImportParser.parseTopScorersText(text, teams)
        assertTrue(preview.warnings.isEmpty())
        assertEquals(3, preview.updates.size)
        assertEquals("Tatenda Moyo", preview.updates[0].playerName)
        assertEquals("Flesk FC", preview.updates[0].teamName)
        assertEquals(15, preview.updates[0].goals)
        assertEquals("Tango FC", preview.updates[1].teamName)
        assertEquals(11, preview.updates[1].goals)
        assertEquals("Prison Warriors", preview.updates[2].teamName)
        assertEquals(9, preview.updates[2].goals)
    }

    @Test
    fun `parseRefereesText extracts unique official names`() {
        val text = """
            1. Mr Nyahunda
            Ref. ~ 🟨 Mr Kante
            • Mr Nyahunda
            Mr Mudariki
        """.trimIndent()

        val preview = TextImportParser.parseRefereesText(text)
        assertTrue(preview.warnings.isEmpty())
        assertEquals(listOf("Mr Nyahunda", "Mr Kante", "Mr Mudariki"), preview.names)
    }

    @Test
    fun `preloaded season data has complete 38-week double round-robin schedule and official results`() {
        val matches = PreloadedSeasonData.allSeasonMatches
        assertEquals(380, matches.size)

        val expectedTeams = PreloadedSeasonData.defaultTeams.map { it.name }.toSet()
        assertEquals(20, expectedTeams.size)

        // Every week 1..38 has 10 matches with all 20 teams playing once
        for (week in 1..38) {
            val weekMatches = matches.filter { it.week == week }
            assertEquals("Week $week should have 10 matches", 10, weekMatches.size)
            val teamsInWeek = weekMatches.flatMap { listOf(it.homeTeamName, it.awayTeamName) }.toSet()
            assertEquals("Week $week should have 20 distinct teams", expectedTeams, teamsInWeek)
        }

        // Every ordered pair (home, away) for distinct teams appears exactly once
        val directedPairs = matches.map { it.homeTeamName to it.awayTeamName }.toSet()
        assertEquals(380, directedPairs.size)

        // Check Weeks 22..33 results and the 5 unplayed fixtures in Weeks 24, 27, 29, 32, 33
        fun findMatch(week: Int, home: String, away: String) =
            matches.firstOrNull { it.week == week && it.homeTeamName == home && it.awayTeamName == away }

        assertEquals(1 to 0, findMatch(22, "Sparklions", "Prison Warriors")?.let { it.hGoals to it.aGoals })
        assertEquals(1 to 3, findMatch(23, "Steers FC", "Prison Warriors")?.let { it.hGoals to it.aGoals })
        assertEquals(7 to 1, findMatch(23, "GZU FC", "FC Whispers")?.let { it.hGoals to it.aGoals })
        assertEquals(2 to 8, findMatch(24, "FC Whispers", "ZRP Masvingo")?.let { it.hGoals to it.aGoals })
        assertNull(findMatch(24, "Thorglot All Stars", "Motor Sales FC")?.hGoals)
        assertEquals(5 to 2, findMatch(25, "Tango FC", "FC Whispers")?.let { it.hGoals to it.aGoals })
        assertEquals(8 to 0, findMatch(26, "Flesk FC", "GZU FC")?.let { it.hGoals to it.aGoals })
        assertNull(findMatch(27, "Exor Stars", "Flesk FC")?.hGoals)
        assertEquals(0 to 8, findMatch(28, "Tango FC", "Mutimurefu")?.let { it.hGoals to it.aGoals })
        assertEquals(8 to 0, findMatch(29, "Steers FC", "FC Duchima")?.let { it.hGoals to it.aGoals })
        assertNull(findMatch(29, "Light Of God", "Mutimurefu")?.hGoals)
        assertEquals(1 to 10, findMatch(30, "FC Duchima", "Flesk FC")?.let { it.hGoals to it.aGoals })
        assertEquals(0 to 1, findMatch(31, "Flesk FC", "Tango FC")?.let { it.hGoals to it.aGoals })
        assertNull(findMatch(32, "Cotrad", "Flesk FC")?.hGoals)
        assertEquals(0 to 7, findMatch(33, "GZU FC", "ZRP Masvingo")?.let { it.hGoals to it.aGoals })
        assertNull(findMatch(33, "FC Whispers", "Morefire FC")?.hGoals)

        // Weeks 34..38 should all be unplayed upcoming fixtures
        val upcoming34To38 = matches.filter { it.week in 34..38 }
        assertEquals(50, upcoming34To38.size)
        assertTrue(upcoming34To38.all { it.hGoals == null && it.aGoals == null })
        assertNotNull(findMatch(34, "Exor Stars", "Prison Warriors"))
        assertNotNull(findMatch(35, "Morefire FC", "Prison Warriors"))
        assertNotNull(findMatch(36, "Prison Warriors", "Mugodhi FC"))
        assertNotNull(findMatch(37, "Prison Warriors", "Flesk FC"))
        assertNotNull(findMatch(38, "Sparklions", "Flesk FC"))
    }

    @Test
    fun `computeStandings handles standard, abandoned with minute, postponed, and no-result matches`() {
        val teams = listOf(
            TeamEntity(id = 1, name = "Prison Warriors", ground = "Vic High"),
            TeamEntity(id = 2, name = "FC Whispers", ground = "Mucheke B Arena 1"),
            TeamEntity(id = 3, name = "Flesk FC", ground = "Teachers"),
            TeamEntity(id = 4, name = "ZRP Masvingo", ground = "ZRP")
        )
        val matches = listOf(
            // Standard match: Prison Warriors win 2-1 (+1 played, +3 pts)
            MatchEntity(
                id = 1, week = 1, dateStr = "2026-04-11",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Prison Warriors", awayTeamName = "FC Whispers",
                venue = "Vic High", hGoals = 2, aGoals = 1
            ),
            // Abandoned match with 1-0 scoreline & minute: scoreline stands, Flesk gets +3 pts, +1 played
            MatchEntity(
                id = 2, week = 2, dateStr = "2026-04-18",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Flesk FC", awayTeamName = "ZRP Masvingo",
                venue = "Teachers", hGoals = 1, aGoals = 0,
                isAbandoned = true, abandonedMinute = 68
            ),
            // Abandoned draw match (1-1 at 55'): +1 played and +1 pt each
            MatchEntity(
                id = 5, week = 5, dateStr = "2026-05-09",
                homeTeamId = 1, awayTeamId = 3,
                homeTeamName = "Prison Warriors", awayTeamName = "Flesk FC",
                venue = "Vic High", hGoals = 1, aGoals = 1,
                isAbandoned = true, abandonedMinute = 55
            ),
            // Postponed match: 0 played, 0 pts for both
            MatchEntity(
                id = 3, week = 3, dateStr = "2026-04-25",
                homeTeamId = 1, awayTeamId = 3,
                homeTeamName = "Prison Warriors", awayTeamName = "Flesk FC",
                venue = "Vic High", isPostponed = true
            ),
            // No Result (played without result / not fulfilled): +1 played for both, 0 pts, 0 goals
            MatchEntity(
                id = 4, week = 4, dateStr = "2026-05-02",
                homeTeamId = 2, awayTeamId = 4,
                homeTeamName = "FC Whispers", awayTeamName = "ZRP Masvingo",
                venue = "Mucheke B Arena 1", isNoResult = true
            )
        )

        val table = computeStandings(matches, teams).associateBy { it.name }

        val prison = table.getValue("Prison Warriors")
        assertEquals(2, prison.played) // 2-1 win + 1-1 abandoned draw
        assertEquals(1, prison.won)
        assertEquals(1, prison.drawn)
        assertEquals(4, prison.points)
        assertEquals(3, prison.goalsFor)
        assertEquals(2, prison.goalsAgainst)

        val whispers = table.getValue("FC Whispers")
        assertEquals(2, whispers.played) // 1 loss + 1 no-result
        assertEquals(0, whispers.won)
        assertEquals(0, whispers.drawn)
        assertEquals(1, whispers.lost)
        assertEquals(0, whispers.points)
        assertEquals(1, whispers.goalsFor)
        assertEquals(2, whispers.goalsAgainst)

        val flesk = table.getValue("Flesk FC")
        assertEquals(2, flesk.played) // 1-0 abandoned win + 1-1 abandoned draw
        assertEquals(1, flesk.won)
        assertEquals(1, flesk.drawn)
        assertEquals(4, flesk.points)
        assertEquals(2, flesk.goalsFor)
        assertEquals(1, flesk.goalsAgainst)

        val zrp = table.getValue("ZRP Masvingo")
        assertEquals(2, zrp.played) // 0-1 abandoned loss + 1 no-result
        assertEquals(0, zrp.won)
        assertEquals(0, zrp.drawn)
        assertEquals(1, zrp.lost)
        assertEquals(0, zrp.points)
        assertEquals(0, zrp.goalsFor)
        assertEquals(1, zrp.goalsAgainst)
    }

    @Test
    fun `backup JSON and text parser preserve abandoned minute, postponed, and no-result flags`() {
        val teams = PreloadedSeasonData.defaultTeams
        val matches = listOf(
            MatchEntity(
                id = 10, week = 33, dateStr = "2026-11-21",
                homeTeamId = 1, awayTeamId = 2,
                homeTeamName = "Prison Warriors", awayTeamName = "Safeguard Stars",
                venue = "Vic High", hGoals = 2, aGoals = 1,
                isAbandoned = true, abandonedMinute = 74
            ),
            MatchEntity(
                id = 11, week = 33, dateStr = "2026-11-21",
                homeTeamId = 3, awayTeamId = 4,
                homeTeamName = "Flesk FC", awayTeamName = "ZRP Masvingo",
                venue = "Teachers", isPostponed = true
            ),
            MatchEntity(
                id = 12, week = 33, dateStr = "2026-11-21",
                homeTeamId = 5, awayTeamId = 6,
                homeTeamName = "Steers FC", awayTeamName = "Cotrad",
                venue = "Pangolin", isNoResult = true
            )
        )

        val json = exportBackupJson(teams = teams, matches = matches, referees = emptyList(), currentWeek = 33)
        val restored = parseBackupJson(json)
        assertNotNull(restored)
        restored!!
        assertEquals(3, restored.matches.size)
        assertTrue(restored.matches[0].isAbandoned)
        assertEquals(74, restored.matches[0].abandonedMinute)
        assertEquals(2, restored.matches[0].hGoals)
        assertEquals(1, restored.matches[0].aGoals)
        assertTrue(restored.matches[1].isPostponed)
        assertNull(restored.matches[1].hGoals)
        assertTrue(restored.matches[2].isNoResult)
        assertNull(restored.matches[2].hGoals)

        val importText = """
            WK 33 Results
            Prison Warriors 2 vs Safeguard Stars 1 (Abandoned 74')
            Flesk FC vs ZRP Masvingo (Postponed)
            Steers FC vs Cotrad (No Result)
        """.trimIndent()
        val preview = TextImportParser.parseMatchResultsText(
            rawText = importText,
            teams = teams,
            matches = matches.map { it.copy(hGoals = null, aGoals = null, isAbandoned = false, abandonedMinute = null, isPostponed = false, isNoResult = false) },
            defaultWeek = 33,
            autoDetectWeek = true
        )
        assertTrue(preview.warnings.isEmpty())
        assertEquals(3, preview.updates.size)
        assertTrue(preview.updates[0].isAbandoned)
        assertEquals(74, preview.updates[0].abandonedMinute)
        assertEquals(2, preview.updates[0].hGoals)
        assertEquals(1, preview.updates[0].aGoals)
        assertTrue(preview.updates[1].isPostponed)
        assertTrue(preview.updates[2].isNoResult)
    }

    @Test
    fun `formatStandingsShareMessage includes full P W D L GD PTS and single fixture share excludes referees by default`() {
        val rows = listOf(
            StandingRow(
                teamId = 1,
                name = "Flesk FC",
                played = 33,
                won = 24,
                drawn = 4,
                lost = 5,
                goalsFor = 68,
                goalsAgainst = 23,
                goalDifference = 45,
                points = 76
            )
        )
        val tableText = formatStandingsShareMessage(rows, currentWeek = 33)
        assertTrue(tableText.contains("*POS. TEAM | P | W | D | L | GD | PTS*"))
        assertTrue(tableText.contains("🟢 1. Flesk FC | 33 | 24 | 4 | 5 | +45 | *76*"))

        val match = MatchEntity(
            id = 55,
            week = 34,
            dateStr = "2026-11-28",
            homeTeamId = 1,
            awayTeamId = 2,
            homeTeamName = "Exor Stars",
            awayTeamName = "Prison Warriors",
            venue = "Exor Ground"
        )
        val defaultShare = formatSingleFixtureShareMessage(match, "Mr Nyahunda")
        assertFalse(defaultShare.contains("Ref."))
        val withRefShare = formatSingleFixtureShareMessage(match, "Mr Nyahunda", includeReferee = true)
        assertTrue(withRefShare.contains("Ref. ~ 🟨 Mr Nyahunda"))
    }

    @Test
    fun `computeDefaultShareWeek uses last shared week or active season week around fixtures`() {
        val baseMatches = (1..38).flatMap { wk ->
            (1..10).map { idx ->
                MatchEntity(
                    id = wk * 100 + idx,
                    week = wk,
                    dateStr = "2026-10-03",
                    homeTeamId = 1,
                    awayTeamId = 2,
                    homeTeamName = "Team A",
                    awayTeamName = "Team B",
                    venue = "Ground",
                    hGoals = if (wk <= 33) 1 else null,
                    aGoals = if (wk <= 33) 0 else null
                )
            }
        }

        // Weeks 1..33 played, no lastSharedWeek -> fixture defaults to Week 34, results to Week 33
        assertEquals(34, computeDefaultSeasonWeek(baseMatches))
        assertEquals(34, computeDefaultShareWeek(baseMatches, "fixture", lastSharedWeek = null, currentViewingWeek = 10))
        assertEquals(33, computeDefaultShareWeek(baseMatches, "results", lastSharedWeek = null, currentViewingWeek = 10))

        // Week 34 being played (3/10 played) -> both fixture & results stay on Week 34
        val wk34InProgress = baseMatches.map { m ->
            if (m.week == 34 && m.id % 100 <= 3) m.copy(hGoals = 2, aGoals = 1) else m
        }
        assertEquals(34, computeDefaultSeasonWeek(wk34InProgress))
        assertEquals(34, computeDefaultShareWeek(wk34InProgress, "fixture", lastSharedWeek = null, currentViewingWeek = 5))
        assertEquals(34, computeDefaultShareWeek(wk34InProgress, "results", lastSharedWeek = null, currentViewingWeek = 5))

        // Week 34 fully played (10/10 played) -> fixture moves to Week 35, results stays on Week 34
        val wk34Played = baseMatches.map { m ->
            if (m.week == 34) m.copy(hGoals = 2, aGoals = 1) else m
        }
        assertEquals(35, computeDefaultSeasonWeek(wk34Played))
        assertEquals(35, computeDefaultShareWeek(wk34Played, "fixture", lastSharedWeek = null, currentViewingWeek = 5))
        assertEquals(34, computeDefaultShareWeek(wk34Played, "results", lastSharedWeek = null, currentViewingWeek = 5))

        // Explicit lastSharedWeek overrides default
        assertEquals(34, computeDefaultShareWeek(wk34Played, "fixture", lastSharedWeek = 34, currentViewingWeek = 5))
    }
}
