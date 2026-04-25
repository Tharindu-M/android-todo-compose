package my.single.mapp.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import my.single.mapp.data.local.database.TodoDao
import my.single.mapp.data.local.database.TodoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoRepositoryTest {

    private lateinit var fakeDao: FakeTodoDao
    private lateinit var repository: DefaultTodoRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        fakeDao = FakeTodoDao()
        repository = DefaultTodoRepository(fakeDao, testDispatcher)
    }

    // --- add ---

    @Test
    fun add_blankTitle_doesNotPersist() = runTest(testDispatcher) {
        repository.add("   ")
        assertTrue(fakeDao.items.isEmpty())
    }

    @Test
    fun add_validTitle_persistsItem() = runTest(testDispatcher) {
        repository.add("Buy milk")
        assertEquals(1, fakeDao.items.size)
        assertEquals("Buy milk", fakeDao.items.first().title)
    }

    // --- getTodo / todos / observeTodo ---

    @Test
    fun getTodo_returnsCorrectItem() = runTest(testDispatcher) {
        val item = TodoItem(title = "Find me")
        fakeDao.upsert(item)
        assertEquals(item, repository.getTodo(item.id))
    }

    @Test
    fun getTodo_unknownId_returnsNull() = runTest(testDispatcher) {
        assertNull(repository.getTodo("does-not-exist"))
    }

    @Test
    fun todos_emitsFullList() = runTest(testDispatcher) {
        val items = listOf(TodoItem(title = "A"), TodoItem(title = "B"))
        fakeDao.upsertAll(items)
        assertEquals(items, repository.todos.first())
    }

    @Test
    fun observeTodo_emitsUpdatesForItem() = runTest(testDispatcher) {
        val item = TodoItem(title = "Watch me")
        fakeDao.upsert(item)
        assertEquals(item, repository.observeTodo(item.id).first())
        val updated = item.copy(isCompleted = true)
        fakeDao.upsert(updated)
        assertEquals(updated, repository.observeTodo(item.id).first())
    }

    // --- toggleComplete / updateComplete ---

    @Test
    fun toggleComplete_flipsStatus() = runTest(testDispatcher) {
        val item = TodoItem(title = "Task", isCompleted = false)
        fakeDao.upsert(item)
        repository.toggleComplete(item)
        assertEquals(true, fakeDao.items.first { it.id == item.id }.isCompleted)
    }

    @Test
    fun updateComplete_updatesStatusInDao() = runTest(testDispatcher) {
        val item = TodoItem(title = "Task", isCompleted = false)
        fakeDao.upsert(item)
        repository.updateComplete(item.id, true)
        assertEquals(true, fakeDao.items.first { it.id == item.id }.isCompleted)
    }

    // --- addAll / delete / deleteById / clearCompleted / deleteAll ---

    @Test
    fun addAll_delegatesToDao() = runTest(testDispatcher) {
        val items = listOf(TodoItem(title = "A"), TodoItem(title = "B"), TodoItem(title = "C"))
        repository.addAll(items)
        assertEquals(3, fakeDao.items.size)
    }

    @Test
    fun delete_delegatesToDao() = runTest(testDispatcher) {
        val item = TodoItem(title = "Remove me")
        fakeDao.upsert(item)
        repository.delete(item)
        assertTrue(fakeDao.items.isEmpty())
    }

    @Test
    fun deleteById_delegatesToDao() = runTest(testDispatcher) {
        val item = TodoItem(title = "Gone")
        fakeDao.upsert(item)
        repository.deleteById(item.id)
        assertTrue(fakeDao.items.none { it.id == item.id })
    }

    @Test
    fun clearCompleted_delegatesToDao() = runTest(testDispatcher) {
        val active = TodoItem(title = "Active", isCompleted = false)
        val done = TodoItem(title = "Done", isCompleted = true)
        fakeDao.upsertAll(listOf(active, done))
        repository.clearCompleted()
        assertEquals(listOf(active), fakeDao.items)
    }

    @Test
    fun deleteAll_delegatesToDao() = runTest(testDispatcher) {
        fakeDao.upsertAll(listOf(TodoItem(title = "A"), TodoItem(title = "B")))
        repository.deleteAll()
        assertTrue(fakeDao.items.isEmpty())
    }
}

private class FakeTodoDao : TodoDao {

    private val _items = MutableStateFlow<List<TodoItem>>(emptyList())
    val items: List<TodoItem> get() = _items.value

    override fun getTodos(): Flow<List<TodoItem>> = _items

    override suspend fun getTodoById(id: String): TodoItem? =
        _items.value.firstOrNull { it.id == id }

    override fun observeTodoById(id: String): Flow<TodoItem?> =
        _items.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun upsert(item: TodoItem) {
        val current = _items.value.toMutableList()
        val index = current.indexOfFirst { it.id == item.id }
        if (index >= 0) current[index] = item else current.add(item)
        _items.value = current
    }

    override suspend fun upsertAll(items: List<TodoItem>) {
        items.forEach { upsert(it) }
    }

    override suspend fun deleteTodo(item: TodoItem) {
        _items.value = _items.value.filterNot { it.id == item.id }
    }

    override suspend fun deleteById(id: String) {
        _items.value = _items.value.filterNot { it.id == id }
    }

    override suspend fun deleteCompleted() {
        _items.value = _items.value.filterNot { it.isCompleted }
    }

    override suspend fun updateCompleted(id: String, completed: Boolean) {
        _items.value = _items.value.map { item ->
            if (item.id == id) item.copy(isCompleted = completed) else item
        }
    }

    override suspend fun deleteAll() {
        _items.value = emptyList()
    }
}
