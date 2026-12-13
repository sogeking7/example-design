package io.baseui.components

import io.baseui.foundation.rememberBaseHaptics
import io.baseui.foundation.BaseHaptic
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import io.baseui.foundation.singleTouch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.snap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Search
import com.composables.icons.materialsymbols.rounded.Visibility
import com.composables.icons.materialsymbols.rounded.Visibility_off
import com.composables.icons.materialsymbols.roundedfilled.Cancel
import com.composables.icons.materialsymbols.roundedfilled.Check_circle
import io.baseui.foundation.autofill
import io.baseui.foundation.baseClickable
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.leftToRight
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * Lets people enter and edit text.
 *
 * ```
 * TextField(
 *     value = email,
 *     onValueChange = { email = it },
 *     label = "Email",
 *     placeholder = "name@example.com",
 *     hint = if (valid) null else "Enter a valid email",
 *     status = if (valid) FieldStatus.None else FieldStatus.Error,
 * )
 * ```
 *
 * @param label give a field a label, as Base advises; search and message fields may go without. Add "(optional)" or
 *   "(required)" to it, whichever is less common.
 * @param placeholder example of the expected content. It disappears on typing, so keep instructions in [hint].
 * @param hint help below the field, or the validation message.
 * @param leading an [Icon] or short text, such as a currency sign.
 * @param trailing an [Icon], short text or a small action.
 * @param readOnly people can focus and copy the content, but not change it.
 * @param loading shows a spinner at the end.
 * @param maxLength shows a character count, which turns red above this length. Say what to do about it in [hint].
 * @param enforceLimit refuses input beyond [maxLength] in place of only counting it.
 * @param clearable shows a button that empties the field while people type.
 * @param minLines more than 1 makes a [TextArea].
 * @param interactionSource gives the pressed and focused look. A focus that a keyboard, a switch or the voice moves here
 *   shows Base's "Focus" look (blue outline, gray fill) until people type, press a key or tap; any other focus shows "Active".
 * @param contentType what the field is for, so that the system can fill it in: `ContentType.EmailAddress`.
 * @param contentDescription name for screen readers when there is no visible [label].
 */
@Composable
public fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    maxLength: Int? = null,
    enforceLimit: Boolean = false,
    singleLine: Boolean = true,
    clearable: Boolean = singleLine,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = BaseRadius.medium,
    contentType: ContentType? = null,
    contentDescription: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val strings = BaseTheme.strings
    val c = BaseTheme.colors
    val focused by interactionSource.collectIsFocusedAsState()
    val keyboardFocus = remember { KeyboardFocus() }
    val name = label ?: contentDescription
    val spokenHint = hint ?: LocalFieldHint.current
    val text = if (contentType in Numbers) size.text.leftToRight() else size.text
    // The dots of a hidden text would touch each other.
    val spacing = if (visualTransformation is PasswordVisualTransformation) 0.25.em else text.letterSpacing
    // Telegram's field error (its login and sign-up fields): a keyboard tap and a spring shake of 3.5 when the field
    // turns to an error.
    val haptics = rememberBaseHaptics()
    val reduced = BaseTheme.reducedMotion
    val shake = remember { Animatable(0f) }
    var wasError by remember { mutableStateOf(status == FieldStatus.Error) }
    LaunchedEffect(status) {
        val now = status == FieldStatus.Error
        val turned = now && !wasError
        wasError = now
        if (!turned) return@LaunchedEffect
        haptics.perform(BaseHaptic.Touch)
        if (reduced) return@LaunchedEffect
        shake.snapTo(0f)
        shake.animateTo(0f, BaseMotionSpecs.errorShake(), initialVelocity = -BaseMotionSpecs.FieldShakeShift * 100f)
    }
    FieldFrame(
        label = label,
        modifier = modifier.graphicsLayer { translationX = shake.value.dp.toPx() },
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        counter = maxLength?.let { "${value.length}/$it" },
        overLimit = maxLength != null && value.length > maxLength,
    ) {
        BasicTextField(
            value = value,
            onValueChange = { next ->
                keyboardFocus.on = false
                val room = if (enforceLimit && maxLength != null) maxOf(maxLength, value.length) else Int.MAX_VALUE
                // A long paste fills up what is left. Anything else that does not fit changes nothing.
                if (next.length <= room) onValueChange(next) else if (next.startsWith(value)) onValueChange(next.take(room).dropLastWhile { it.isHighSurrogate() })
            },
            modifier = Modifier.fillMaxWidth().trackKeyboardFocus(keyboardFocus).semantics {
                if (contentType != null) this.contentType = contentType
                if (status == FieldStatus.Error) error(spokenHint ?: strings.error)
            },
            enabled = enabled,
            readOnly = readOnly,
            textStyle = text.copy(color = if (enabled) c.contentPrimary else c.contentStateDisabled, letterSpacing = spacing),
            keyboardOptions = keyboardOptions.autofill(contentType),
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            // Base's "Focus" picture has no cursor. It comes back with the first key.
            cursorBrush = SolidColor(if (keyboardFocus.on) Color.Transparent else c.contentPrimary),
            decorationBox = { input ->
                FieldContainer(
                    size = size,
                    status = status,
                    focused = focused,
                    enabled = enabled,
                    readOnly = readOnly,
                    loading = loading,
                    multiline = !singleLine,
                    interactionSource = interactionSource,
                    shape = shape,
                    keyboardFocused = keyboardFocus.on,
                    vertical = if (minLines > 1) 16.dp else size.vertical,
                    // A child of the edit field: on Android, a name on the field itself would replace what people typed.
                    modifier = Modifier.semantics {
                        this.contentDescription = spokenName(name ?: placeholder, spokenHint, status, strings, loading, readOnly)
                    },
                    leading = leading,
                    trailing = {
                        // Telegram's clear button: it widens from nothing while it turns from 45°, in 180, and back.
                        val clear = clearable && focused && value.isNotEmpty() && enabled && !readOnly
                        val shown by animateFloatAsState(
                            if (clear) 1f else 0f,
                            if (BaseTheme.reducedMotion) snap() else BaseMotionSpecs.clearButton(),
                            label = "clear",
                        )
                        if (clear || shown > 0f) {
                            Box(
                                Modifier
                                    .graphicsLayer {
                                        alpha = shown
                                        scaleX = shown
                                        rotationZ = 45f * (1f - shown)
                                    }
                                    .clip(CircleShape)
                                    .then(if (clear) Modifier.baseClickable(null, role = Role.Button) { onValueChange("") } else Modifier),
                            ) {
                                Icon(MaterialSymbols.RoundedFilled.Cancel, contentDescription = if (clear) strings.clear else null)
                            }
                        }
                        trailing?.invoke()
                    },
                ) {
                    // Empty text can measure taller than filled text. A fixed height keeps the field from jumping on typing.
                    val line = with(LocalDensity.current) { size.text.lineHeight.toDp() }
                    Box(Modifier.fillMaxWidth().then(if (singleLine) Modifier.height(line) else Modifier)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                modifier = if (name == null || name == placeholder) Modifier.clearAndSetSemantics {} else Modifier,
                                color = if (enabled) c.contentTertiary else c.contentStateDisabled,
                                style = size.text,
                                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        input()
                    }
                }
            },
        )
    }
}

