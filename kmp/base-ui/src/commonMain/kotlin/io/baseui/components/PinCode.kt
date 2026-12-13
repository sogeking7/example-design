package io.baseui.components

import androidx.compose.animation.core.keyframes
import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.rememberBaseHaptics
import io.baseui.foundation.BaseHaptic
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.roundedfilled.Error
import io.baseui.foundation.autofill
import io.baseui.foundation.baseIndication
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * Collects a short code, one character per slot: a one-time code, trip PIN or passcode.
 *
 * It accepts a pasted code, and the system offers the code of a new message above the keyboard unless the code is [masked].
 * The slots shrink when they do not fit.
 *
 * @param value the characters entered so far.
 * @param length number of slots, from 4 to 8.
 * @param onComplete called with the code when the last slot is filled.
 * @param masked shows dots instead of characters, for private codes.
 * @param interactionSource gives the pressed and focused look. A focus that a keyboard, a switch or the voice moves here
 *   shows Base's "Focus" look on the next slot until people type, press a key or tap, as in a [TextField].
 * @param placeholder repeated until it fills all slots.
 * @param accept which characters people can enter. Digits by default.
 */
@Composable
public fun PinCode(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 4,
    onComplete: ((String) -> Unit)? = null,
    label: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    masked: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    placeholder: String = "9",
    keyboardType: KeyboardType = KeyboardType.NumberPassword,
    accept: (Char) -> Boolean = { it in '0'..'9' },
) {
    require(length in 4..8) { "length must be from 4 to 8" }
    val strings = BaseTheme.strings
    val c = BaseTheme.colors
    val source = interactionSource
    val focused by source.collectIsFocusedAsState()
    val keyboardFocus = remember { KeyboardFocus() }
    val dimension = size.height
    val contentType = if (masked) ContentType.Password else ContentType.SmsOtpCode
    val verdict = loading || status == FieldStatus.Incomplete || status == FieldStatus.Complete
    // Telegram's passcode: a tap of haptics for each character typed or erased, and on a wrong code a buzz and a spring
    // shake of 12 that goes the other way each time.
    val haptics = rememberBaseHaptics()
    val reduced = BaseTheme.reducedMotion
    val shake = remember { Animatable(0f) }
    var shakeSide by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(status) {
        if (status != FieldStatus.Error) return@LaunchedEffect
        haptics.perform(BaseHaptic.Reject)
        if (reduced) return@LaunchedEffect
        shakeSide = -shakeSide
        shake.snapTo(0f)
        shake.animateTo(0f, BaseMotionSpecs.errorShake(), initialVelocity = -shakeSide * BaseMotionSpecs.CodeShakeShift * 100f)
    }
    FieldFrame(
        label = label,
        modifier = modifier,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        labelWidth = dimension * length + 4.dp * (length - 1),
        labelEnd = if (verdict) ({ FieldVerdict(status, loading, size.icon * 0.5f + 6.dp, c.backgroundTertiary) }) else null,
        gap = 10.dp,
    ) {
        BasicTextField(
            value = TextFieldValue(value, TextRange(value.length)),
            onValueChange = { field ->
                keyboardFocus.on = false
                // People may type the digits of their own script.
                val typed = field.text.map { char -> char.digitToIntOrNull()?.digitToChar() ?: char }
                val next = typed.filter(accept).take(length).joinToString("")
                if (next != value) {
                    haptics.perform(BaseHaptic.Touch)
                    onValueChange(next)
                    if (next.length == length) onComplete?.invoke(next)
                }
            },
            modifier = Modifier.trackKeyboardFocus(keyboardFocus).semantics {
                this.contentType = contentType
                if (masked) password()
                if (status == FieldStatus.Error) error(hint ?: strings.error)
                val slot = strings.slotOf((value.length + 1).coerceAtMost(length), length)
                // On iOS this takes the place of the value, so it has to include it.
                val entered = if (masked) strings.characters(value.length) else value.toList().joinToString(" ")
                stateDescription = if (value.isEmpty() || !isApplePlatform) slot else "$entered, $slot"
            },
            enabled = enabled,
            readOnly = readOnly,
            singleLine = true,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = keyboardType, imeAction = ImeAction.Done)
                .autofill(contentType),
            // The slots draw the characters themselves. This hides them from screen readers too.
            visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
            interactionSource = source,
            cursorBrush = SolidColor(Color.Transparent),
            decorationBox = {
                // A code reads from left to right in every language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.graphicsLayer { translationX = shake.value.dp.toPx() }.clearAndSetSemantics {
                            contentDescription = spokenName(label ?: strings.pinCode, hint, status, strings, loading, readOnly)
                        },
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(length) { index ->
                            // A keyboard focus rings the next slot, or the last one of a full code, so that it never hides.
                            val ring = keyboardFocus.on && index == value.length.coerceAtMost(length - 1)
                            val active = focused && !readOnly && index == value.length && !ring
                            Slot(
                                char = value.getOrNull(index),
                                placeholder = placeholder.ifEmpty { "9" }.let { it[index % it.length] },
                                masked = masked,
                                active = active,
                                keyboardFocused = ring,
                                status = status,
                                size = size,
                                enabled = enabled,
                                readOnly = readOnly,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .size(dimension)
                                    .clip(BaseRadius.medium)
                                    .then(if (enabled && !readOnly) Modifier.indication(source, baseIndication()) else Modifier),
                            )
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun Slot(
    char: Char?,
    placeholder: Char,
    masked: Boolean,
    active: Boolean,
    keyboardFocused: Boolean,
    status: FieldStatus,
    size: FieldSize,
    enabled: Boolean,
    readOnly: Boolean,
    modifier: Modifier,
) {
    val c = BaseTheme.colors
    val (fill, outline) = fieldLook(status, active, enabled, readOnly, keyboardFocused)
    val ink = if (!enabled) c.contentStateDisabled else if (char != null) c.contentPrimary else c.contentTertiary
    Box(
        modifier = modifier
            .clip(BaseRadius.medium)
            .fieldSurface(fill, outline, BaseRadius.medium),
        contentAlignment = Alignment.Center,
    ) {
        // Telegram's code: a character grows from nothing while it rises 20, and shrinks and fades when erased, in 150.
        val last = remember { mutableStateOf(char) }
        if (char != null) last.value = char
        val shown by animateFloatAsState(
            if (char != null) 1f else 0f,
            BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.codeCharacter()),
            label = "character",
        )
        val empty = if (!enabled) c.contentStateDisabled else c.contentTertiary
        val full = if (!enabled) c.contentStateDisabled else c.contentPrimary
        when {
            active -> Cursor(Modifier.align(Alignment.CenterStart).padding(start = 12.dp))
            shown < 1f && masked -> Canvas(Modifier.size(size.icon / 2)) {
                val line = 1.dp.toPx()
                drawCircle(empty, (this.size.width - line) / 2, style = Stroke(line))
            }
            shown < 1f -> Text(placeholder.toString(), color = empty, style = size.text, maxLines = 1)
        }
        val typed = last.value
        if (shown > 0f && typed != null) {
            val coming = char != null
            Box(
                Modifier.graphicsLayer {
                    scaleX = shown
                    scaleY = shown
                    if (coming) translationY = BaseMotionSpecs.CodeCharacterRise.toPx() * (1f - shown) else alpha = shown
                },
            ) {
                if (masked) {
                    Canvas(Modifier.size(size.icon / 2)) { drawCircle(full) }
                } else {
                    Text(typed.toString(), color = full, style = size.label, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun Cursor(modifier: Modifier) {
    // Telegram's cursor: shown 500, hidden 500, without a fade.
    val blink by rememberInfiniteTransition(label = "cursor").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2 * BaseMotionSpecs.CursorBlinkMillis
                1f at 0
                1f at BaseMotionSpecs.CursorBlinkMillis - 1
                0f at BaseMotionSpecs.CursorBlinkMillis
                0f at 2 * BaseMotionSpecs.CursorBlinkMillis
            },
        ),
        label = "alpha",
    )
    Spacer(modifier.size(2.dp, 24.dp).graphicsLayer { alpha = blink }.background(BaseTheme.colors.contentPrimary))
}
