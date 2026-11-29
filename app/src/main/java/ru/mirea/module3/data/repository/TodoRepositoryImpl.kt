package ru.mirea.module3.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ru.mirea.module3.data.local.TodoJsonDataSource
import ru.mirea.module3.data.model.toDomain
import ru.mirea.module3.domain.model.TodoItem
import ru.mirea.module3.domain.repository.TodoRepository

class TodoRepositoryImpl(private val dataSource: TodoJsonDataSource) : TodoRepository {
    private val mutex = Mutex()
    private var cache: List<TodoItem>? = null

    private fun loadedTodos(): List<TodoItem> = cache ?: dataSource.getTodos()
        .map { it.toDomain() }.also { cache = it }

    override suspend fun getTodos(): List<TodoItem> = withContext(Dispatchers.IO) {
        mutex.withLock { loadedTodos().toList() }
    }

    override suspend fun toggleTodo(id: Int) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = loadedTodos()
            require(current.any { it.id == id }) { "Задача $id не найдена" }
            cache = current.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }
}
