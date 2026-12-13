package io.baseui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * The fonts of Telegram for Android, or null where the platform keeps its system font (iOS, as Telegram for iOS; the
 * desktop). Telegram sets its plain text in the phone's own font and brings Roboto for the rest: Medium for everything it
 * calls bold, ExtraBold for its heaviest text, Italic and Medium Italic, and Roboto Mono for code. The owner's decision
 * of 2026-12-14: the library's text is set in Telegram's fonts; its sizes stay Base's.
 */
internal expect val telegramTextFamily: FontFamily?

/** Roboto Mono on Android, as Telegram's code; null elsewhere. */
internal expect val telegramMonoFamily: FontFamily?
