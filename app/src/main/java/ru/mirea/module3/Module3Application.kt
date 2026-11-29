package ru.mirea.module3

import android.app.Application

class Module3Application : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
