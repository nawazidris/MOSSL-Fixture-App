package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Teams
    @Query("SELECT * FROM teams ORDER BY name ASC")
    fun getAllTeams(): Flow<List<TeamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: TeamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTeams(teams: List<TeamEntity>)

    @Update
    suspend fun updateTeam(team: TeamEntity)

    @Delete
    suspend fun deleteTeam(team: TeamEntity)

    @Query("DELETE FROM teams")
    suspend fun clearAllTeams()

    // Matches
    @Query("SELECT * FROM matches ORDER BY week ASC, id ASC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMatches(matches: List<MatchEntity>)

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Query("DELETE FROM matches")
    suspend fun clearAllMatches()

    // Referees
    @Query("SELECT * FROM referees ORDER BY name ASC")
    fun getAllReferees(): Flow<List<RefereeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferee(referee: RefereeEntity)

    @Delete
    suspend fun deleteReferee(referee: RefereeEntity)

    @Query("DELETE FROM referees")
    suspend fun clearAllReferees()

    // Goal Scorers
    @Query("SELECT * FROM goal_scorers ORDER BY goals DESC, name ASC")
    fun getAllGoalScorers(): Flow<List<GoalScorerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoalScorer(scorer: GoalScorerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGoalScorers(scorers: List<GoalScorerEntity>)

    @Update
    suspend fun updateGoalScorer(scorer: GoalScorerEntity)

    @Delete
    suspend fun deleteGoalScorer(scorer: GoalScorerEntity)

    @Query("DELETE FROM goal_scorers")
    suspend fun clearAllGoalScorers()
}
