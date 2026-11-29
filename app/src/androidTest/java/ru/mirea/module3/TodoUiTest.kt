package ru.mirea.module3

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.mirea.module3.data.local.TodoJsonDataSource
import ru.mirea.module3.data.repository.TodoRepositoryImpl
import ru.mirea.module3.domain.usecase.GetTodosUseCase
import ru.mirea.module3.domain.usecase.ToggleTodoUseCase
import ru.mirea.module3.navigation.ModuleApp
import ru.mirea.module3.presentation.viewmodel.CounterViewModel
import ru.mirea.module3.presentation.viewmodel.TodoViewModel

class TodoUiTest {
    @get:Rule val rule = createComposeRule()

    @Before fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Каждый тест читает настоящий assets/todos.json и получает свой репозиторий.
        val repository = TodoRepositoryImpl(TodoJsonDataSource {
            context.assets.open("todos.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        })
        val factory = TodoViewModel.Factory(GetTodosUseCase(repository), ToggleTodoUseCase(repository))
        rule.setContent {
            val todoVm: TodoViewModel = viewModel(factory = factory)
            val counterVm: CounterViewModel = viewModel()
            ModuleApp(WindowWidthSizeClass.Compact, todoVm, counterVm)
        }
    }

    private fun openTodos() {
        rule.onNodeWithTag("open_Todos").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTag("todo_1").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun allThreeTasksFromJsonAreDisplayed() {
        openTodos()
        rule.onNodeWithText("Купить молоко").assertIsDisplayed()
        rule.onNodeWithText("Позвонить маме").assertIsDisplayed()
        rule.onNodeWithText("Сделать ДЗ по Android").assertIsDisplayed()
        rule.onNodeWithTag("todo_checkbox_1").assertIsOff()
        rule.onNodeWithTag("todo_checkbox_2").assertIsOn()
        rule.onNodeWithTag("todo_checkbox_3").assertIsOff()
    }

    @Test fun checkboxTogglesStatus() {
        openTodos()
        rule.onNodeWithTag("todo_checkbox_1").assertIsOff().performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasTestTag("todo_checkbox_1") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("todo_checkbox_1").assertIsOn().performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasTestTag("todo_checkbox_1") and isOff()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("todo_checkbox_1").assertIsOff()
    }

    @Test fun navigationListDetailList() {
        openTodos()
        rule.onNodeWithTag("todo_1").performClick()
        rule.onNodeWithTag("todo_detail").assertIsDisplayed()
        rule.onNodeWithText("Купить молоко").assertIsDisplayed()
        rule.onNodeWithText("2 литра, обезжиренное").assertIsDisplayed()
        rule.onNodeWithTag("detail_status").assertTextEquals("В работе")
        rule.onNodeWithTag("detail_back").performClick()
        rule.onNodeWithTag("todo_list").assertIsDisplayed()
        rule.onNodeWithTag("todo_1").assertIsDisplayed()
    }
}
