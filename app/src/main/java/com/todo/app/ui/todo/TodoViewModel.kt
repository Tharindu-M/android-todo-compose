package com.todo.app.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.todo.app.data.TodoRepository
import com.todo.app.data.local.database.TodoItem
import com.todo.app.ui.todo.TodoUiState.Error
import com.todo.app.ui.todo.TodoUiState.Loading
import com.todo.app.ui.todo.TodoUiState.Success
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository
) : ViewModel() {

    val uiState: StateFlow<TodoUiState> = todoRepository
        .todos.map<List<TodoItem>, TodoUiState>(::Success)
        .catch { emit(Error(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Loading)

    fun toggleTodo(item: TodoItem) {
        viewModelScope.launch { todoRepository.toggleComplete(item) }
    }

    fun deleteTodo(item: TodoItem) {
        viewModelScope.launch { todoRepository.delete(item) }
    }
}

sealed interface TodoUiState {
    object Loading : TodoUiState
    data class Error(val throwable: Throwable) : TodoUiState
    data class Success(val todos: List<TodoItem>) : TodoUiState
}
