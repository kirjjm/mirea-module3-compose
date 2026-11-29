package ru.mirea.module3.domain.repository

import ru.mirea.module3.domain.model.TodoItem

interface TodoRepository {
    suspend fun getTodos(): List<TodoItem>
    suspend fun toggleTodo(id: Int)
}
