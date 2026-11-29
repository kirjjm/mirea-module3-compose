package ru.mirea.module3

import android.content.Context
import ru.mirea.module3.data.local.TodoJsonDataSource
import ru.mirea.module3.data.repository.TodoRepositoryImpl
import ru.mirea.module3.domain.usecase.GetTodosUseCase
import ru.mirea.module3.domain.usecase.ToggleTodoUseCase

// Единственное место, где соединяются конкретные реализации слоёв.
class AppContainer(context: Context) {
    private val dataSource = TodoJsonDataSource {
        context.applicationContext.assets.open("todos.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
    private val repository = TodoRepositoryImpl(dataSource)
    val getTodos = GetTodosUseCase(repository)
    val toggleTodo = ToggleTodoUseCase(repository)
}
