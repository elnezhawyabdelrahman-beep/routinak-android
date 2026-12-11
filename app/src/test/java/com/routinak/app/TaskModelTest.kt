package com.routinak.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskModelTest {
    @Test
    fun taskDefaultsToIncomplete() {
        val task = Task(id = 1L, title = "مذاكرة")
        assertFalse(task.done)
        assertEquals("عام", task.category)
        assertEquals("متوسطة", task.priority)
    }

    @Test
    fun completedTaskCanBeRepresented() {
        val task = Task(id = 2L, title = "قراءة", done = true)
        assertTrue(task.done)
    }
}
