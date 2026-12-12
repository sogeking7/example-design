package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.ModalHost
import io.baseui.foundation.baseClickable
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear
import io.baseui.theme.orFade

/** Width of a [Dialog] on screens from 600 wide. On phones it is as wide as the screen minus 32. */
public enum class DialogSize(internal val width: Dp) {
    /** 480 */
    XSmall(480.dp),

    /** 640, the default. */
    Small(640.dp),

    /** 800 */
    Medium(800.dp),

    /** The width of the screen minus 80. */
    Large(Dp.Infinity),
}

/** Where the artwork of a [Dialog] goes. */
public enum class DialogArtwork {
    /** Above the title: an image across the top, or a square at the start. */
    Top,

    /** A square beside the description, at the end, level with its first line. */
    Trailing,
}

/**
 * Interrupts with a short message that needs a decision.
 *
 * On phones it sits at the bottom of the screen and the buttons are stacked, the one that dismisses last. From 600 wide
 * it sits in the middle and the buttons share one row. When the content is too high, it scrolls below the title.
 *
 * @param artwork an image across the top, or a square of [artworkSize] when [artworkFill] is false.
 * @param artworkPlacement [DialogArtwork.Trailing] puts the artwork beside the description, always as a square of
 *   [artworkSize]. Then [artworkFill] and [artworkAlignment] do not apply.
 * @param primaryText label of the main action. Say what happens: "Delete", not "OK".
 * @param dismissText label of the way out, such as "Cancel".
 * @param destructive marks the main action as one that cannot be undone.
 * @param shakeCount add 1 to shake the dialog, for example when what the person entered is wrong. Show a message too.
 * @param closeLabel shows a close button with this name for screen readers.
 * @param dismissOnClickOutside lets people close the dialog by tapping next to it.
 * @param artworkAlignment where the square artwork goes.
 * @param titleMaxLines lines of the title before it is cut.
 * @param alignment place on screens from 600 wide: the middle, or a corner.
 * @param modal false shows it without an overlay and keeps the screen behind usable. Then place the dialog last in a `Box`
 *   that fills the screen.
 * @param secondary one or two large [ButtonKind.Secondary] buttons. Pass the modifier on, as it carries the width.
 * @param accessory something right above the buttons, such as a [Checkbox] to agree to terms.
 * @param content more below the description. On phones it is as wide as the dialog and brings its own margins.
 */
@Composable
public fun Dialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    dismissText: String? = null,
    onDismissClick: () -> Unit = onDismissRequest,
    destructive: Boolean = false,
    loading: Boolean = false,
    closeLabel: String? = null,
    dismissOnClickOutside: Boolean = true,
    artwork: (@Composable () -> Unit)? = null,
    artworkFill: Boolean = true,
    artworkSize: Dp = 80.dp,
    artworkAlignment: Alignment.Horizontal = Alignment.Start,
    artworkPlacement: DialogArtwork = DialogArtwork.Top,
    titleMaxLines: Int = 2,
    size: DialogSize = DialogSize.Small,
    alignment: Alignment = Alignment.Center,
    modal: Boolean = true,
    shakeCount: Int = 0,
    secondary: (@Composable (Modifier) -> Unit)? = null,
    accessory: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    ModalHost(
        visible = visible,
        onDismissRequest = onDismissRequest,
        dismissOnClickOutside = dismissOnClickOutside,
        scrimFadeInMillis = BaseMotion.timing100,
        modal = modal,
    ) { transition ->
        val rise = with(LocalDensity.current) { 16.dp.roundToPx() }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= BaseBreakpoints.medium.minWidth
            val widest = minOf(size.width, maxWidth - 80.dp)
            transition.AnimatedVisibility(
                visible = { it },
                modifier = Modifier.align(if (wide) alignment else Alignment.BottomCenter),
                enter = (fadeIn(linear(BaseMotion.timing100)) + slideInVertically(tween(BaseMotion.timing400, easing = BaseMotion.easeDecelerate)) { rise }).orFade(),
                exit = fadeOut(linear(BaseMotion.timing100)),
            ) {
                val shake = rememberShake(shakeCount)
                Box(
                    modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(if (wide) 40.dp else 16.dp)
                        .graphicsLayer { translationX = shake.value.dp.toPx() }
                        .then(if (wide) Modifier.width(widest) else Modifier.fillMaxWidth())
                        .baseShadow(BaseElevation.ShallowBelow, BaseRadius.xLarge)
                        .clip(BaseRadius.xLarge)
                        .background(BaseTheme.colors.backgroundPrimary)
                        .pointerInput(Unit) { detectTapGestures {} }
                        .semantics {
                            paneTitle = title
                            isTraversalGroup = true
                        }
                        .then(if (BaseTheme.reducedMotion) Modifier else Modifier.animateContentSize(resize)),
                ) {
                    val scroll = rememberScrollState()
                    Column {
                        DialogBody(
                            title = title,
                            description = description,
                            artwork = artwork,
                            artworkSize = if (artworkFill && artworkPlacement == DialogArtwork.Top) null else artworkSize,
                            artworkAlignment = artworkAlignment,
                            artworkOnTop = artworkPlacement == DialogArtwork.Top,
                            titleMaxLines = titleMaxLines,
                            wide = wide,
                            closeable = closeLabel != null,
                            scroll = scroll,
                            modifier = Modifier.weight(1f, fill = false),
                            content = content,
                        )
                        val dock = Modifier
                            .fillMaxWidth()
                            .then(if (scroll.canScrollForward) Modifier.baseShadow(BaseElevation.ShallowAbove, BaseRadius.none) else Modifier)
                            .background(BaseTheme.colors.backgroundPrimary)
                            .padding(if (wide) 24.dp else 16.dp)
                        val primary = @Composable { buttonModifier: Modifier ->
                            Button(
                                text = primaryText,
                                onClick = onPrimaryClick,
                                modifier = buttonModifier,
                                kind = if (destructive) ButtonKind.DangerPrimary else ButtonKind.Primary,
                                size = ButtonSize.Large,
                                loading = loading,
                            )
                        }
                        val dismiss = @Composable { buttonModifier: Modifier ->
                            if (dismissText != null) {
                                Button(dismissText, onDismissClick, buttonModifier, ButtonKind.Tertiary, ButtonSize.Large, enabled = !loading)
                            }
                        }
                        Column(dock, Arrangement.spacedBy(8.dp)) {
                            accessory?.invoke()
                            if (wide) {
                                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                                    secondary?.invoke(Modifier)
                                    Spacer(Modifier.weight(1f))
                                    dismiss(Modifier)
                                    primary(Modifier)
                                }
                            } else {
                                secondary?.invoke(Modifier.fillMaxWidth())
                                primary(Modifier.fillMaxWidth())
                                dismiss(Modifier.fillMaxWidth())
                            }
                        }
                    }
                    if (closeLabel != null) {
                        val c = BaseTheme.colors
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = if (artwork != null && artworkPlacement == DialogArtwork.Top || wide) 16.dp else 18.dp, end = if (wide) 12.dp else 8.dp)
                                .semantics { traversalIndex = -1f }
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(c.backgroundPrimary.copy(alpha = 0.6f))
                                .baseClickable(null, role = Role.Button, onClick = onDismissRequest),
                            Alignment.Center,
                        ) { Icon(MaterialSymbols.Rounded.Close, closeLabel, size = 20.dp, tint = c.contentPrimary) }
                    }
                }
            }
        }
    }
}

