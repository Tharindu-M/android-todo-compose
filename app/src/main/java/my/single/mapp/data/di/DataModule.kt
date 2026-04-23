package my.single.mapp.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import my.single.mapp.data.DefaultTodoRepository
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import javax.inject.Inject
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Singleton
    @Binds
    fun bindsTodoRepository(
        todoRepository: DefaultTodoRepository
    ): TodoRepository
}

class FakeTodoRepository @Inject constructor() : TodoRepository {
    override val todos: Flow<List<TodoItem>> = flowOf(fakeTodos)
    override suspend fun add(title: String) = throw NotImplementedError()
    override suspend fun toggleComplete(item: TodoItem) = throw NotImplementedError()
    override suspend fun delete(item: TodoItem) = throw NotImplementedError()
}

val fakeTodos = listOf(
    TodoItem(uid = 1, title = "Buy groceries", isCompleted = false),
    TodoItem(uid = 2, title = "Read a book", isCompleted = true),
    TodoItem(uid = 3, title = "Write code", isCompleted = false),
)
