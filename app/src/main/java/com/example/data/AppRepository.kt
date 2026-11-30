package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val dao: AppDao) {
    val allTeams: Flow<List<TeamEntity>> = dao.getAllTeams()
    val allMatches: Flow<List<MatchEntity>> = dao.getAllMatches()
    val allReferees: Flow<List<RefereeEntity>> = dao.getAllReferees()
    val allGoalScorers: Flow<List<GoalScorerEntity>> = dao.getAllGoalScorers()

    suspend fun insertTeam(team: TeamEntity) = dao.insertTeam(team)
    suspend fun insertAllTeams(teams: List<TeamEntity>) = dao.insertAllTeams(teams)
    suspend fun updateTeam(team: TeamEntity) = dao.updateTeam(team)
    suspend fun deleteTeam(team: TeamEntity) = dao.deleteTeam(team)
    suspend fun clearAllTeams() = dao.clearAllTeams()

    suspend fun insertMatch(match: MatchEntity) = dao.insertMatch(match)
    suspend fun insertAllMatches(matches: List<MatchEntity>) = dao.insertAllMatches(matches)
    suspend fun updateMatch(match: MatchEntity) = dao.updateMatch(match)
    suspend fun clearAllMatches() = dao.clearAllMatches()

    suspend fun insertReferee(referee: RefereeEntity) = dao.insertReferee(referee)
    suspend fun deleteReferee(referee: RefereeEntity) = dao.deleteReferee(referee)
    suspend fun clearAllReferees() = dao.clearAllReferees()

    suspend fun insertGoalScorer(scorer: GoalScorerEntity) = dao.insertGoalScorer(scorer)
    suspend fun insertAllGoalScorers(scorers: List<GoalScorerEntity>) = dao.insertAllGoalScorers(scorers)
    suspend fun updateGoalScorer(scorer: GoalScorerEntity) = dao.updateGoalScorer(scorer)
    suspend fun deleteGoalScorer(scorer: GoalScorerEntity) = dao.deleteGoalScorer(scorer)
    suspend fun clearAllGoalScorers() = dao.clearAllGoalScorers()
}
