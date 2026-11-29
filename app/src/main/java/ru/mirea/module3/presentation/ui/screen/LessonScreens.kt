package ru.mirea.module3.presentation.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.mirea.module3.R

data class LearningCard(
    val id: Int,
    val title: String,
    val description: String,
    @DrawableRes val imageResource: Int
)

val learningCards = listOf(
    LearningCard(1, "Kotlin", "Классы, коллекции и функции — основа приложения.", R.drawable.art_code),
    LearningCard(2, "Jetpack Compose", "Интерфейс как функция текущего состояния.", R.drawable.art_layout),
    LearningCard(3, "Material Design", "Единые цвета, типографика и формы компонентов.", R.drawable.art_palette),
    LearningCard(4, "ViewModel", "Состояние экрана отдельно от Activity.", R.drawable.art_code),
    LearningCard(5, "Навигация", "Маршруты и стек переходов между экранами.", R.drawable.art_layout),
    LearningCard(6, "Адаптивность", "Компоновка зависит от ширины доступного окна.", R.drawable.art_palette),
    LearningCard(7, "Архитектура", "Presentation, Domain и Data решают разные задачи.", R.drawable.art_code),
    LearningCard(8, "Тестирование", "Автоматические проверки логики и интерфейса.", R.drawable.art_layout)
)

@Composable
fun LearningListScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("learning_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(learningCards, key = { it.id }) { item ->
            Card(Modifier.fillMaxWidth().testTag("learning_card_${item.id}"),
                shape = MaterialTheme.shapes.medium) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(item.imageResource), contentDescription = item.title,
                        modifier = Modifier.size(104.dp), contentScale = ContentScale.Crop)
                    Column(Modifier.weight(1f).padding(16.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun CounterScreen(count: Int, onIncrement: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("Состояние во ViewModel", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))
        Text(count.toString(), Modifier.testTag("counter_value"),
            style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onIncrement, modifier = Modifier.testTag("counter_add")) {
            Text("Увеличить на 1")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun AdaptiveScreen(widthClass: WindowWidthSizeClass) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Доступная ширина: $widthClass", Modifier.testTag("width_class"),
            style = MaterialTheme.typography.titleMedium)
        when (widthClass) {
            WindowWidthSizeClass.Compact -> Column(
                Modifier.fillMaxWidth().testTag("one_column"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AdaptivePanel("Текст", "Одна колонка для узкого окна.", Modifier.fillMaxWidth())
                AdaptiveImage(Modifier.fillMaxWidth().height(210.dp))
            }
            WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> Row(
                Modifier.fillMaxWidth().testTag("two_columns"),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AdaptivePanel("Текст", "Две колонки: текст слева, изображение справа.", Modifier.weight(1f))
                AdaptiveImage(Modifier.weight(1f).height(240.dp))
            }
            else -> Text("Размер окна не определён")
        }
    }
}

@Composable
private fun AdaptivePanel(title: String, description: String, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(description)
        }
    }
}

@Composable
private fun AdaptiveImage(modifier: Modifier) {
    Card(modifier) {
        Image(painterResource(R.drawable.art_layout), contentDescription = "Адаптивная компоновка",
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    }
}
