package com.example

import com.example.data.TeamEntity
import org.junit.Assert.*
import org.junit.Test
import java.util.ArrayList

class ExampleUnitTest {

    data class MatchDraft(
        var home: Int,
        var away: Int,
        var venue: String
    )

    @Test
    fun testFixtureSchedulerSymmetryAndClashElimination() {
        val numTeams = 20
        val rounds = 19

        val currentTeams = listOf(
            TeamEntity(name = "Flesk FC", ground = "Teachers Ground"),
            TeamEntity(name = "Steers FC", ground = "Pangolin"),
            TeamEntity(name = "Careful Driving Academy", ground = "Mucheke B Arena 1"),
            TeamEntity(name = "Safeguard Stars", ground = "Mamutse Stadium"),
            TeamEntity(name = "Exor Stars", ground = "Pangolin Stadium"),
            TeamEntity(name = "Sparklions", ground = "Fern Valley Vic Ranch"),
            TeamEntity(name = "Tango FC", ground = "Shakashe Rujeko"),
            TeamEntity(name = "FC Whispers", ground = "Mucheke B Arena 1"),
            TeamEntity(name = "Motor Sales FC", ground = "Mucheke High"),
            TeamEntity(name = "Morefire FC", ground = "Pecos Arena"),
            TeamEntity(name = "Light Of God", ground = "Mamutse Stadium"),
            TeamEntity(name = "Cotrad", ground = "Masvingo Poly"),
            TeamEntity(name = "Mugodhi FC", ground = "Boarder Sisk"),
            TeamEntity(name = "Prison Warriors", ground = "Vic High Ground"),
            TeamEntity(name = "Mutimurefu", ground = "Ndarama High"),
            TeamEntity(name = "FC Duchima", ground = "Boarder Sisk"),
            TeamEntity(name = "ZRP Masvingo", ground = "Zimuto Sanciro"),
            TeamEntity(name = "Thorglot All Stars", ground = "St Donbosco Ground"),
            TeamEntity(name = "GZU FC", ground = "Mucheke B Arena 2"),
            TeamEntity(name = "ZINWA Runde", ground = "Mucheke B Arena 2")
        )

        // Identify shared grounds dynamically
        val groundCounts = currentTeams.map { it.ground.trim().lowercase() }.groupBy { it }.mapValues { it.value.size }
        val sharedGrounds = groundCounts.filter { it.value > 1 }.keys

        val groundToTeamIndices = currentTeams.indices.groupBy { currentTeams[it].ground.trim().lowercase() }
        val sharedGroups = groundToTeamIndices.filter { it.value.size > 1 }.values.toList()

        fun isShared(v: String): Boolean {
            return sharedGrounds.contains(v.trim().lowercase())
        }

        var bestWeeks: List<List<MatchDraft>>? = null
        var bestConflicts = Int.MAX_VALUE

        // Search for a schedule permutation with minimal/zero shared-ground conflicts
        for (attempt in 0 until 500) {
            val pool = (0 until numTeams).toList().shuffled().toIntArray()
            val candidateWeeks = mutableListOf<MutableList<MatchDraft>>()

            // Generate Leg 1 (Weeks 1-19) using Circle Method
            for (r in 0 until rounds) {
                val weekMatches = mutableListOf<MatchDraft>()
                val rotated = ArrayList<Int>()
                for (x in 1 until numTeams) {
                    val idx = (x - 1 + r) % (numTeams - 1) + 1
                    rotated.add(idx)
                }

                for (i in 0 until numTeams / 2) {
                    var home = if (i == 0) pool[0] else pool[rotated[i - 1]]
                    var away = if (i == 0) pool[rotated[numTeams - 2]] else pool[rotated[numTeams - 2 - i]]

                    if (r % 2 == 1 && i == 0) {
                        val tmp = home
                        home = away
                        away = tmp
                    } else if (i % 2 == 1 && i > 0) {
                        val tmp = home
                        home = away
                        away = tmp
                    }

                    weekMatches.add(MatchDraft(home = home, away = away, venue = currentTeams[home].ground))
                }
                candidateWeeks.add(weekMatches)
            }

            // Adjust home/away for each week to satisfy shared group constraints perfectly
            val adjustedLeg1Weeks = mutableListOf<MutableList<MatchDraft>>()
            var possible = true
            for (weekMatches in candidateWeeks) {
                var foundMask = false
                // Try all 1024 swap combinations (10 matches) to find one with exactly 1 home game per shared group
                for (mask in 0 until 1024) {
                    val tempMatches = weekMatches.mapIndexed { idx, m ->
                        val swap = (mask and (1 shl idx)) != 0
                        if (swap) {
                            MatchDraft(home = m.away, away = m.home, venue = currentTeams[m.away].ground)
                        } else {
                            MatchDraft(home = m.home, away = m.away, venue = currentTeams[m.home].ground)
                        }
                    }

                    var ok = true
                    for (group in sharedGroups) {
                        val homeCount = tempMatches.count { it.home in group }
                        if (homeCount != 1) {
                            ok = false
                            break
                        }
                    }

                    if (ok) {
                        adjustedLeg1Weeks.add(tempMatches.toMutableList())
                        foundMask = true
                        break
                    }
                }
                if (!foundMask) {
                    possible = false
                    break
                }
            }

            if (!possible) continue

            // Generate Leg 2 (Weeks 20-38) as the exact inverse of Leg 1 (home and away swapped) in reverse order
            val finalSeasonWeeks = mutableListOf<MutableList<MatchDraft>>()
            finalSeasonWeeks.addAll(adjustedLeg1Weeks)

            for (r in 0 until rounds) {
                val leg1Matches = adjustedLeg1Weeks[rounds - 1 - r]
                val weekMatches = mutableListOf<MatchDraft>()
                for (m in leg1Matches) {
                    val home = m.away
                    val away = m.home
                    val venue = currentTeams[home].ground
                    weekMatches.add(MatchDraft(home = home, away = away, venue = venue))
                }
                finalSeasonWeeks.add(weekMatches)
            }

            // Evaluate venue conflicts (weeks where more or less than 1 match is played at the same shared ground)
            var conflicts = 0
            for (weekMatches in finalSeasonWeeks) {
                for (group in sharedGroups) {
                    val homeCount = weekMatches.count { m -> m.home in group }
                    if (homeCount != 1) {
                        conflicts++
                    }
                }
            }

            if (conflicts == 0) {
                bestWeeks = finalSeasonWeeks
                bestConflicts = 0
                break
            }
        }

        assertNotNull("Generated schedule should not be null", bestWeeks)
        assertEquals("There should be exactly 0 shared-venue conflicts", 0, bestConflicts)

        val schedule = bestWeeks!!
        assertEquals("There must be exactly 38 rounds generated", 38, schedule.size)

        // Maps to track home/away and game counters
        val homeCountByTeam = IntArray(numTeams) { 0 }
        val awayCountByTeam = IntArray(numTeams) { 0 }

        // Track match pairings to verify they meet exactly twice of different formats
        val h2hPairs = mutableMapOf<Pair<Int, Int>, Int>()

        for (w in 0 until 38) {
            val weekMatches = schedule[w]
            assertEquals("Each week must have exactly 10 matches", 10, weekMatches.size)

            val activeTeamsThisWeek = mutableSetOf<Int>()
            val venuesThisWeek = mutableSetOf<String>()

            for (m in weekMatches) {
                val h = m.home
                val a = m.away
                val v = m.venue

                // Verify venue is indeed the home team's ground
                assertEquals("Match venue must be the home team's ground", currentTeams[h].ground, v)

                // Verify that no sharing venue is booked more than once in the same week
                if (isShared(v)) {
                    val normalizedVenue = v.trim().lowercase()
                    assertFalse("Shared venue '$v' is booked twice in week ${w+1}", venuesThisWeek.contains(normalizedVenue))
                    venuesFocusNameCheck(normalizedVenue)
                    venuesThisWeek.add(normalizedVenue)
                }

                // Verify every team plays at most once in a week
                assertFalse("Team $h plays more than once in week ${w+1}", activeTeamsThisWeek.contains(h))
                assertFalse("Team $a plays more than once in week ${w+1}", activeTeamsThisWeek.contains(a))
                activeTeamsThisWeek.add(h)
                activeTeamsThisWeek.add(a)

                // Team counters
                homeCountByTeam[h]++
                awayCountByTeam[a]++

                val pair = Pair(h, a)
                h2hPairs[pair] = (h2hPairs[pair] ?: 0) + 1
            }

            assertEquals("All 20 teams must play in week ${w+1}", 20, activeTeamsThisWeek.size)
        }

        // Verify that every team plays exactly 19 home games and 19 away games
        for (i in 0 until numTeams) {
            assertEquals("Team ${currentTeams[i].name} must play exactly 19 home games", 19, homeCountByTeam[i])
            assertEquals("Team ${currentTeams[i].name} must play exactly 19 away games", 19, awayCountByTeam[i])
        }

        // Verify that for any pair of teams (A, B), there is exactly one meeting with A home, and one meeting with B home
        for (i in 0 until numTeams) {
            for (j in 0 until numTeams) {
                if (i != j) {
                    val meetings = h2hPairs[Pair(i, j)] ?: 0
                    assertEquals("Team ${currentTeams[i].name} vs Team ${currentTeams[j].name} must occur exactly once at ${currentTeams[i].name}'s home ground", 1, meetings)
                }
            }
        }
    }

    private fun venuesFocusNameCheck(v: String) {
        // Simple assertion helper
        assertTrue(v.isNotEmpty())
    }
}

