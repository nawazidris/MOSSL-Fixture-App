package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val ground: String
)

@Entity(tableName = "referees")
data class RefereeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "goal_scorers")
data class GoalScorerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val team: String,
    val goals: Int
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val week: Int,
    val dateStr: String, // YYYY-MM-DD
    val homeTeamId: Int,
    val awayTeamId: Int,
    val homeTeamName: String,
    val awayTeamName: String,
    val venue: String,
    val refereeId: Int? = null,
    val hGoals: Int? = null,
    val aGoals: Int? = null,
    val isAbandoned: Boolean = false,
    val abandonedMinute: Int? = null,
    val isPostponed: Boolean = false,
    val isNoResult: Boolean = false,
    val isWalkover: Boolean = false,
    val scorersRaw: String = "", // formatted: "Name,Team,Min;Name,Team,Min"
    val yellowsRaw: String = "",  // formatted: "Name,Team;Name,Team"
    val redsRaw: String = "",     // formatted: "Name,Team;Name,Team"
    val motm: String = ""         // Designates Man of the Match
)

val MatchEntity.isStandardResult: Boolean
    get() = hGoals != null && aGoals != null && !isAbandoned && !isPostponed && !isNoResult && !isWalkover

val MatchEntity.countsForStandingsScoreline: Boolean
    get() = hGoals != null && aGoals != null && !isPostponed && !isNoResult

val MatchEntity.hasLoggedOutcome: Boolean
    get() = hGoals != null || isAbandoned || isPostponed || isNoResult || isWalkover

val MatchEntity.isAwaitingPlay: Boolean
    get() = (hGoals == null && !isAbandoned && !isNoResult && !isWalkover) || isPostponed

val MatchEntity.isHomeWalkoverDefault: Boolean
    get() = isWalkover && (hGoals ?: 0) < (aGoals ?: 0)

val MatchEntity.isAwayWalkoverDefault: Boolean
    get() = isWalkover && (aGoals ?: 0) < (hGoals ?: 0)

val MatchEntity.walkoverDefaultingTeamName: String?
    get() = when {
        isHomeWalkoverDefault -> homeTeamName
        isAwayWalkoverDefault -> awayTeamName
        else -> null
    }

data class Scorer(val name: String, val team: String, val minute: String)
data class Card(val name: String, val team: String)

object MatchConverters {
    fun scorersToString(scorers: List<Scorer>): String {
        return scorers.joinToString(";") { "${it.name.replace(",", " ")},${it.team.replace(",", " ")},${it.minute.replace(",", " ")}" }
    }
    fun stringToScorers(str: String?): List<Scorer> {
        if (str.isNullOrBlank()) return emptyList()
        return str.split(";").mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size >= 2) {
                Scorer(parts[0], parts[1], parts.getOrNull(2) ?: "")
            } else null
        }
    }

    fun cardsToString(cards: List<Card>): String {
        return cards.joinToString(";") { "${it.name.replace(",", " ")},${it.team.replace(",", " ")}" }
    }
    fun stringToCards(str: String?): List<Card> {
        if (str.isNullOrBlank()) return emptyList()
        return str.split(";").mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size >= 2) {
                Card(parts[0], parts[1])
            } else null
        }
    }
}
