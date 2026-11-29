package ru.mirea.module3.data.model

import ru.mirea.module3.domain.model.TodoItem

data class TodoItemDto(
    val id: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean
)

// DTO описывает формат файла, доменная модель — данные приложения.
fun TodoItemDto.toDomain() = TodoItem(id, title, description, isCompleted)
