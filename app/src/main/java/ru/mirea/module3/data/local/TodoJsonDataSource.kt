package ru.mirea.module3.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.mirea.module3.data.model.TodoItemDto

// Чтение передано функцией: Android читает assets, unit-тест — тот же JSON из ресурсов.
class TodoJsonDataSource(private val readJson: () -> String) {
    fun getTodos(): List<TodoItemDto> {
        val type = object : TypeToken<List<TodoItemDto>>() {}.type
        return requireNotNull(Gson().fromJson<List<TodoItemDto>>(readJson(), type)) {
            "JSON должен содержать массив задач"
        }
    }
}
