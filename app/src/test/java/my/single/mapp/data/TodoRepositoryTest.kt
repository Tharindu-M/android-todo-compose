package my.single.mapp.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import my.single.mapp.data.local.database.TodoDao
import my.single.mapp.data.local.database.TodoItem
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoRepositoryTest {

    @Test
    fun todos_newItemSaved_itemIsReturned() = runTest {
        val repository = DefaultTodoRepository(FakeTodoDao())

        repository.add("Write tests")

        assertEquals(1, repository.todos.first().size)
    }

    @Test
    fun toggleComplete_existingItem_itemIsUpdated() = runTest {
        val dao = FakeTodoDao()
        val repository = DefaultTodoRepository(dao)
        val item = TodoItem(uid = 1, title = "Write tests", isCompleted = false)

        dao.insertTodo(item)
        repository.toggleComplete(item)

        assertEquals(true, repository.todos.first().single().isCompleted)
    }
}

private class FakeTodoDao : TodoDao {

    private val data = mutableListOf<TodoItem>()

    override fun getTodos(): Flow<List<TodoItem>> = flow { emit(data.toList()) }

    override suspend fun insertTodo(item: TodoItem) {
        data.add(0, item)
    }

    override suspend fun updateTodo(item: TodoItem) {
        val index = data.indexOfFirst { it.uid == item.uid }
        if (index >= 0) data[index] = item
    }

    override suspend fun deleteTodo(item: TodoItem) {
        data.remove(item)
    }

    override suspend fun deleteById(id: Int) {
        data.removeAll { it.uid == id }
    }
}