/** The hint of a field that is made of several, for the [TextField] inside to say. */
internal val LocalFieldHint: ProvidableCompositionLocal<String?> = compositionLocalOf { null }

/** A [TextField] for longer text, such as feedback or delivery instructions. It grows with its content. */
@Composable
public fun TextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    maxLength: Int? = null,
    enforceLimit: Boolean = false,
    clearable: Boolean = true,
    minLines: Int = 2,
    maxLines: Int = Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        readOnly = readOnly,
        maxLength = maxLength,
        enforceLimit = enforceLimit,
        singleLine = false,
        clearable = clearable,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
    )
}

/**
 * A [TextField] that starts a search. It has fully rounded ends.
 *
 * @param interactionSource gives the pressed and focused look, as in a [TextField].
 */
@Composable
public fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = BaseTheme.strings.search,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    onSearch: (() -> Unit)? = null,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        size = size,
        enabled = enabled,
        loading = loading,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                // The results are below the keyboard.
                keyboard?.hide()
                onSearch?.invoke()
            },
        ),
        shape = BaseRadius.pill,
        interactionSource = interactionSource,
        contentDescription = placeholder,
        leading = { Icon(MaterialSymbols.Rounded.Search, contentDescription = null) },
    )
}

/**
 * A [TextField] that masks its content, with a button to reveal it.
 *
 * @param readOnly people can focus the field and reveal the password, but not change it.
 * @param loading shows a spinner at the end, after the button.
 * @param masked shows dots (Base's "Masked") or the text as typed (Base's "Default"). The button switches between them.
 * @param onMaskedChange called by the button with the new [masked]. Without it the field keeps the choice itself, starting
 *   from [masked].
 * @param contentType use `ContentType.NewPassword` where people choose one, so that the system can suggest a strong one.
 * @param interactionSource gives the pressed and focused look, as in a [TextField].
 */
