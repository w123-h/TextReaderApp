package com.example.textreader

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.textreader.ui.theme.ReaderColors
import com.example.textreader.ui.theme.ReaderDimens
import kotlinx.coroutines.launch

/**
 * Экран текстового ридера на Jetpack Compose.
 * Вся загрузка — в FileLoader, разбор — в BookParser, текст — в TextTools.
 */
@Composable
fun ReaderApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loader = remember { FileLoader(context.applicationContext) }

    var state by remember { mutableStateOf<ScreenState>(ScreenState.Placeholder) }
    var current by remember { mutableStateOf<LoadedFile?>(null) }
    val history = remember { mutableStateListOf<LoadedFile>() }

    fun load(uri: Uri) {
        scope.launch {
            state = ScreenState.Loading
            val result = loader.load(uri)
            val next = result.fold(
                onSuccess = { text ->
                    if (TextTools.isBlank(text)) {
                        ScreenState.Error(context.getString(R.string.error_empty_file))
                    } else {
                        current?.let { history.add(it) }
                        val name = uri.fileName(context.contentResolver).orEmpty()
                        current = LoadedFile(name, text)
                        ScreenState.Content(text)
                    }
                },
                onFailure = { error ->
                    ScreenState.Error(
                        context.getString(R.string.error_read, error.message ?: "")
                    )
                }
            )
            state = next
        }
    }

    fun goBack() {
        if (history.isNotEmpty()) {
            current = history.removeAt(history.lastIndex)
            state = ScreenState.Content(current!!.text)
        } else {
            current = null
            history.clear()
            state = ScreenState.Placeholder
        }
    }

    fun closeFile() {
        current = null
        history.clear()
        state = ScreenState.Placeholder
    }

    val picker = rememberFilePicker { uri -> if (uri != null) load(uri) }

    // Системная кнопка Back работает так же, как «Назад».
    BackHandler(enabled = current != null || history.isNotEmpty()) { goBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReaderColors.Background)
            .padding(ReaderDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ReaderDimens.Spacing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ReaderDimens.Spacing)
        ) {
            Button(
                onClick = { picker.launch(FileTypes.TYPES) },
                modifier = Modifier
                    .weight(1.4f)
                    .padding(top = ReaderDimens.Spacing),
                enabled = state !is ScreenState.Loading
            ) {
                Text(
                    text = stringResource(
                        if (current != null) R.string.choose_file else R.string.open_file
                    )
                )
            }
            Button(
                onClick = { goBack() },
                modifier = Modifier.padding(top = ReaderDimens.Spacing),
                enabled = (current != null || history.isNotEmpty()) &&
                        state !is ScreenState.Loading
            ) {
                Text(stringResource(R.string.back))
            }
            Button(
                onClick = { closeFile() },
                modifier = Modifier.padding(top = ReaderDimens.Spacing),
                enabled = (current != null || history.isNotEmpty()) &&
                        state !is ScreenState.Loading
            ) {
                Text(stringResource(R.string.exit_file))
            }
        }

        val name = current?.name.orEmpty()
        if (name.isNotBlank()) {
            Text(
                text = name,
                color = ReaderColors.Muted,
                fontSize = ReaderDimens.TextCaption
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (state) {
                is ScreenState.Placeholder -> {
                    Text(
                        text = stringResource(R.string.placeholder),
                        color = ReaderColors.Primary,
                        fontSize = ReaderDimens.TextHint,
                        fontWeight = FontWeight.Medium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { picker.launch(FileTypes.TYPES) }
                            .wrapContentSize(Alignment.Center)
                            .padding(ReaderDimens.PlaceholderPadding)
                    )
                }

                is ScreenState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = ReaderColors.Primary
                    )
                }

                is ScreenState.Content -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = TextTools.normalizeLineBreaks((state as ScreenState.Content).text),
                            color = ReaderColors.Text,
                            fontSize = ReaderDimens.TextBody
                        )
                    }
                }

                is ScreenState.Error -> {
                    Text(
                        text = (state as ScreenState.Error).message,
                        color = ReaderColors.Error,
                        fontSize = ReaderDimens.TextError,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
