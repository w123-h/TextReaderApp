package com.example.textreader

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Точка входа: создать экран и передать ему управление.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var screen: ReaderScreen

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen = ReaderScreen(this)

        // Если приложение открыто из файлового менеджера — сразу читаем файл.
        intent?.data?.let { screen.openUri(it) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { screen.openUri(it) }
    }
}
