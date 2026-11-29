package ru.mirea.module3.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.mirea.module3.domain.model.TodoItem
import ru.mirea.module3.presentation.ui.component.TodoCard
import ru.mirea.module3.presentation.viewmodel.TodoUiState

@Composable
fun TodoListScreen(state: TodoUiState, onOpen: (Int) -> Unit,
                   onToggle: (Int) -> Unit, onRetry: () -> Unit) {
    when (state) {
        TodoUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.testTag("loading"))
        }
        is TodoUiState.Error -> Column(Modifier.padding(24.dp)) {
            Text("Ошибка: ${state.message}")
            Button(onClick = onRetry) { Text("Повторить") }
        }
        is TodoUiState.Content -> LazyColumn(
            Modifier.fillMaxSize().testTag("todo_list"),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Мои задачи", style = MaterialTheme.typography.headlineMedium)
            }
            items(state.todos, key = { it.id }) { item ->
                TodoCard(item, onOpen = { onOpen(item.id) }, onToggle = { onToggle(item.id) })
            }
        }
    }
}

@Composable
fun TodoDetailScreen(item: TodoItem?, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp).testTag("todo_detail"),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        if (item == null) {
            Text("Задача не найдена", style = MaterialTheme.typography.headlineSmall)
        } else {
            Text(item.title, style = MaterialTheme.typography.headlineMedium)
            Text(item.description, style = MaterialTheme.typography.bodyLarge)
            Surface(color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small) {
                Text(if (item.isCompleted) "Выполнено" else "В работе",
                    Modifier.padding(16.dp).testTag("detail_status"))
            }
        }
        Button(onClick = onBack, modifier = Modifier.testTag("detail_back")) { Text("Назад к задачам") }
    }
}
