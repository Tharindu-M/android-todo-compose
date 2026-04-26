package my.single.mapp.ui.todo

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {

    @Test
    fun uiState_initiallyLoading() = runTest {
        val viewModel = TodoViewModel(TestTodoRepository())
        assertEquals(TodoUiState.Loading, viewModel.uiState.first())
    }

    @Test
    fun uiState_emptyList_showsSuccess() = runTest {
        val repo = TestTodoRepository()
        val viewModel = TodoViewModel(repo)
        val state = viewModel.uiState.first { it is TodoUiState.Success }
        assertEquals(0, (state as TodoUiState.Success).todos.size)
    }

    @Test
    fun uiState_afterRepositoryEmits_showsItems() = runTest {
        val repo = TestTodoRepository()
        val viewModel = TodoViewModel(repo)
        repo.add("Test item")
        val state = viewModel.uiState.first { it is TodoUiState.Success && it.todos.isNotEmpty() }
        assertEquals(1, (state as TodoUiState.Success).todos.size)
    }
}

private class TestTodoRepository : TodoRepository {

    private val data = MutableStateFlow<List<TodoItem>>(emptyList())

    override val todos: Flow<List<TodoItem>>
        get() = data

    override suspend fun add(title: String) {
        data.value = listOf(TodoItem(id = UUID.randomUUID().toString(), title = title)) + data.value
    }

    override fun observeTodo(id: String): Flow<TodoItem?> = data.map { items ->
        items.firstOrNull { it.id == id }
    }

    override suspend fun getTodo(id: String): TodoItem? = data.value.firstOrNull { it.id == id }

    override suspend fun addAll(items: List<TodoItem>) {
        data.value = items + data.value
    }

    override suspend fun toggleComplete(item: TodoItem) {
        data.value = data.value.map { existing ->
            if (existing.id == item.id) existing.copy(isCompleted = !existing.isCompleted) else existing
        }
    }

    override suspend fun updateComplete(id: String, isCompleted: Boolean) {
        data.value = data.value.map { item ->
            if (item.id == id) item.copy(isCompleted = isCompleted) else item
        }
    }

    override suspend fun delete(item: TodoItem) {
        data.value = data.value.filterNot { it.id == item.id }
    }

    override suspend fun deleteById(id: String) {
        data.value = data.value.filterNot { it.id == id }
    }

    override suspend fun clearCompleted() {
        data.value = data.value.filterNot { it.isCompleted }
    }

    override suspend fun saveTodo(todo: TodoItem) {
        val current = data.value.toMutableList()
        val idx = current.indexOfFirst { it.id == todo.id }
        if (idx >= 0) current[idx] = todo else current.add(todo)
        data.value = current
    }

    override suspend fun deleteAll() {
        data.value = emptyList()
    }
}
