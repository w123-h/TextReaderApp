package com.example.textreader

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Обёртка над системным выбором файла (Storage Access Framework).
 *
 * Раньше здесь был GetContent с подстановочным MIME-типом. Менеджеры файлов
 * часто трактуют его как медиаконтент и не показывают .txt, поэтому просим
 * конкретные типы.
 */
class FilePicker(activity: ComponentActivity) {

    private var onPicked: ((Uri?) -> Unit)? = null

    private val launcher: ActivityResultLauncher<Array<String>> =
        activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            onPicked?.invoke(uri)
        }

    companion object {
        /** Явно перечисляем типы, чтобы в диалоге отображались .txt и .fb2. */
        // "*/*" первым: некоторые провайдеры учитывают только первый тип,
        // из-за чего .txt пропадал, а .md (text/plain) отображался.
        private val TYPES = arrayOf(
            "*/*",
            "text/plain",
            "application/xml",
            "text/xml",
            "application/octet-stream"
        )
    }

    fun open(callback: (Uri?) -> Unit) {
        onPicked = callback            // запомнили, куда вернуть результат
        launcher.launch(TYPES)         // открыли системный выбор документов
    }
}
