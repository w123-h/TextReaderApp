package com.example.textreader

import android.net.Uri
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

/**
 * Экран: разметка, выбор файла, история просмотра и состояния (загрузка/текст/ошибка).
 */
class ReaderScreen(private val activity: ComponentActivity) {

    private val openButton: Button
    private val backButton: Button
    private val exitButton: Button
    private val fileNameText: TextView
    private val progressBar: ProgressBar
    private val scrollView: ScrollView
    private val textView: TextView
    private val placeholderText: TextView
    private val errorText: TextView

    private val filePicker = FilePicker(activity)
    private val fileLoader = FileLoader(activity.applicationContext)

    /** Ранее открытые файлы — для кнопки «Назад». */
    private val history = mutableListOf<LoadedFile>()
    private var currentFile: LoadedFile? = null

    init {
        activity.setContentView(R.layout.activity_main)

        openButton = activity.findViewById(R.id.openButton)
        backButton = activity.findViewById(R.id.backButton)
        exitButton = activity.findViewById(R.id.exitButton)
        fileNameText = activity.findViewById(R.id.fileNameText)
        progressBar = activity.findViewById(R.id.progressBar)
        scrollView = activity.findViewById(R.id.scrollView)
        textView = activity.findViewById(R.id.textView)
        placeholderText = activity.findViewById(R.id.placeholderText)
        errorText = activity.findViewById(R.id.errorText)

        val pickFile = { filePicker.open(::onFilePicked) }
        openButton.setOnClickListener { pickFile() }
        placeholderText.setOnClickListener { pickFile() }
        backButton.setOnClickListener { goBack() }
        exitButton.setOnClickListener { closeFile() }

        // Системная кнопка Back работает так же, как кнопка «Назад» на экране.
        activity.onBackPressedDispatcher.addCallback(
            activity,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (currentFile != null || history.isNotEmpty()) {
                        goBack()
                    } else {
                        activity.finish()
                    }
                }
            }
        )
    }

    /** Открыть файл, полученный извне (Intent VIEW). */
    fun openUri(uri: Uri) {
        onFilePicked(uri)
    }

    private fun onFilePicked(uri: Uri?) {
        if (uri == null) return

        activity.lifecycleScope.launch {
            showState(ScreenState.Loading)
            val result = fileLoader.load(uri)

            val state = result.fold(
                onSuccess = { text ->
                    if (TextTools.isBlank(text)) {
                        ScreenState.Error(activity.getString(R.string.error_empty_file))
                    } else {
                        currentFile?.let { history.add(it) }
                        val name = uri.fileName(activity.contentResolver).orEmpty()
                        currentFile = LoadedFile(name, text)
                        ScreenState.Content(text)
                    }
                },
                onFailure = { error ->
                    ScreenState.Error(
                        activity.getString(R.string.error_read, error.message ?: "")
                    )
                }
            )
            showState(state)
        }
    }

    /** Выйти из файла: очистить историю и вернуться к стартовому экрану. */
    private fun closeFile() {
        currentFile = null
        history.clear()
        showPlaceholder()
    }

    /** Вернуться к предыдущему файлу или к стартовому экрану. */
    private fun goBack() {
        if (history.isNotEmpty()) {
            currentFile = history.removeAt(history.lastIndex)
            showState(ScreenState.Content(currentFile!!.text))
        } else {
            currentFile = null
            showPlaceholder()
        }
    }

    private fun showPlaceholder() {
        progressBar.visibility = View.GONE
        scrollView.visibility = View.GONE
        errorText.visibility = View.GONE
        placeholderText.visibility = View.VISIBLE
        updateButtons()
    }

    private fun updateButtons() {
        openButton.text = activity.getString(
            if (currentFile != null) R.string.choose_file else R.string.open_file
        )
        val hasContent = currentFile != null || history.isNotEmpty()
        backButton.visibility = if (hasContent) View.VISIBLE else View.GONE
        exitButton.visibility = if (hasContent) View.VISIBLE else View.GONE

        val name = currentFile?.name.orEmpty()
        fileNameText.text = name
        fileNameText.visibility = if (name.isBlank()) View.GONE else View.VISIBLE
    }

    private fun showState(state: ScreenState) {
        when (state) {
            is ScreenState.Loading -> {
                progressBar.visibility = View.VISIBLE
                openButton.isEnabled = false
                backButton.isEnabled = false
                exitButton.isEnabled = false
                scrollView.visibility = View.GONE
                placeholderText.visibility = View.GONE
                errorText.visibility = View.GONE
                fileNameText.visibility = View.GONE
            }

            is ScreenState.Content -> {
                progressBar.visibility = View.GONE
                openButton.isEnabled = true
                backButton.isEnabled = true
                exitButton.isEnabled = true
                updateButtons()
                placeholderText.visibility = View.GONE
                errorText.visibility = View.GONE
                scrollView.visibility = View.VISIBLE
                textView.setText(TextTools.normalizeLineBreaks(state.text))
                scrollView.post { scrollView.fullScroll(View.FOCUS_UP) }
            }

            is ScreenState.Error -> {
                progressBar.visibility = View.GONE
                openButton.isEnabled = true
                backButton.isEnabled = true
                exitButton.isEnabled = true
                updateButtons()
                scrollView.visibility = View.GONE
                placeholderText.visibility = View.GONE
                errorText.text = state.message
                errorText.visibility = View.VISIBLE
            }
        }
    }
}
