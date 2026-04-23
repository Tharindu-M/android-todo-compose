package my.single.mapp.ui.todo

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {

    @Test
    fun uiState_initiallyLoading() = runTest {
        val viewModel = TodoViewModel(FakeTodoRepository())
        assertEquals(TodoUiState.Loading, viewModel.uiState.first())
    }

    @Test
    fun uiState_afterAdd_itemDisplayed() = runTest {
        val repo = FakeTodoRepository()
        val viewModel = TodoViewModel(repo)
        viewModel.addTodo("Test item")
        val state = viewModel.uiState.first { it is TodoUiState.Success }
        assertEquals(1, (state as TodoUiState.Success).todos.size)
    }
}

private class FakeTodoRepository : TodoRepository {

    private val data = mutableListOf<TodoItem>()
    private var nextId = 1

    override val todos: Flow<List<TodoItem>>
        get() = flow { emit(data.toList()) }

    override suspend fun add(title: String) {
        data.add(0, TodoItem(uid = nextId++, title = title))
    }

    override suspend fun toggleComplete(item: TodoItem) {
        val index = data.indexOfFirst { it.uid == item.uid }
        if (index >= 0) {
            data[index] = data[index].copy(isCompleted = !data[index].isCompleted)
        }
    }

    override suspend fun delete(item: TodoItem) {
        data.removeIf { it.uid == item.uid }
    }
}
