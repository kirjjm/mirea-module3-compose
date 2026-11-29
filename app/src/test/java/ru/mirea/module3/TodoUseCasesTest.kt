package ru.mirea.module3

import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.mirea.module3.data.local.TodoJsonDataSource
import ru.mirea.module3.data.repository.TodoRepositoryImpl
import ru.mirea.module3.domain.usecase.GetTodosUseCase
import ru.mirea.module3.domain.usecase.ToggleTodoUseCase

class TodoUseCasesTest {
    private fun repository(): TodoRepositoryImpl {
        val source = TodoJsonDataSource {
            requireNotNull(javaClass.classLoader?.getResourceAsStream("todos.json"))
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        return TodoRepositoryImpl(source)
    }

    @Test fun getTodosReturnsThreeTasksFromJson() = runTest {
        val todos = GetTodosUseCase(repository())()
        assertEquals(3, todos.size)
        assertEquals(listOf(1, 2, 3), todos.map { it.id })
        assertEquals("Купить молоко", todos.first().title)
    }

    @Test fun toggleTodoChangesCompletionStatus() = runTest {
        val repository = repository()
        val getTodos = GetTodosUseCase(repository)
        val toggle = ToggleTodoUseCase(repository)
        assertFalse(getTodos().first { it.id == 1 }.isCompleted)
        toggle(1)
        assertTrue(getTodos().first { it.id == 1 }.isCompleted)
        toggle(1)
        assertFalse(getTodos().first { it.id == 1 }.isCompleted)
    }
}
