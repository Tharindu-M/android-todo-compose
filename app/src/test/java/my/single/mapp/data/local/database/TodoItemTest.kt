package my.single.mapp.data.local.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoItemTest {

    // --- isActive ---

    @Test
    fun isActive_trueWhenNotCompleted() {
        assertTrue(TodoItem(title = "Task", isCompleted = false).isActive)
    }

    @Test
    fun isActive_falseWhenCompleted() {
        assertFalse(TodoItem(title = "Task", isCompleted = true).isActive)
    }

    // --- titleForList ---

    @Test
    fun titleForList_returnsTitleWhenPresent() {
        val item = TodoItem(title = "My Title", description = "My Description")
        assertEquals("My Title", item.titleForList)
    }

    @Test
    fun titleForList_returnsDescriptionWhenTitleIsBlank() {
        val item = TodoItem(title = "   ", description = "Fallback")
        assertEquals("Fallback", item.titleForList)
    }

    @Test
    fun titleForList_returnsEmptyWhenBothBlank() {
        val item = TodoItem(title = "", description = "")
        assertEquals("", item.titleForList)
    }

    // --- isEmpty ---

    @Test
    fun isEmpty_trueWhenBothBlank() {
        assertTrue(TodoItem(title = "", description = "").isEmpty)
    }

    @Test
    fun isEmpty_falseWhenTitlePresent() {
        assertFalse(TodoItem(title = "Title", description = "").isEmpty)
    }

    @Test
    fun isEmpty_falseWhenDescriptionPresent() {
        assertFalse(TodoItem(title = "", description = "Description").isEmpty)
    }
}
