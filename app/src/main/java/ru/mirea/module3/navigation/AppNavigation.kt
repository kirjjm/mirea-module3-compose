package ru.mirea.module3.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import ru.mirea.module3.presentation.ui.screen.*
import ru.mirea.module3.presentation.ui.theme.Module3Theme
import ru.mirea.module3.presentation.viewmodel.CounterViewModel
import ru.mirea.module3.presentation.viewmodel.TodoUiState
import ru.mirea.module3.presentation.viewmodel.TodoViewModel

data class Lesson(val title: String, val subtitle: String, val route: String)

private val lessons = listOf(
    Lesson("1 · Прокручиваемый список", "LazyColumn, data class, Card, Image", "Cards"),
    Lesson("4 · Состояние во ViewModel", "Счётчик переживает поворот экрана", "Counter"),
    Lesson("5 · Навигация", "Home → Details → назад", "Details"),
    Lesson("6 · Адаптивный интерфейс", "Одна или две колонки по ширине окна", "Adaptive"),
    Lesson("7–8 · Список задач", "Clean Architecture, JSON и тесты", "Todos")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleApp(widthClass: WindowWidthSizeClass, todoViewModel: TodoViewModel,
              counterViewModel: CounterViewModel) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "Home"
    val state by todoViewModel.uiState.collectAsStateWithLifecycle()

    Module3Theme {
        Scaffold(topBar = {
            TopAppBar(title = { Text(if (route == "Home") "Модуль 3 · Compose" else
                lessons.find { it.route == route }?.title ?: "Подробности задачи",
                style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    if (route != "Home") TextButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.testTag("navigate_back")
                    ) { Text("Назад") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer))
        }) { padding ->
            NavHost(navController, startDestination = "Home",
                modifier = Modifier.padding(padding).fillMaxSize()) {
                composable("Home") {
                    LazyColumn(Modifier.fillMaxSize().testTag("home"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Text("От списка к архитектуре", style = MaterialTheme.typography.headlineMedium)
                            Text("Практические задания 1–8", style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(8.dp))
                        }
                        items(lessons, key = { it.route }) { lesson ->
                            Card(onClick = { navController.navigate(lesson.route) },
                                modifier = Modifier.fillMaxWidth().testTag("open_${lesson.route}")) {
                                Column(Modifier.padding(18.dp)) {
                                    Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(lesson.subtitle, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                composable("Cards") { LearningListScreen() }
                composable("Counter") {
                    CounterScreen(counterViewModel.count, counterViewModel::increment)
                }
                composable("Details") {
                    Column(Modifier.padding(24.dp).testTag("navigation_details"),
                        verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("Экран Details", style = MaterialTheme.typography.headlineMedium)
                        Text("Переход из Home выполнен через navController.navigate(\"Details\").")
                        Button(onClick = { navController.popBackStack() },
                            modifier = Modifier.testTag("details_back")) { Text("Вернуться на Home") }
                    }
                }
                composable("Adaptive") { AdaptiveScreen(widthClass) }
                composable("Todos") {
                    TodoListScreen(state, onOpen = { navController.navigate("Todo/$it") },
                        onToggle = todoViewModel::toggle, onRetry = todoViewModel::load)
                }
                composable("Todo/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { backEntry ->
                    val id = backEntry.arguments?.getInt("id")
                    val item = (state as? TodoUiState.Content)?.todos?.find { it.id == id }
                    TodoDetailScreen(item, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
