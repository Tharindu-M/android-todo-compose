package my.single.mapp.ui.todo

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import my.single.mapp.data.local.database.TodoItem
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setup() {
        composeTestRule.setContent {
            TodoScreen(FAKE_TODOS, onNavigateToAdd = {}, onNavigateToEdit = {}, onToggle = {}, onDelete = {})
        }
    }

    @Test
    fun firstItem_exists() {
        composeTestRule.onNodeWithText(FAKE_TODOS.first().title).assertExists()
    }

    @Test
    fun completedItem_exists() {
        composeTestRule.onNodeWithText(FAKE_TODOS.find { it.isCompleted }!!.title).assertExists()
    }
}

private val FAKE_TODOS = listOf(
    TodoItem(id = "00000000-0000-0000-0000-000000000001", title = "Buy groceries", isCompleted = false),
    TodoItem(id = "00000000-0000-0000-0000-000000000002", title = "Read a book", isCompleted = true),
)
