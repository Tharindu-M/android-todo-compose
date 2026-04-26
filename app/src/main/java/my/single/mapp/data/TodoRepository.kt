package my.single.mapp.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import my.single.mapp.data.di.AppDispatchers
import my.single.mapp.data.di.Dispatcher
import my.single.mapp.data.local.database.TodoDao
import my.single.mapp.data.local.database.TodoItem
import javax.inject.Inject

interface TodoRepository {
    val todos: Flow<List<TodoItem>>
    fun observeTodo(id: String): Flow<TodoItem?>
    suspend fun getTodo(id: String): TodoItem?
    suspend fun add(title: String)
    suspend fun saveTodo(todo: TodoItem)
    suspend fun addAll(items: List<TodoItem>)
    suspend fun toggleComplete(item: TodoItem)
    suspend fun updateComplete(id: String, isCompleted: Boolean)
    suspend fun delete(item: TodoItem)
    suspend fun deleteById(id: String)
    suspend fun clearCompleted()
    suspend fun deleteAll()
}

class DefaultTodoRepository @Inject constructor(
    private val todoDao: TodoDao,
    @param:Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : TodoRepository {

    override val todos: Flow<List<TodoItem>> = todoDao.getTodos()

    override fun observeTodo(id: String): Flow<TodoItem?> = todoDao.observeTodoById(id)

    override suspend fun getTodo(id: String): TodoItem? = withContext(ioDispatcher) {
        todoDao.getTodoById(id)
    }

    override suspend fun add(title: String) {
        if (title.isBlank()) return

        withContext(ioDispatcher) {
            todoDao.upsert(TodoItem(title = title))
        }
    }

    override suspend fun saveTodo(todo: TodoItem) = withContext(ioDispatcher) {
        todoDao.upsert(todo)
    }

    override suspend fun addAll(items: List<TodoItem>) = withContext(ioDispatcher) {
        todoDao.upsertAll(items)
    }

    override suspend fun toggleComplete(item: TodoItem) = withContext(ioDispatcher) {
        todoDao.upsert(item.copy(isCompleted = !item.isCompleted))
    }

    override suspend fun updateComplete(id: String, isCompleted: Boolean) =
        withContext(ioDispatcher) {
            todoDao.updateCompleted(id, isCompleted)
        }

    override suspend fun delete(item: TodoItem) = withContext(ioDispatcher) {
        todoDao.deleteTodo(item)
    }

    override suspend fun deleteById(id: String) = withContext(ioDispatcher) {
        todoDao.deleteById(id)
    }

    override suspend fun clearCompleted() = withContext(ioDispatcher) {
        todoDao.deleteCompleted()
    }

    override suspend fun deleteAll() = withContext(ioDispatcher) {
        todoDao.deleteAll()
    }
}
