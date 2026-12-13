package io.baseui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The colors of Telegram for Android that its motion and touch draw with, taken as they are: the light values from its
 * default theme (`ThemeColors.defaultColors`), the dark ones from its Night theme (`night.attheme`). The owner's
 * decision of 2026-12-14: where Telegram's motion paints, it paints Telegram's colors, not Base's.
 */
internal class TelegramPalette(
    /** A pressed row on plain ground: `listSelector`. */
    val listSelector: Color,
    /** A main switch row that is on: `windowBackgroundChecked`. */
    val switchRowOn: Color,
    /** A main switch row that is off: `windowBackgroundUnchecked`. */
    val switchRowOff: Color,
    /** The text of a main switch row: `windowBackgroundCheckText`. */
    val switchRowText: Color,
    /** The ground a swiped chat uncovers: `chats_archiveBackground`. */
    val swipeGround: Color,
    /** The circle of an armed swipe: `chats_archivePinBackground`. */
    val swipeArmed: Color,
    /** The ground and circle of a swipe that deletes: `dialogSwipeRemove`. */
    val swipeRemove: Color,
    /** The icon and label of a swipe: `chats_archiveText`. */
    val swipeText: Color,
    /** A pressed link: `windowBackgroundWhiteLinkSelection`. */
    val linkSelection: Color,
    /** The pill of the picked tab, before its 9%: `glass_tabSelected`. */
    val tabSelected: Color,
    /** The disc of a checked row: `checkbox`. */
    val check: Color,
    /** The mark of a checked row: `checkboxCheck`. */
    val checkMark: Color,
    /** The ring of an empty check: `checkboxDisabled`. */
    val checkEmpty: Color,
    /** The ring that cuts a check out of an avatar: `windowBackgroundWhite`. */
    val checkRing: Color,
) {
    companion object {
        val Light = TelegramPalette(
            listSelector = Color(0x0F000000),
            switchRowOn = Color(0xFF229AF0),
            switchRowOff = Color(0xFF96A2AD),
            switchRowText = Color(0xFFFFFFFF),
            swipeGround = Color(0xFF229AF0),
            swipeArmed = Color(0xFF9FAAB3),
            swipeRemove = Color(0xFFE56555),
            swipeText = Color(0xFFFFFFFF),
            linkSelection = Color(0x3362A9E3),
            tabSelected = Color(0xFF1A91E6),
            check = Color(0xFF5EC245),
            checkMark = Color(0xFFFFFFFF),
            checkEmpty = Color(0xFFB0B9C2),
            checkRing = Color(0xFFFFFFFF),
        )

        // Night sets only some keys; the rest keep the defaults, or the key Telegram falls back to.
        val Dark = TelegramPalette(
            listSelector = Color(0x0DFFFFFF),
            switchRowOn = Color(0xFF2F76AB),
            switchRowOff = Color(0xFF1E1E20),
            switchRowText = Color(0xFFFFFFFF),
            swipeGround = Color(0xFF458AD2),
            swipeArmed = Color(0xFF303030),
            swipeRemove = Color(0xFFE56555),
            swipeText = Color(0xFFFFFFFF),
            linkSelection = Color(0x3D64B5FD),
            // glass_tabSelected falls back to chat_messagePanelSend.
            tabSelected = Color(0xFF229AF0),
            check = Color(0xFF5EC245),
            checkMark = Color(0xFFFFFFFF),
            checkEmpty = Color(0xFFB0B9C2),
            checkRing = Color(0xFF181819),
        )
    }
}

/** Telegram's colors for the current theme: the dark ones when the ground of the theme is dark. */
internal val telegramPalette: TelegramPalette
    @Composable @ReadOnlyComposable
    get() = if (BaseTheme.colors.backgroundPrimary.luminance() < 0.5f) TelegramPalette.Dark else TelegramPalette.Light
