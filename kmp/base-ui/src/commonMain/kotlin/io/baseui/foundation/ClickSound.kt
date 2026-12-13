package io.baseui.foundation

import androidx.compose.runtime.Composable

/**
 * The system's click sound, as every tap in Telegram for Android makes it: its views click through Android's
 * `performClick`, which plays it when the phone's touch sounds are on. Compose does not, so the library plays it itself.
 * Silent where the platform has no such sound, and when the user turned touch sounds off.
 */
@Composable
internal expect fun rememberClickSound(): () -> Unit

/** [onClick] with the system's click sound before it, as [rememberClickSound]. */
@Composable
internal fun withClickSound(onClick: () -> Unit): () -> Unit {
    val sound = rememberClickSound()
    return { sound(); onClick() }
}
