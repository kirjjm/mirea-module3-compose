package ru.mirea.module3

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.mirea.module3.navigation.ModuleApp
import ru.mirea.module3.presentation.ui.theme.Module3Theme
import ru.mirea.module3.presentation.viewmodel.CounterViewModel
import ru.mirea.module3.presentation.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    companion object { const val TAG = "Module3Lifecycle" }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Activity создана, restored=${savedInstanceState != null}")
        enableEdgeToEdge()
        val container = (application as Module3Application).container
        setContent {
            Module3Theme {
                val todoViewModel: TodoViewModel = viewModel(
                    factory = TodoViewModel.Factory(container.getTodos, container.toggleTodo)
                )
                val counterViewModel: CounterViewModel = viewModel()
                ModuleApp(calculateWindowSizeClass(this).widthSizeClass,
                    todoViewModel, counterViewModel)
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart: Activity видна") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume: Activity активна") }
    override fun onPause() { Log.d(TAG, "onPause: Activity теряет фокус"); super.onPause() }
    override fun onStop() { Log.d(TAG, "onStop: Activity скрыта"); super.onStop() }
    override fun onDestroy() {
        Log.d(TAG, "onDestroy: Activity уничтожается, changingConfig=$isChangingConfigurations")
        super.onDestroy()
    }
}