@Composable
public fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    masked: Boolean = true,
    onMaskedChange: ((Boolean) -> Unit)? = null,
    contentType: ContentType = ContentType.Password,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    showLabel: String = BaseTheme.strings.showPassword,
    hideLabel: String = BaseTheme.strings.hidePassword,
) {
    var own by remember(masked) { mutableStateOf(masked) }
    val hidden = if (onMaskedChange != null) masked else own
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        readOnly = readOnly,
        loading = loading,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
        visualTransformation = if (hidden) PasswordVisualTransformation('●') else VisualTransformation.None,
        interactionSource = interactionSource,
        contentType = contentType,
        trailing = {
            Box(
                Modifier.clip(CircleShape).baseClickable(null, enabled, Role.Button) {
                    if (onMaskedChange != null) onMaskedChange(!hidden) else own = !own
                },
            ) {
                Icon(if (hidden) MaterialSymbols.Rounded.Visibility else MaterialSymbols.Rounded.Visibility_off, if (hidden) showLabel else hideLabel)
            }
        },
    )
}

/**
 * The box around the content of an input, with its fill, outline and states. Shared by all fields.
 *
 * @param verdictFirst puts the icon of the [status] before [trailing] in place of after it.
 * @param keyboardFocused Base's "Focus" in place of "Active", see [fieldLook].
 */
@Composable
internal fun FieldContainer(
    size: FieldSize,
    status: FieldStatus,
    focused: Boolean,
    enabled: Boolean,
    readOnly: Boolean,
    loading: Boolean,
    multiline: Boolean,
    interactionSource: MutableInteractionSource,
    shape: Shape,
    modifier: Modifier = Modifier,
    vertical: Dp = size.vertical,
    verdictFirst: Boolean = false,
    keyboardFocused: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val (fill, outline) = fieldLook(status, focused, enabled, readOnly, keyboardFocused)
    ProvideContentStyle(if (enabled) c.contentPrimary else c.contentStateDisabled, size.label) {
        CompositionLocalProvider(LocalIconSize provides size.icon) {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .fieldSurface(fill, outline, shape)
                    .then(if (enabled && !readOnly && !focused) Modifier.indication(interactionSource, baseIndication()) else Modifier)
                    .padding(horizontal = 16.dp, vertical = vertical),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically,
            ) {
                leading?.invoke()
                Box(Modifier.weight(1f), contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart) { content() }
                val verdict = @Composable { FieldVerdict(status, loading, size.icon, track = if (fill == c.backgroundPrimary) c.backgroundTertiary else c.backgroundPrimary) }
                if (verdictFirst) verdict()
                trailing?.invoke()
                if (!verdictFirst) verdict()
            }
        }
    }
}

/**
 * The spinner or icon that says how far a field is. [spokenName] has the words for it.
 *
 * Base's text names `circle_x` for an incomplete field, while its pictures show "!". The library follows the text.
 */
@Composable
internal fun FieldVerdict(status: FieldStatus, loading: Boolean, size: Dp, track: Color) {
    val c = BaseTheme.colors
    when {
        loading -> SpinnerRing(Modifier, size, size / 8, c.contentAccent, track)
        status == FieldStatus.Incomplete -> Icon(MaterialSymbols.RoundedFilled.Cancel, null, size = size, tint = c.contentNegative)
        status == FieldStatus.Complete -> Icon(MaterialSymbols.RoundedFilled.Check_circle, null, size = size, tint = c.contentPositive)
    }
}

/**
 * A field that opens something to choose from instead of taking text. Shared by [Select] and [DatePicker].
 *
 * Screen readers read it as one button: the name, then [valueText].
 */
@Composable
internal fun PickerField(
    label: String?,
    modifier: Modifier,
    hint: String?,
    status: FieldStatus,
    size: FieldSize,
    enabled: Boolean,
    open: Boolean,
    onClick: () -> Unit,
    valueText: String,
    trailing: @Composable () -> Unit,
    popup: @Composable () -> Unit,
    actions: List<CustomAccessibilityAction> = emptyList(),
    loading: Boolean = false,
    readOnly: Boolean = false,
    vertical: Dp? = null,
    interactionSource: MutableInteractionSource? = null,
    value: @Composable () -> Unit,
) {
    val strings = BaseTheme.strings
    val own = remember { MutableInteractionSource() }
    val source = interactionSource ?: own
    val focus = LocalFocusManager.current
    FieldFrame(label, modifier, hint, status, size, enabled) {
        Box {
            FieldContainer(
                size = size,
                status = status,
                focused = open,
                enabled = enabled,
                readOnly = readOnly,
                loading = loading,
                multiline = false,
                interactionSource = source,
                shape = BaseRadius.medium,
                vertical = vertical ?: size.vertical,
                modifier = Modifier
                    .focusRing(source, BaseRadius.medium)
                    .then(
                        if (readOnly) {
                            Modifier
                        } else {
                            Modifier.singleTouch().clickable(source, null, enabled, role = DropdownRole) {
                                // Or else the keyboard of the text field that people leave comes back after they picked.
                                focus.clearFocus()
                                onClick()
                            }
                        },
                    )
                    .clearAndSetSemantics {
                        contentDescription = spokenName(label, hint, status, strings, loading, readOnly)
                        stateDescription = valueText
                        if (status == FieldStatus.Error) error(hint ?: strings.error)
                        if (enabled && actions.isNotEmpty()) customActions = actions
                    },
                verdictFirst = true,
                trailing = trailing,
                content = value,
            )
            popup()
        }
    }
}

