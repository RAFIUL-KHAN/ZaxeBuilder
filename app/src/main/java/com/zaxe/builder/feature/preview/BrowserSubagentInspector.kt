package com.zaxe.builder.feature.preview

import android.webkit.JavascriptInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BrowserSubagentInspector {
    private val _consoleErrors = MutableStateFlow<List<String>>(emptyList())
    val consoleErrors: StateFlow<List<String>> = _consoleErrors.asStateFlow()

    inner class ConsoleErrorBridge {
        @JavascriptInterface
        fun onConsoleError(message: String) {
            _consoleErrors.update { it + "[Console Error] $message" }
        }
    }

    fun clearErrors() {
        _consoleErrors.value = emptyList()
    }
}
