package my.single.mapp.ui.todo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.single.mapp.data.local.database.TodoItem
import my.single.mapp.ui.theme.MyApplicationTheme

@Composable
fun TodoScreen(
    modifier: Modifier = Modifier,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: TodoViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is TodoUiState.Success -> TodoScreen(
            todos = state.todos,
            onNavigateToAdd = onNavigateToAdd,
            onNavigateToEdit = onNavigateToEdit,
            onToggle = viewModel::toggleTodo,
            onDelete = viewModel::deleteTodo,
            modifier = modifier,
        )

        TodoUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }

        is TodoUiState.Error -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = state.throwable.message ?: "Something went wrong.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
internal fun TodoScreen(
    todos: List<TodoItem>,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onToggle: (TodoItem) -> Unit,
    onDelete: (TodoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Todo",
                )
            }
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
        ) {
            items(todos, key = { it.id }) { todo ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToEdit(todo.id) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = todo.isCompleted,
                        onCheckedChange = { onToggle(todo) },
                    )
                    Text(
                        text = todo.title,
                        modifier = Modifier.weight(1f),
                        style = if (todo.isCompleted) {
                            LocalTextStyle.current.copy(
                                textDecoration = TextDecoration.LineThrough,
                            )
                        } else {
                            LocalTextStyle.current
                        },
                    )
                    IconButton(onClick = { onDelete(todo) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DefaultPreview() {
    MyApplicationTheme {
        TodoScreen(
            todos = listOf(
                TodoItem(id = "00000000-0000-0000-0000-000000000001", title = "Buy groceries", isCompleted = false),
                TodoItem(id = "00000000-0000-0000-0000-000000000002", title = "Read a book", isCompleted = true),
                TodoItem(id = "00000000-0000-0000-0000-000000000003", title = "Write code", isCompleted = false),
            ),
            onNavigateToAdd = {},
            onNavigateToEdit = {},
            onToggle = {},
            onDelete = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 340)
@Composable
private fun PortraitPreview() {
    MyApplicationTheme {
        TodoScreen(
            todos = listOf(
                TodoItem(id = "00000000-0000-0000-0000-000000000001", title = "Buy groceries", isCompleted = false),
                TodoItem(id = "00000000-0000-0000-0000-000000000002", title = "Read a book", isCompleted = true),
            ),
            onNavigateToAdd = {},
            onNavigateToEdit = {},
            onToggle = {},
            onDelete = {},
        )
    }
}
