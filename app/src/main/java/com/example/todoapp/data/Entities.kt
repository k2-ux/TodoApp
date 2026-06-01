package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Priority { HIGH, MEDIUM, LOW }

// ── Special Tasks ─────────────────────────────────────────────────────────────

@Entity(tableName = "special_tasks")
data class SpecialTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ── Daily Chores ──────────────────────────────────────────────────────────────

@Entity(tableName = "daily_chores")
data class DailyChore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val startDate: Long = System.currentTimeMillis(),   // epoch ms
    val endDate: Long,                                   // epoch ms
)

/** Records which day a chore was ticked off (date stored as "yyyy-MM-dd"). */
@Entity(tableName = "daily_chore_completions")
data class DailyChoreCompletion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val choreId: Int,
    val completionDate: String   // "yyyy-MM-dd"
)
