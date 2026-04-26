/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package my.single.mapp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import my.single.mapp.ui.addedit.AddEditTodoScreen
import my.single.mapp.ui.todo.TodoScreen

@Composable
fun MainNavigation() {

    val backStack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Main> {
                TodoScreen(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateToAdd = { backStack.add(AddTodo) },
                    onNavigateToEdit = { id -> backStack.add(EditTodo(id)) },
                )
            }
            entry<AddTodo> {
                AddEditTodoScreen(onNavigateBack = { backStack.removeLastOrNull() })
            }
            entry<EditTodo> { key ->
                AddEditTodoScreen(
                    todoId = key.id,
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
        }
    )
}
