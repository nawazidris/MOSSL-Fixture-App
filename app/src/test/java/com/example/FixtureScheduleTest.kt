package com.example

import com.example.data.PreloadedSeasonData
import com.example.data.TeamEntity
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class FixtureScheduleTest {

    @Test
    fun `generateDoubleRoundRobinSeason enforces 19H 19A, max 2 consecutive, zero HHH or AAA, and zero shared-ground clashes`() {
        val teams = PreloadedSeasonData.defaultTeams
        val prereqs = analyzeSchedulePrerequisites(teams)
        assertTrue(prereqs.isValidTeamCount)
        assertTrue(prereqs.isZeroClashPossible)
        assertEquals(5, prereqs.sharedGroundPairs.size)
        assertTrue(prereqs.crowdedGroundGroups.isEmpty())

        val sharedGroundTeamPairs = prereqs.sharedGroundPairs.map { group ->
            teams.indexOf(group.teams[0]) to teams.indexOf(group.teams[1])
        }

        // Test across multiple random seeds (covers flipGlobal / swapLegs / shuffled slots)
        for (seed in 1..20) {
            val generated = generateDoubleRoundRobinSeason(teams, Random(seed))
            val weeks = generated.weeks
            assertEquals("Seed $seed: must generate 38 weeks", 38, weeks.size)
            assertEquals(0, generated.groundClashes)
            assertTrue("Seed $seed: maxConsecutiveHome=${generated.maxConsecutiveHome}", generated.maxConsecutiveHome <= 2)
            assertTrue("Seed $seed: maxConsecutiveAway=${generated.maxConsecutiveAway}", generated.maxConsecutiveAway <= 2)

            val directedPairs = mutableSetOf<Pair<Int, Int>>()
            val leg1DirectedPairs = mutableSetOf<Pair<Int, Int>>()
            val leg2DirectedPairs = mutableSetOf<Pair<Int, Int>>()
            val leg1Opponents = Array(20) { mutableSetOf<Int>() }
            val leg2Opponents = Array(20) { mutableSetOf<Int>() }
            val homeCounts = IntArray(20)
            val awayCounts = IntArray(20)
            val histories = Array(20) { StringBuilder() }

            weeks.forEachIndexed { wIdx, weekMatches ->
                assertEquals("Week ${wIdx + 1} should have 10 matches", 10, weekMatches.size)
                val seenInWeek = mutableSetOf<Int>()
                val homeInWeek = mutableSetOf<Int>()

                for (m in weekMatches) {
                    assertNotEquals(m.home, m.away)
                    assertTrue(seenInWeek.add(m.home))
                    assertTrue(seenInWeek.add(m.away))
                    assertTrue(directedPairs.add(m.home to m.away))
                    if (wIdx < 19) {
                        assertTrue("Team ${m.home} repeated ${m.away} in Round 1", leg1Opponents[m.home].add(m.away))
                        assertTrue("Team ${m.away} repeated ${m.home} in Round 1", leg1Opponents[m.away].add(m.home))
                        assertTrue(leg1DirectedPairs.add(m.home to m.away))
                    } else {
                        assertTrue("Team ${m.home} repeated ${m.away} in Round 2", leg2Opponents[m.home].add(m.away))
                        assertTrue("Team ${m.away} repeated ${m.home} in Round 2", leg2Opponents[m.away].add(m.home))
                        assertTrue(leg2DirectedPairs.add(m.home to m.away))
                    }
                    homeCounts[m.home]++
                    awayCounts[m.away]++
                    homeInWeek.add(m.home)
                    histories[m.home].append('H')
                    histories[m.away].append('A')
                }
                assertEquals(20, seenInWeek.size)

                // Every shared-ground pair must have exactly 1 team at home and 1 away each week
                for ((tA, tB) in sharedGroundTeamPairs) {
                    val homesAtGround = (if (tA in homeInWeek) 1 else 0) + (if (tB in homeInWeek) 1 else 0)
                    assertEquals("Seed $seed week ${wIdx + 1} clash for shared pair ($tA, $tB)", 1, homesAtGround)
                }
            }

            // Round 1 (GW 1-19) has 190 matches and Round 2 (GW 20-38) is the exact reverse fixture set
            assertEquals(190, leg1DirectedPairs.size)
            assertEquals(190, leg2DirectedPairs.size)
            assertEquals(leg1DirectedPairs.map { (h, a) -> a to h }.toSet(), leg2DirectedPairs)

            // GW 19 and GW 20 should not immediately repeat the same opponent pair
            val wk19Unordered = weeks[18].map { setOf(it.home, it.away) }.toSet()
            val wk20Unordered = weeks[19].map { setOf(it.home, it.away) }.toSet()
            assertTrue("Seed $seed: GW 19 and GW 20 should not repeat matchups", wk19Unordered.intersect(wk20Unordered).isEmpty())

            assertEquals(380, directedPairs.size)
            for (t in 0 until 20) {
                assertEquals("Team $t Round 1 distinct opponents", 19, leg1Opponents[t].size)
                assertEquals("Team $t Round 2 distinct opponents", 19, leg2Opponents[t].size)
                assertEquals("Team $t home matches", 19, homeCounts[t])
                assertEquals("Team $t away matches", 19, awayCounts[t])
                val seq = histories[t].toString()
                assertFalse("Team $t had HHH: $seq", seq.contains("HHH"))
                assertFalse("Team $t had AAA: $seq", seq.contains("AAA"))
            }
        }
    }

    @Test
    fun `generateDoubleRoundRobinSeason handles 10 full shared-ground pairs and detects 3-team ground crowding`() {
        val tenSharedGroundTeams = (0 until 20).map { i ->
            TeamEntity(id = i + 1, name = "Club ${i + 1}", ground = "Shared Pitch ${(i / 2) + 1}")
        }
        val tenPairPrereqs = analyzeSchedulePrerequisites(tenSharedGroundTeams)
        assertEquals(10, tenPairPrereqs.sharedGroundPairs.size)
        assertTrue(tenPairPrereqs.isZeroClashPossible)

        val generated = generateDoubleRoundRobinSeason(tenSharedGroundTeams, Random(42))
        assertEquals(38, generated.weeks.size)
        assertEquals(0, generated.groundClashes)
        assertTrue(generated.maxConsecutiveHome <= 2)
        assertTrue(generated.maxConsecutiveAway <= 2)

        val crowdedTeams = tenSharedGroundTeams.mapIndexed { idx, t ->
            if (idx == 2) t.copy(ground = "Shared Pitch 1") else t
        }
        val crowdedPrereqs = analyzeSchedulePrerequisites(crowdedTeams)
        assertFalse(crowdedPrereqs.isZeroClashPossible)
        assertEquals(1, crowdedPrereqs.crowdedGroundGroups.size)
        assertEquals(3, crowdedPrereqs.crowdedGroundGroups[0].teams.size)
    }

    @Test
    fun `season naming helpers and share formatters adapt cleanly when starting a renamed season`() {
        assertEquals("MOSSL 2026 Season", formatSeasonHeadline("MOSSL 2026"))
        assertEquals("MOSSL 2027 Season", formatSeasonHeadline("MOSSL 2027"))
        assertEquals("MOSSL 2027 Season", formatSeasonHeadline("MOSSL 2027 Season"))
        assertEquals("Masvingo Organized Social Soccer League(MOSSL) ~2026", formatShareLeagueHeader("MOSSL 2026"))
        assertEquals("Masvingo Organized Social Soccer League(MOSSL) ~2027", formatShareLeagueHeader("MOSSL 2027"))
        assertEquals("Masvingo Premier Cup", formatShareLeagueHeader("Masvingo Premier Cup"))
        assertEquals("Season 2027", extractSeasonBadgeLabel("MOSSL 2027"))
        assertEquals("#MOSSL2027", buildSeasonHashtag("MOSSL 2027"))
        assertEquals("MOSSL 2027", suggestNextSeasonName("MOSSL 2026"))
        assertEquals("mossl_2027_backup.json", buildSeasonBackupFileName("MOSSL 2027"))

        val match = com.example.data.MatchEntity(
            id = 1,
            week = 1,
            dateStr = "2027-04-10",
            homeTeamId = 1,
            awayTeamId = 2,
            homeTeamName = "Prison Warriors",
            awayTeamName = "Safeguard Stars",
            venue = "Vic High Ground"
        )
        val fixtureMsg = formatSingleFixtureShareMessage(match, null, seasonName = "MOSSL 2027")
        assertTrue(fixtureMsg.contains("Masvingo Organized Social Soccer League(MOSSL) ~2027"))

        val reportMsg = formatDetailedMatchShareMessage(match, null, seasonName = "MOSSL 2027")
        assertTrue(reportMsg.contains("*MOSSL 2027 • Week 1 Match Report*"))

        val tableMsg = formatStandingsShareMessage(
            listOf(StandingRow(1, "Flesk FC", 1, 1, 0, 0, 2, 0, 2, 3)),
            currentWeek = 1,
            seasonName = "MOSSL 2027"
        )
        assertTrue(tableMsg.contains("Masvingo Organized Social Soccer League(MOSSL) ~2027"))
    }
}
