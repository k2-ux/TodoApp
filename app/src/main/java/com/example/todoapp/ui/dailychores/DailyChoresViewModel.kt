package com.example.todoapp.ui.dailychores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.DailyChore
import com.example.todoapp.data.DailyChoreCompletion
import com.example.todoapp.data.DailyChoreDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DailyChoresViewModel(private val dao: DailyChoreDao) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val today: String get() = dateFormat.format(Date())
    val todayMs: Long get() = System.currentTimeMillis()

    val chores: StateFlow<List<DailyChore>> = dao.getAllChores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Map of choreId -> true if completed today */
    private val _completionsToday = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val completionsToday: StateFlow<Map<Int, Boolean>> = _completionsToday.asStateFlow()

    init {
        viewModelScope.launch {
            chores.collect { list ->
                val map = mutableMapOf<Int, Boolean>()
                list.forEach { chore ->
                    map[chore.id] = dao.getCompletion(chore.id, today) != null
                }
                _completionsToday.value = map
            }
        }
    }

    fun addChore(title: String, description: String, endDate: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertChore(
                DailyChore(
                    title = title.trim(),
                    description = description.trim(),
                    startDate = System.currentTimeMillis(),
                    endDate = endDate
                )
            )
        }
    }

    fun toggleCompletion(chore: DailyChore) {
        viewModelScope.launch {
            val existing = dao.getCompletion(chore.id, today)
            if (existing != null) {
                dao.deleteCompletion(chore.id, today)
            } else {
                dao.insertCompletion(DailyChoreCompletion(choreId = chore.id, completionDate = today))
            }
            // refresh map
            val map = _completionsToday.value.toMutableMap()
            map[chore.id] = existing == null
            _completionsToday.value = map
        }
    }

    fun deleteChore(chore: DailyChore) {
        viewModelScope.launch { dao.deleteChore(chore) }
    }

    fun isExpired(chore: DailyChore): Boolean = chore.endDate < System.currentTimeMillis()

    fun daysLeft(chore: DailyChore): Int {
        val diff = chore.endDate - System.currentTimeMillis()
        return maxOf(0, (diff / (1000 * 60 * 60 * 24)).toInt())
    }
}
