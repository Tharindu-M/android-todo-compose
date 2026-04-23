package my.single.mapp.data

import kotlinx.coroutines.flow.Flow
import my.single.mapp.data.local.database.TodoDao
import my.single.mapp.data.local.database.TodoItem
import javax.inject.Inject

interface TodoRepository {
    val todos: Flow<List<TodoItem>>
    suspend fun add(title: String)
    suspend fun toggleComplete(item: TodoItem)
    suspend fun delete(item: TodoItem)
}

class DefaultTodoRepository @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override val todos: Flow<List<TodoItem>> = todoDao.getTodos()

    override suspend fun add(title: String) {
        todoDao.insertTodo(TodoItem(title = title))
    }

    override suspend fun toggleComplete(item: TodoItem) {
        todoDao.updateTodo(item.copy(isCompleted = !item.isCompleted))
    }

    override suspend fun delete(item: TodoItem) {
        todoDao.deleteTodo(item)
    }
}