/** VoiceOver takes a dropdown list for something to adjust with swipes, so it gets a button. */
internal val DropdownRole: Role = if (isApplePlatform) Role.Button else Role.DropdownList

@Composable
@ReadOnlyComposable
internal fun fieldOutline(status: FieldStatus, focused: Boolean, enabled: Boolean, readOnly: Boolean): Color? {
    val c = BaseTheme.colors
    return when {
        !enabled -> null
        status == FieldStatus.Error -> c.borderNegative
        status == FieldStatus.Success -> c.borderPositive
        readOnly -> c.borderOpaque
        focused -> c.borderSelected
        else -> null
    }
}

/**
 * Fill and outline of a field or a PIN slot.
 *
 * [keyboardFocused] gives Base's "Focus": an outline of 3 in `borderAccent` on the gray of an enabled field, as in the
 * Figma file. "Active" turns the field white with `borderSelected`. The outline of an error or success stays, since it
 * carries the meaning. A read-only field keeps its white fill under the ring, the library's own: Base draws no such field.
 */
@Composable
@ReadOnlyComposable
internal fun fieldLook(status: FieldStatus, focused: Boolean, enabled: Boolean, readOnly: Boolean, keyboardFocused: Boolean): Pair<Color, Color?> {
    val c = BaseTheme.colors
    val ring = keyboardFocused && enabled && status != FieldStatus.Error && status != FieldStatus.Success
    val outline = if (ring) c.borderAccent else fieldOutline(status, focused, enabled, readOnly)
    val fill = when {
        !enabled -> c.backgroundStateDisabled
        outline == null || (ring && !readOnly) -> c.backgroundTertiary
        else -> c.backgroundPrimary
    }
    return fill to outline
}

/**
 * Draws the [fill] and the outline of 3 of a field, inside [shape]. Put it after a clip to [shape].
 *
 * Changes of both follow Telegram's outlined field: a spring of stiffness 500 without a bounce. They are read while
 * drawing, so a change redraws the field and recomposes nothing. Base changes them at once.
 */
@Composable
internal fun Modifier.fieldSurface(fill: Color, outline: Color?, shape: Shape): Modifier {
    val reduced = BaseTheme.reducedMotion
    val fillState = animateColorAsState(fill, if (reduced) snap() else BaseMotionSpecs.fieldChange(), label = "fill")
    // A field without an outline fades its last outline out.
    val last = remember { mutableStateOf(outline ?: Color.Transparent) }
    if (outline != null) last.value = outline
    val lineState = animateColorAsState(
        outline ?: last.value.copy(alpha = 0f),
        if (reduced) snap() else BaseMotionSpecs.fieldChange(),
        label = "outline",
    )
    return drawBehind {
        drawRect(fillState.value)
        val line = lineState.value
        if (line.alpha > 0f) {
            // A line of 6 on the edge, half of it cut by the clip: the 3 inside that Base draws.
            drawOutline(shape.createOutline(size, layoutDirection, this), line, style = Stroke(6.dp.toPx()))
        }
    }
}

/**
 * Whether a field shows Base's "Focus" look: a keyboard, a switch or the voice moved the focus to it, and people have not
 * typed, pressed a key or touched it since. Then it is "Active".
 *
 * It needs the focus itself, not only a focused interaction: a source that holds a focus (`rememberHeld` in the catalog)
 * tells nothing about the keyboard, and keeps the "Active" look.
 */
@Stable
internal class KeyboardFocus {
    var on: Boolean by mutableStateOf(false)

    /** A touch or click came first, so the focus that follows is not from a keyboard. */
    var touched: Boolean = false
}

/** Keeps [state] up to date. Goes on the element that takes the focus, before its own modifiers. */
@Composable
internal fun Modifier.trackKeyboardFocus(state: KeyboardFocus): Modifier {
    val input = LocalInputModeManager.current
    return pointerInput(state) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            state.touched = true
            state.on = false
        }
    }.onFocusChanged {
        state.on = it.isFocused && !state.touched && input.inputMode == InputMode.Keyboard
        state.touched = false
    }.onPreviewKeyEvent {
        // The Tab that brought the focus here ends here: its key up does not count.
        if (it.type == KeyEventType.KeyDown && it.key != Key.Tab) state.on = false
        false
    }
}

private val Numbers = setOf(ContentType.PhoneNumber, ContentType.PhoneNumberNational, ContentType.CreditCardNumber, ContentType.SmsOtpCode)
