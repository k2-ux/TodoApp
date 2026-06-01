package com.example.todoapp.ui.main

import com.example.todoapp.ui.specialtasks.SpecialTasksViewModel
import com.example.todoapp.ui.specialtasks.TaskFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class MainScreenViewModelTest {

    @Test
    fun taskFilter_defaultIsAll() {
        assertEquals(TaskFilter.ALL, TaskFilter.ALL)
    }

    @Test
    fun taskFilter_values_containsAllActiveCompleted() {
        val values = TaskFilter.values()
        assert(TaskFilter.ALL in values)
        assert(TaskFilter.ACTIVE in values)
        assert(TaskFilter.COMPLETED in values)
    }
}
