package my.single.mapp.ui.addedit

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.single.mapp.R
import my.single.mapp.ui.theme.MyApplicationTheme

@Composable
fun AddEditTodoScreen(
    todoId: String? = null,
    onNavigateBack: () -> Unit,
    viewModel: AddEditTodoViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(todoId) {
        if (todoId != null) viewModel.loadTodo(todoId)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddEditTodoEvent.NavigateBack -> onNavigateBack()
                is AddEditTodoEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    AddEditTodoScreen(
        todoId = todoId,
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onSave = { viewModel.saveTodo(todoId) },
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEditTodoScreen(
    todoId: String?,
    uiState: AddEditUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onSave: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (todoId == null) stringResource(R.string.add_todo) else stringResource(
                            R.string.edit_todo
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onSave,
                        enabled = !uiState.isLoading && !uiState.isSaving && uiState.title.isNotBlank(),
                    ) { Text(stringResource(R.string.save)) }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            if (uiState.isLoading || uiState.isSaving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.title)) },
                isError = uiState.titleError != null,
                singleLine = true,
            )
            uiState.titleError?.let {
                Spacer(Modifier.height(4.dp))
                Text(text = it)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.description,
                onValueChange = onDescriptionChange,
                label = { Text(stringResource(R.string.description)) },
                minLines = 3,
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun AddTodoPreview() {
    MyApplicationTheme {
        AddEditTodoScreen(
            todoId = null,
            uiState = AddEditUiState(
                title = "",
                description = "",
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onSave = {},
            onTitleChange = {},
            onDescriptionChange = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EditTodoPreview() {
    MyApplicationTheme {
        AddEditTodoScreen(
            todoId = "1",
            uiState = AddEditUiState(
                title = "Sample Todo",
                description = "This is a sample description",
                isLoading = false,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onSave = {},
            onTitleChange = {},
            onDescriptionChange = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingTodoPreview() {
    MyApplicationTheme {
        AddEditTodoScreen(
            todoId = "1",
            uiState = AddEditUiState(
                title = "Sample Todo",
                description = "This is a sample description",
                isLoading = true,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onSave = {},
            onTitleChange = {},
            onDescriptionChange = {},
        )
    }
}
