package my.single.mapp.ui.todo

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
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
            TodoScreen(FAKE_TODOS, onAdd = {}, onToggle = {}, onDelete = {})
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
    TodoItem(uid = 1, title = "Buy groceries", isCompleted = false),
    TodoItem(uid = 2, title = "Read a book", isCompleted = true),
)
