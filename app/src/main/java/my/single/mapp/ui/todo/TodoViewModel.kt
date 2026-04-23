package my.single.mapp.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import my.single.mapp.ui.todo.TodoUiState.Error
import my.single.mapp.ui.todo.TodoUiState.Loading
import my.single.mapp.ui.todo.TodoUiState.Success
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository
) : ViewModel() {

    val uiState: StateFlow<TodoUiState> = todoRepository
        .todos.map<List<TodoItem>, TodoUiState>(::Success)
        .catch { emit(Error(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Loading)

    fun addTodo(title: String) {
        viewModelScope.launch { todoRepository.add(title) }
    }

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
