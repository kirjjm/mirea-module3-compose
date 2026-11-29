package ru.mirea.module3.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mirea.module3.domain.model.TodoItem
import ru.mirea.module3.domain.usecase.GetTodosUseCase
import ru.mirea.module3.domain.usecase.ToggleTodoUseCase

sealed interface TodoUiState {
    data object Loading : TodoUiState
    data class Content(val todos: List<TodoItem>) : TodoUiState
    data class Error(val message: String) : TodoUiState
}

class TodoViewModel(
    private val getTodos: GetTodosUseCase,
    private val toggleTodo: ToggleTodoUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<TodoUiState>(TodoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = TodoUiState.Loading
            updateContent { }
        }
    }

    fun toggle(id: Int) {
        viewModelScope.launch { updateContent { toggleTodo(id) } }
    }

    private suspend fun updateContent(action: suspend () -> Unit) {
        try {
            action()
            _uiState.value = TodoUiState.Content(getTodos())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            _uiState.value = TodoUiState.Error(error.message ?: "Не удалось загрузить задачи")
        }
    }

    class Factory(
        private val getTodos: GetTodosUseCase,
        private val toggleTodo: ToggleTodoUseCase
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TodoViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return TodoViewModel(getTodos, toggleTodo) as T
        }
    }
}
