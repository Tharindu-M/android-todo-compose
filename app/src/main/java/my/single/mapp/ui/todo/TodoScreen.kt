package my.single.mapp.ui.todo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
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
    viewModel: TodoViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is TodoUiState.Success -> TodoScreen(
            todos = state.todos,
            onAdd = viewModel::addTodo,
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
    onAdd: (title: String) -> Unit,
    onToggle: (TodoItem) -> Unit,
    onDelete: (TodoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        var titleInput by remember { mutableStateOf("") }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                modifier = Modifier.weight(1f),
                value = titleInput,
                onValueChange = { titleInput = it },
                placeholder = { Text("New todo…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (titleInput.isNotBlank()) onAdd(titleInput.trim())
                        titleInput = ""
                    }
                ),
            )
            Button(
                modifier = Modifier.width(80.dp),
                enabled = titleInput.isNotBlank(),
                onClick = {
                    onAdd(titleInput.trim())
                    titleInput = ""
                },
            ) {
                Text("Add")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            items(todos, key = { it.id }) { todo ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
            onAdd = {},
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
            onAdd = {},
            onToggle = {},
            onDelete = {},
        )
    }
}
