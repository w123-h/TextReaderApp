package com.example.textreader

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable

/**
 * Выбор файла через Storage Access Framework в стиле Compose.
 */
object FileTypes {
    // "*/*" первым: некоторые провайдеры учитывают только первый тип.
    val TYPES = arrayOf(
        "*/*",
        "text/plain",
        "application/xml",
        "text/xml",
        "application/octet-stream"
    )
}

@Composable
fun rememberFilePicker(onPicked: (Uri?) -> Unit): ActivityResultLauncher<Array<String>> =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onPicked)
