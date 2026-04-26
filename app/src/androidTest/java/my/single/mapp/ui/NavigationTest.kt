package my.single.mapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import my.single.mapp.data.TodoRepository
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class NavigationTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject lateinit var repository: TodoRepository

    @Before
    fun setUp() {
        hiltRule.inject()
        runBlocking { repository.deleteAll() }
    }

    // --- Add flow ---

    @Test
    fun addFlow_newTodoAppearsInList() {
        composeTestRule.onNodeWithContentDescription("Add Todo").performClick()

        composeTestRule.onNodeWithText("Add Todo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Title").performTextInput("Nav test todo")
        composeTestRule.onNodeWithText("Save").performClick()

        composeTestRule.onNodeWithText("Nav test todo").assertIsDisplayed()
    }

    // --- Edit flow ---

    @Test
    fun editFlow_updatedTitleAppearsInList() {
        // Add a todo first so there is something to edit
        composeTestRule.onNodeWithContentDescription("Add Todo").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput("Original title")
        composeTestRule.onNodeWithText("Save").performClick()

        // Tap the row to open Edit screen
        composeTestRule.onNodeWithText("Original title").performClick()
        composeTestRule.onNodeWithText("Edit Todo").assertIsDisplayed()

        // Replace the title in the first text field
        composeTestRule.onNodeWithText("Title").performTextReplacement("Updated title")
        composeTestRule.onNodeWithText("Save").performClick()

        composeTestRule.onNodeWithText("Updated title").assertIsDisplayed()
    }

    // --- Back navigation ---

    @Test
    fun backButton_inAddScreen_returnsToMainScreen() {
        composeTestRule.onNodeWithContentDescription("Add Todo").performClick()
        composeTestRule.onNodeWithText("Add Todo").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        // FAB reappears, confirming we returned to the main list
        composeTestRule.onNodeWithContentDescription("Add Todo").assertIsDisplayed()
    }
}
