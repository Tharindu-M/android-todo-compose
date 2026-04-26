package my.single.mapp.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import javax.inject.Inject

data class AddEditUiState(
    val title: String = "",
    val description: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val titleError: String? = null,
    val errorMessage: String? = null,
)

sealed interface AddEditTodoEvent {
    data object NavigateBack : AddEditTodoEvent
    data class ShowMessage(val message: String) : AddEditTodoEvent
}

@HiltViewModel
class AddEditTodoViewModel @Inject constructor(
    private val todoRepository: TodoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()
    private val _events = Channel<AddEditTodoEvent>(capacity = Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var originalItem: TodoItem? = null

    fun loadTodo(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val item = todoRepository.getTodo(id)
                if (item == null) {
                    originalItem = null
                    val message = "Todo not found."
                    _uiState.update {
                        it.copy(
                            title = "",
                            description = "",
                            isLoading = false,
                            titleError = null,
                            errorMessage = message,
                        )
                    }
                    _events.send(AddEditTodoEvent.ShowMessage(message))
                    return@launch
                }

                originalItem = item
                _uiState.update {
                    it.copy(
                        title = item.title,
                        description = item.description,
                        isLoading = false,
                        titleError = null,
                        errorMessage = null,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (throwable: Throwable) {
                originalItem = null
                val message = throwable.message ?: "Unable to load todo."
                _uiState.update {
                    it.copy(
                        title = "",
                        description = "",
                        isLoading = false,
                        titleError = null,
                        errorMessage = message,
                    )
                }
                _events.send(AddEditTodoEvent.ShowMessage(message))
            }
        }
    }

    fun onTitleChange(title: String) = _uiState.update {
        it.copy(
            title = title,
            titleError = null,
        )
    }

    fun onDescriptionChange(description: String) = _uiState.update { it.copy(description = description) }

    fun saveTodo(todoId: String?) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isLoading || state.isSaving) return@launch

            val trimmedTitle = state.title.trim()
            val trimmedDescription = state.description.trim()

            if (trimmedTitle.isBlank()) {
                _uiState.update { it.copy(titleError = "Title can't be blank.") }
                _events.send(AddEditTodoEvent.ShowMessage("Enter a title before saving."))
                return@launch
            }

            if (todoId != null && originalItem == null) {
                val message = state.errorMessage ?: "Todo not found."
                _uiState.update { it.copy(errorMessage = message) }
                _events.send(AddEditTodoEvent.ShowMessage(message))
                return@launch
            }

            _uiState.update {
                it.copy(
                    title = trimmedTitle,
                    description = trimmedDescription,
                    isSaving = true,
                    titleError = null,
                    errorMessage = null,
                )
            }

            try {
                val todo = if (todoId != null) {
                    checkNotNull(originalItem)
                        .copy(title = trimmedTitle, description = trimmedDescription)
                } else {
                    TodoItem(title = trimmedTitle, description = trimmedDescription)
                }
                todoRepository.saveTodo(todo)
                _uiState.update { it.copy(isSaving = false) }
                _events.send(AddEditTodoEvent.NavigateBack)
            } catch (exception: CancellationException) {
                throw exception
            } catch (throwable: Throwable) {
                val message = throwable.message ?: "Unable to save todo."
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = message,
                    )
                }
                _events.send(AddEditTodoEvent.ShowMessage(message))
            }
        }
    }
}
