package my.single.mapp.ui.addedit

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditTodoViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_initiallyEmpty() {
        val viewModel = AddEditTodoViewModel(TestTodoRepository())
        with(viewModel.uiState.value) {
            assertEquals("", title)
            assertEquals("", description)
            assertFalse(isLoading)
            assertFalse(isSaving)
            assertNull(titleError)
            assertNull(errorMessage)
        }
    }

    @Test
    fun saveTodo_addMode_trimsAndCreatesItemInRepository() = runTest(testDispatcher) {
        val repo = TestTodoRepository()
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.onTitleChange("  Buy milk  ")
        viewModel.onDescriptionChange("  Skimmed  ")
        viewModel.saveTodo(todoId = null)

        assertEquals(1, repo.savedItems.size)
        with(repo.savedItems.first()) {
            assertEquals("Buy milk", title)
            assertEquals("Skimmed", description)
        }
        assertEquals(AddEditTodoEvent.NavigateBack, viewModel.events.first())
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun loadTodo_populatesTitleAndDescription() = runTest(testDispatcher) {
        val repo = TestTodoRepository()
        val item = TodoItem(title = "Original title", description = "Original desc")
        repo.upsertForTest(item)
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.loadTodo(item.id)

        assertEquals("Original title", viewModel.uiState.value.title)
        assertEquals("Original desc", viewModel.uiState.value.description)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun loadTodo_missingItem_setsErrorAndEmitsMessage() = runTest(testDispatcher) {
        val viewModel = AddEditTodoViewModel(TestTodoRepository())

        viewModel.loadTodo("missing")

        assertEquals("Todo not found.", viewModel.uiState.value.errorMessage)
        assertEquals(
            AddEditTodoEvent.ShowMessage("Todo not found."),
            viewModel.events.first(),
        )
    }

    @Test
    fun loadTodo_missingItem_clearsStaleFormData() = runTest(testDispatcher) {
        val repo = TestTodoRepository()
        val existing = TodoItem(title = "Existing title", description = "Existing description")
        repo.upsertForTest(existing)
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.loadTodo(existing.id)
        assertEquals("Existing title", viewModel.uiState.value.title)
        assertEquals("Existing description", viewModel.uiState.value.description)

        viewModel.loadTodo("missing")

        assertEquals("", viewModel.uiState.value.title)
        assertEquals("", viewModel.uiState.value.description)
        assertEquals("Todo not found.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun saveTodo_editMode_preservesIdAndIsCompleted() = runTest(testDispatcher) {
        val repo = TestTodoRepository()
        val item = TodoItem(title = "Old title", isCompleted = true)
        repo.upsertForTest(item)
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.loadTodo(item.id)
        viewModel.onTitleChange("New title")
        viewModel.saveTodo(todoId = item.id)

        val saved = repo.savedItems.last()
        assertEquals(item.id, saved.id)
        assertEquals("New title", saved.title)
        assertTrue(saved.isCompleted)
        assertEquals(AddEditTodoEvent.NavigateBack, viewModel.events.first())
    }

    @Test
    fun saveTodo_whileLoading_doesNotCallRepository() = runTest(testDispatcher) {
        val repo = TestTodoRepository(blockLoad = true)
        val item = TodoItem(title = "Blocked item")
        repo.upsertForTest(item)
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.loadTodo(item.id)
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.onTitleChange("Should not save")
        viewModel.saveTodo(item.id)

        assertTrue(repo.savedItems.isEmpty())

        repo.unblockLoad()
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun saveTodo_blankTitle_setsValidationErrorAndDoesNotSave() = runTest(testDispatcher) {
        val repo = TestTodoRepository()
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.onTitleChange("   ")
        viewModel.saveTodo(todoId = null)

        assertTrue(repo.savedItems.isEmpty())
        assertEquals("Title can't be blank.", viewModel.uiState.value.titleError)
        assertEquals(
            AddEditTodoEvent.ShowMessage("Enter a title before saving."),
            viewModel.events.first(),
        )
    }

    @Test
    fun saveTodo_missingOriginalItem_emitsNotFound() = runTest(testDispatcher) {
        val viewModel = AddEditTodoViewModel(TestTodoRepository())

        viewModel.onTitleChange("Existing")
        viewModel.saveTodo(todoId = "missing")

        assertEquals("Todo not found.", viewModel.uiState.value.errorMessage)
        assertEquals(
            AddEditTodoEvent.ShowMessage("Todo not found."),
            viewModel.events.first(),
        )
    }

    @Test
    fun saveTodo_repositoryFailure_setsErrorAndStopsSaving() = runTest(testDispatcher) {
        val repo = TestTodoRepository(saveError = IllegalStateException("Save failed"))
        val viewModel = AddEditTodoViewModel(repo)

        viewModel.onTitleChange("Anything")
        viewModel.saveTodo(null)

        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals("Save failed", viewModel.uiState.value.errorMessage)
        assertEquals(AddEditTodoEvent.ShowMessage("Save failed"), viewModel.events.first())
    }
}

private class TestTodoRepository(
    blockLoad: Boolean = false,
    private val loadError: Throwable? = null,
    private val saveError: Throwable? = null,
) : TodoRepository {

    private val data = MutableStateFlow<List<TodoItem>>(emptyList())
    val savedItems = mutableListOf<TodoItem>()

    private val loadGate = CompletableDeferred<Unit>().also { if (!blockLoad) it.complete(Unit) }

    fun unblockLoad() {
        if (!loadGate.isCompleted) loadGate.complete(Unit)
    }

    fun upsertForTest(item: TodoItem) {
        val current = data.value.toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(item)
        data.value = current
    }

    override val todos: Flow<List<TodoItem>> get() = data
    override fun observeTodo(id: String): Flow<TodoItem?> = data.map { it.firstOrNull { item -> item.id == id } }
    override suspend fun getTodo(id: String): TodoItem? {
        loadGate.await()
        loadError?.let { throw it }
        return data.value.firstOrNull { it.id == id }
    }
    override suspend fun saveTodo(todo: TodoItem) {
        saveError?.let { throw it }
        savedItems.add(todo)
    }
    override suspend fun add(title: String) { upsertForTest(TodoItem(title = title)) }
    override suspend fun addAll(items: List<TodoItem>) { items.forEach { upsertForTest(it) } }
    override suspend fun toggleComplete(item: TodoItem) { upsertForTest(item.copy(isCompleted = !item.isCompleted)) }
    override suspend fun updateComplete(id: String, isCompleted: Boolean) {
        data.value = data.value.map { if (it.id == id) it.copy(isCompleted = isCompleted) else it }
    }
    override suspend fun delete(item: TodoItem) { data.value = data.value.filterNot { it.id == item.id } }
    override suspend fun deleteById(id: String) { data.value = data.value.filterNot { it.id == id } }
    override suspend fun clearCompleted() { data.value = data.value.filterNot { it.isCompleted } }
    override suspend fun deleteAll() { data.value = emptyList() }
}
