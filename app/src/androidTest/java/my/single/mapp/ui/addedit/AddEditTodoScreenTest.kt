package my.single.mapp.ui.addedit

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import my.single.mapp.data.TodoRepository
import my.single.mapp.data.local.database.TodoItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddEditTodoScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // --- Loading state ---

    @Test
    fun loadingState_showsLinearProgressIndicator() {
        val repo = FakeRepository(blockLoad = true)
        val item = TodoItem(title = "Pending item")
        repo.upsertForTest(item)
        val viewModel = AddEditTodoViewModel(repo)

        // Dispatchers.Main.immediate (used by viewModelScope) runs the coroutine body
        // eagerly on the main thread until the first suspension point (loadGate.await()),
        // so isLoading = true is already set when runOnUiThread returns.
        composeTestRule.runOnUiThread { viewModel.loadTodo(item.id) }

        composeTestRule.setContent {
            AddEditTodoScreen(todoId = item.id, onNavigateBack = {}, viewModel = viewModel)
        }

        composeTestRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo.Indeterminate,
            )
        ).assertExists()
    }

    // --- Save button state ---

    @Test
    fun saveButton_disabledWhenTitleIsEmpty() {
        val viewModel = AddEditTodoViewModel(FakeRepository())
        composeTestRule.setContent {
            AddEditTodoScreen(
                todoId = null,
                onNavigateBack = {},
                viewModel = viewModel,
            )
        }
        composeTestRule.onNodeWithText("Save").assertIsNotEnabled()
    }

    @Test
    fun saveButton_enabledAfterTypingTitle() {
        val viewModel = AddEditTodoViewModel(FakeRepository())
        composeTestRule.setContent {
            AddEditTodoScreen(
                todoId = null,
                onNavigateBack = {},
                viewModel = viewModel,
            )
        }
        composeTestRule.onNodeWithText("Title").performTextInput("Some text")
        composeTestRule.onNodeWithText("Save").assertIsEnabled()
    }

    // --- Input persistence ---

    @Test
    fun typingInTitleField_updatesDisplayedText() {
        val viewModel = AddEditTodoViewModel(FakeRepository())
        composeTestRule.setContent {
            AddEditTodoScreen(
                todoId = null,
                onNavigateBack = {},
                viewModel = viewModel,
            )
        }
        composeTestRule.onNodeWithText("Title").performTextInput("My new todo")
        composeTestRule.onNodeWithText("My new todo").assertExists()
    }

    @Test
    fun titleError_isRenderedWhenProvidedByState() {
        composeTestRule.setContent {
            AddEditTodoScreen(
                todoId = null,
                uiState = AddEditUiState(titleError = "Title can't be blank."),
                snackbarHostState = androidx.compose.material3.SnackbarHostState(),
                onNavigateBack = {},
                onSave = {},
                onTitleChange = {},
                onDescriptionChange = {},
            )
        }

        composeTestRule.onNodeWithText("Title can't be blank.").assertExists()
    }
}

private class FakeRepository(blockLoad: Boolean = false) : TodoRepository {

    private val data = MutableStateFlow<List<TodoItem>>(emptyList())

    private val loadGate = CompletableDeferred<Unit>().also { if (!blockLoad) it.complete(Unit) }

    fun upsertForTest(item: TodoItem) {
        val current = data.value.toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(item)
        data.value = current
    }

    override val todos: Flow<List<TodoItem>> get() = data
    override fun observeTodo(id: String): Flow<TodoItem?> = data.map { it.firstOrNull { item -> item.id == id } }
    override suspend fun getTodo(id: String): TodoItem? { loadGate.await(); return data.value.firstOrNull { it.id == id } }
    override suspend fun saveTodo(todo: TodoItem) { upsertForTest(todo) }
    override suspend fun add(title: String) { upsertForTest(TodoItem(title = title)) }
    override suspend fun addAll(items: List<TodoItem>) { items.forEach { upsertForTest(it) } }
    override suspend fun toggleComplete(item: TodoItem) { upsertForTest(item.copy(isCompleted = !item.isCompleted)) }
    override suspend fun updateComplete(id: String, isCompleted: Boolean) {
        data.value = data.value.map { if (it.id == id) it.copy(isCompleted = isCompleted) else it }
    }
    override suspend fun delete(item: TodoItem) { data.value = data.value.filterNot { it.id == item.id } }
    override suspend fun deleteById(id: String) { data.value = data.value.filterNot { it.id == id } }
    override suspend fun clearCompleted() { data.value = data.value.filterNot { it.isCompleted } }
    override suspend fun deleteAll() { data.value = emptyList() }
}
