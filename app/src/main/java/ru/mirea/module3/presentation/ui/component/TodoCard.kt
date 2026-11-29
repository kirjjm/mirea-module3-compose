package ru.mirea.module3.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ru.mirea.module3.domain.model.TodoItem

@Composable
fun TodoCard(item: TodoItem, onOpen: () -> Unit, onToggle: () -> Unit) {
    Card(onClick = onOpen,
        modifier = Modifier.fillMaxWidth().testTag("todo_${item.id}")) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.isCompleted, onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("todo_checkbox_${item.id}"))
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null)
                Spacer(Modifier.height(6.dp))
                Text(item.description, style = MaterialTheme.typography.bodyMedium)
                Text(if (item.isCompleted) "Выполнено" else "В работе",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