private val resize = tween<IntSize>(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

/** Pushes the dialog aside and lets it spring back each time [count] changes. */
@Composable
private fun rememberShake(count: Int): Animatable<Float, AnimationVector1D> {
    val offset = remember { Animatable(0f) }
    val initial = remember { count }
    val reduced = BaseTheme.reducedMotion
    LaunchedEffect(count) {
        if (count == initial || reduced) return@LaunchedEffect
        offset.animateTo(9f, linear(50))
        // Stiffness 475, damping 6 and mass 0.4, as Compose counts them: for a mass of 1.
        offset.animateTo(0f, spring(dampingRatio = 0.218f, stiffness = 1187.5f, visibilityThreshold = 0.1f))
    }
    return offset
}

/** The part that scrolls. The title moves up with it and then stays at the top. */
@Composable
private fun DialogBody(
    title: String,
    description: String?,
    artwork: (@Composable () -> Unit)?,
    artworkSize: Dp?,
    artworkAlignment: Alignment.Horizontal,
    artworkOnTop: Boolean,
    titleMaxLines: Int,
    wide: Boolean,
    closeable: Boolean,
    scroll: ScrollState,
    modifier: Modifier,
    content: (@Composable () -> Unit)?,
) {
    val c = BaseTheme.colors
    val side = if (wide) 24.dp else 16.dp
    var above by remember { mutableIntStateOf(0) }
    // Base's specs: below an artwork the heading runs to the side padding, the X sits on the artwork. Without an artwork, or
    // when the heading stays at the top while the rest scrolls, it sits beside the X and keeps clear of it.
    // Artwork beside the description leaves the top to the heading, as no artwork does.
    val top = if (artworkOnTop) artwork else null
    val trailing = if (artworkOnTop) null else artwork
    val besideClose = closeable && (top == null || scroll.maxValue > 0)
    Column(modifier.verticalScroll(scroll)) {
        Box(Modifier.fillMaxWidth().onSizeChanged { above = it.height }) {
            if (top != null && artworkSize == null) {
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) { top() }
            } else if (top != null) {
                Column(Modifier.fillMaxWidth().padding(start = side, top = 16.dp, end = side), horizontalAlignment = artworkAlignment) {
                    Box(Modifier.size(artworkSize ?: 80.dp), Alignment.Center) { top() }
                }
            }
        }
        Heading(
            text = title,
            modifier = Modifier
                .zIndex(1f)
                .graphicsLayer { translationY = (scroll.value - above).coerceAtLeast(0).toFloat() }
                .fillMaxWidth()
                .background(c.backgroundPrimary)
                .padding(start = side, top = 24.dp, end = if (besideClose) 64.dp else side, bottom = 8.dp),
            color = c.contentPrimary,
            style = BaseTheme.typography.headingMedium,
            maxLines = titleMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
        val paragraph = @Composable { textModifier: Modifier ->
            if (description != null) {
                Text(text = description, modifier = textModifier, color = c.contentPrimary, style = BaseTheme.typography.paragraphLarge)
            }
        }
        if (trailing != null) {
            // Figma's "Artwork trailing": 16 between the text and the artwork, both aligned at the top.
            Row(Modifier.fillMaxWidth().padding(horizontal = side), Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) { paragraph(Modifier) }
                Box(Modifier.size(artworkSize ?: 80.dp), Alignment.Center) { trailing() }
            }
        } else {
            paragraph(Modifier.padding(horizontal = side))
        }
        if (content != null) {
            val belowText = description != null || trailing != null
            Box(Modifier.padding(start = if (wide) side else 0.dp, top = if (belowText) 16.dp else 0.dp, end = if (wide) side else 0.dp)) { content() }
        }
    }
}
