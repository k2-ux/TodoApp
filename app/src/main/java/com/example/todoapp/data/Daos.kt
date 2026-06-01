package com.example.todoapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Special Tasks DAO ──────────────────────────────────────────────────────────

@Dao
interface SpecialTaskDao {

    @Query("SELECT * FROM special_tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<SpecialTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: SpecialTask)

    @Update
    suspend fun update(task: SpecialTask)

    @Delete
    suspend fun delete(task: SpecialTask)
}

// ── Daily Chores DAO ───────────────────────────────────────────────────────────

@Dao
interface DailyChoreDao {

    @Query("SELECT * FROM daily_chores ORDER BY startDate ASC")
    fun getAllChores(): Flow<List<DailyChore>>

    @Query("""
        SELECT * FROM daily_chore_completions
        WHERE choreId = :choreId AND completionDate = :date
        LIMIT 1
    """)
    suspend fun getCompletion(choreId: Int, date: String): DailyChoreCompletion?

    @Query("SELECT * FROM daily_chore_completions WHERE choreId = :choreId ORDER BY completionDate DESC")
    fun getCompletionsForChore(choreId: Int): Flow<List<DailyChoreCompletion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChore(chore: DailyChore)

    @Delete
    suspend fun deleteChore(chore: DailyChore)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: DailyChoreCompletion)

    @Query("DELETE FROM daily_chore_completions WHERE choreId = :choreId AND completionDate = :date")
    suspend fun deleteCompletion(choreId: Int, date: String)
}
