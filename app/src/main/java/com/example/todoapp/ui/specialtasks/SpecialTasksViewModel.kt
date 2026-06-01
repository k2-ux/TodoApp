package com.example.todoapp.ui.specialtasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.Priority
import com.example.todoapp.data.SpecialTask
import com.example.todoapp.data.SpecialTaskDao
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class TaskFilter { ALL, ACTIVE, COMPLETED }

class SpecialTasksViewModel(private val dao: SpecialTaskDao) : ViewModel() {

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    val tasks: StateFlow<List<SpecialTask>> = dao.getAllTasks()
        .combine(_filter) { list, f ->
            when (f) {
                TaskFilter.ALL       -> list
                TaskFilter.ACTIVE    -> list.filter { !it.isCompleted }
                TaskFilter.COMPLETED -> list.filter { it.isCompleted }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(f: TaskFilter) { _filter.value = f }

    fun addTask(title: String, description: String, priority: Priority) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insert(SpecialTask(title = title.trim(), description = description.trim(), priority = priority))
        }
    }

    fun toggleComplete(task: SpecialTask) {
        viewModelScope.launch { dao.update(task.copy(isCompleted = !task.isCompleted)) }
    }

    fun deleteTask(task: SpecialTask) {
        viewModelScope.launch { dao.delete(task) }
    }
}
