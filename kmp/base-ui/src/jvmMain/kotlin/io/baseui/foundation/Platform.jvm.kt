package io.baseui.foundation

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.autofill.ContentType

internal actual val isApplePlatform: Boolean = System.getProperty("os.name").orEmpty().startsWith("Mac")

@Composable
internal actual fun screenReaderRuns(): Boolean = false

internal actual fun KeyboardOptions.autofill(type: ContentType?): KeyboardOptions = this

internal actual fun announce(words: String) {}

@androidx.compose.runtime.Composable
internal actual fun rememberClickSound(): () -> Unit = {}
