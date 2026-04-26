package com.todo.app.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.todo.app.data.DefaultTodoRepository
import com.todo.app.data.TodoRepository
import com.todo.app.data.local.database.TodoItem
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
