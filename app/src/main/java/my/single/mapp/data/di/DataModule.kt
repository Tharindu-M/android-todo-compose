package my.single.mapp.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import my.single.mapp.data.DefaultTodoRepository
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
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
