package my.single.mapp.data.local.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: TodoDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.todoDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun upsert_andGetById_returnsItem() = runTest {
        val item = TodoItem(title = "Test item")
        dao.upsert(item)
        assertEquals(item, dao.getTodoById(item.id))
    }

    @Test
    fun upsert_existingId_updatesItem() = runTest {
        val original = TodoItem(id = "same-id", title = "Original", description = "Before")
        val updated = original.copy(title = "Updated", description = "After", isCompleted = true)

        dao.upsert(original)
        dao.upsert(updated)

        assertEquals(updated, dao.getTodoById(original.id))
        assertEquals(listOf(updated), dao.getTodos().first())
    }

    @Test
    fun upsertAll_andGetTodos_emitsCorrectList() = runTest {
        val items = listOf(
            TodoItem(id = "id-1", title = "Item 1"),
            TodoItem(id = "id-2", title = "Item 2"),
            TodoItem(id = "id-3", title = "Item 3"),
        )
        dao.upsertAll(items)
        assertEquals(items, dao.getTodos().first())
    }

    @Test
    fun observeTodoById_emitsMatchingItem() = runTest {
        val item = TodoItem(id = "observe-id", title = "Observed item")

        dao.upsert(item)

        assertEquals(item, dao.observeTodoById(item.id).first())
    }

    @Test
    fun updateCompleted_flipsStatus() = runTest {
        val item = TodoItem(title = "Task", isCompleted = false)
        dao.upsert(item)
        dao.updateCompleted(item.id, true)
        assertEquals(true, dao.getTodoById(item.id)?.isCompleted)
    }

    @Test
    fun deleteById_removesItem() = runTest {
        val item = TodoItem(title = "To delete")
        dao.upsert(item)
        dao.deleteById(item.id)
        assertNull(dao.getTodoById(item.id))
    }

    @Test
    fun deleteTodo_removesItem() = runTest {
        val item = TodoItem(title = "To delete")
        dao.upsert(item)
        dao.deleteTodo(item)
        assertNull(dao.getTodoById(item.id))
    }

    @Test
    fun deleteCompleted_keepsActiveItems() = runTest {
        val active1 = TodoItem(id = "a1", title = "Active 1", isCompleted = false)
        val active2 = TodoItem(id = "a2", title = "Active 2", isCompleted = false)
        val done1 = TodoItem(id = "d1", title = "Done 1", isCompleted = true)
        val done2 = TodoItem(id = "d2", title = "Done 2", isCompleted = true)
        dao.upsertAll(listOf(active1, active2, done1, done2))
        dao.deleteCompleted()
        assertEquals(listOf(active1, active2), dao.getTodos().first())
    }

    @Test
    fun deleteAll_clearsTable() = runTest {
        dao.upsertAll(listOf(TodoItem(title = "A"), TodoItem(title = "B"), TodoItem(title = "C")))
        dao.deleteAll()
        assertTrue(dao.getTodos().first().isEmpty())
    }
}
