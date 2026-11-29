package ru.mirea.module3.domain.usecase

import ru.mirea.module3.domain.repository.TodoRepository

class GetTodosUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke() = repository.getTodos()
}
