package io.baseui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Refresh
import com.composables.icons.materialsymbols.roundedfilled.Check_circle
import com.composables.icons.materialsymbols.roundedfilled.Cloud_upload
import com.composables.icons.materialsymbols.roundedfilled.Delete
import com.composables.icons.materialsymbols.roundedfilled.Error
import com.composables.icons.materialsymbols.roundedfilled.Photo_camera
import io.baseui.foundation.Announcement
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.roomyLines
import io.baseui.foundation.says
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/** Progress of a file in a [FileUpload]. */
public enum class UploadStatus {
    /** Added, nothing to report. */
    Added,

    /** On its way. Shows a progress bar. */
    Uploading,

    /** Arrived. */
    Success,

    /** Failed. Offers a retry. */
    Error,
}

/**
 * Buttons that add files, with a label and the requirements for the files. List the files below with [FileUploadItem], or
 * pictures with [FileUploadMedia].
 *
 * The library does not open the system's file picker or camera: do that in [onUpload] and [onCapture].
 *
 * @param hint limits for size, type and number of files, up front.
 * @param onCapture adds a second button, usually to take a photo. [captureIcon] is its icon.
 * @param stretched makes the first button as wide as the screen and shows only the [captureIcon] of the second one.
 */
@Composable
public fun FileUpload(
    onUpload: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    uploadText: String = BaseTheme.strings.upload,
    onCapture: (() -> Unit)? = null,
    captureText: String = BaseTheme.strings.capture,
    captureIcon: ImageVector = MaterialSymbols.RoundedFilled.Photo_camera,
    enabled: Boolean = true,
    stretched: Boolean = false,
) {
    FormControl(label, modifier.padding(horizontal = 16.dp, vertical = 8.dp), hint, status = status, enabled = enabled) {
        Row(Modifier.padding(vertical = 8.dp), Arrangement.spacedBy(8.dp)) {
            GrayButton(
                icon = MaterialSymbols.RoundedFilled.Cloud_upload,
                text = uploadText,
                onClick = onUpload,
                enabled = enabled,
                shape = if (stretched) ButtonShape.Rectangular else ButtonShape.Rounded,
                modifier = if (stretched) Modifier.weight(1f) else Modifier,
            )
            if (onCapture != null && stretched) {
                GrayIconButton(captureIcon, captureText, onCapture, enabled, shape = ButtonShape.Rectangular, size = ButtonSize.Medium)
            } else if (onCapture != null) {
                GrayButton(captureIcon, captureText, onCapture, enabled, ButtonShape.Rounded)
            }
        }
    }
}

/**
 * One added file: preview, name, state and actions.
 *
 * @param description size or type of the file. [UploadStatus.Success] and [UploadStatus.Error] show [message] instead.
 * @param progress from 0 to 1 while uploading, or null when unknown.
 * @param compact one line without description, 52 high. A failed file offers [onRetry] in place of removing it.
 * @param onClick opens the file.
 * @param selected marks the open file with an outline.
 * @param preview thumbnail, cropped to 64 x 64. Leave it out for text documents, where it helps nobody.
 */
@Composable
public fun FileUploadItem(
    name: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    status: UploadStatus = UploadStatus.Added,
    progress: Float? = null,
    message: String = if (status == UploadStatus.Error) BaseTheme.strings.uploadFailed else BaseTheme.strings.uploadSuccessful,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = BaseTheme.strings.retry,
    removeLabel: String = BaseTheme.strings.remove(name),
    enabled: Boolean = true,
    compact: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    preview: (@Composable () -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val type = BaseTheme.typography
    val failed = status == UploadStatus.Error
    val retries = failed && onRetry != null
    val source = remember { MutableInteractionSource() }
    // The pictures of the standard item measure from the touch target of 48 around the 36 button: 8 to the text and 8 to the edge,
    // or 4 and 16 when an error shows two buttons. The compact item keeps 16 between the text and its button.
    val touch = (48.dp - 36.dp) / 2
    val twoButtons = retries && !compact
    val beforeButtons = if (compact) 16.dp else (if (twoButtons) 4.dp else 8.dp) + touch
    val end = (if (twoButtons) 16.dp else 8.dp) + touch
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (selected) Modifier.border(3.dp, c.borderSelected, BaseRadius.medium) else Modifier)
            .focusRing(source, BaseRadius.medium)
            .then(
                if (onClick != null) {
                    Modifier.clip(BaseRadius.medium).baseClickable(source, enabled, Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .semantics { if (selected) this.selected = true }
            .heightIn(min = if (compact) 52.dp else 72.dp)
            .padding(start = 16.dp, top = if (compact) 8.dp else 16.dp, end = end, bottom = if (compact) 8.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (preview != null && !compact) {
            val shape = BaseRadius.medium
            val uploading = status == UploadStatus.Uploading
            val outline = if (failed) c.borderNegative else if (uploading) c.borderTransparent else Color.Transparent
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .alpha(if (enabled) 1f else DisabledAlpha)
                    .clip(shape)
                    .background(if (failed) c.backgroundNegativeLight else if (uploading) c.contentInverseSecondary else c.backgroundTertiary)
                    .border(2.dp, outline, shape),
                propagateMinConstraints = true,
            ) { if (!failed && !uploading) preview() }
            Spacer(Modifier.width(16.dp))
        }
        // Read in one go, before the buttons. A row that opens the file does so anyway.
        val together = if (onClick == null) Modifier.semantics(mergeDescendants = true) {} else Modifier
        Column(Modifier.weight(1f).then(together), Arrangement.spacedBy(4.dp)) {
            Text(
                text = name,
                color = if (enabled) c.contentPrimary else c.contentStateDisabled,
                style = type.labelMedium,
                maxLines = 1,
                // The ending says what kind of file it is.
                overflow = TextOverflow.MiddleEllipsis,
            )
            Announcement(message.takeIf { status == UploadStatus.Success || failed }, atOnce = false)
            if (!compact) {
                if (status == UploadStatus.Uploading) ProgressBar(progress)
                if (status == UploadStatus.Success || failed) {
                    val ink = if (!enabled) c.contentStateDisabled else if (failed) c.contentNegative else c.contentPositive
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(status.icon(), null, size = 14.dp, tint = ink)
                        Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, ink, type.paragraphSmall)
                    }
                } else if (description != null) {
                    Text(description, color = if (enabled) c.contentTertiary else c.contentStateDisabled, style = type.paragraphSmall)
                }
            }
        }
        if (compact && status != UploadStatus.Added) {
            Spacer(Modifier.width(16.dp))
            if (status == UploadStatus.Uploading) {
                if (progress == null) Spinner(size = ProgressCircleSize.Small) else ProgressCircle(progress, size = ProgressCircleSize.Small)
            } else {
                val ink = if (!enabled) c.contentStateDisabled else if (failed) c.contentNegative else c.contentPositive
                Icon(status.icon(), null, Modifier.semantics { says(message) }, size = 24.dp, tint = ink)
            }
        }
        Spacer(Modifier.width(beforeButtons))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!compact || !retries) GrayIconButton(MaterialSymbols.RoundedFilled.Delete, removeLabel, onRemove, enabled)
            if (failed && onRetry != null) GrayIconButton(MaterialSymbols.Rounded.Refresh, retryLabel, onRetry, enabled)
        }
    }
}

/**
 * One added picture, with a button on it that removes it or stops the upload. Put several in a grid.
 *
 * Give it a width with [modifier], such as `Modifier.width(109.dp)`.
 *
 * @param name what the picture shows or the name of the file, for screen readers.
 * @param progress from 0 to 1 while uploading, or null when unknown.
 * @param aspectRatio width to height: 1 or 4:3.
 * @param cancelLabel names the button while the picture uploads. [removeLabel] names it otherwise.
 * @param onClick opens the picture.
 * @param selected marks the open picture with an outline.
 * @param preview the picture. It fills the tile.
 */
@Composable
public fun FileUploadMedia(
    name: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    status: UploadStatus = UploadStatus.Success,
    progress: Float? = null,
    aspectRatio: Float = 1f,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    cancelLabel: String = BaseTheme.strings.cancelUpload(name),
    removeLabel: String = BaseTheme.strings.remove(name),
    errorLabel: String = BaseTheme.strings.uploadFailed,
    preview: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val shape = BaseRadius.large
    val source = remember { MutableInteractionSource() }
    val uploading = status == UploadStatus.Uploading
    val failed = status == UploadStatus.Error
    val outline = if (selected) c.borderSelected else if (failed) c.borderNegative else if (uploading) c.borderTransparent else null
    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(shape)
            .background(c.backgroundPrimary)
            .then(if (onClick != null) Modifier.baseClickable(source, enabled, Role.Button, onClick = onClick) else Modifier)
            .semantics {
                contentDescription = if (failed) "$name, $errorLabel" else name
                if (selected) this.selected = true
            },
        contentAlignment = Alignment.Center,
    ) {
        if (!uploading && !failed) {
            Box(Modifier.matchParentSize().alpha(if (enabled) 1f else DisabledAlpha), propagateMinConstraints = true) { preview() }
        }
        if (outline != null) Box(Modifier.matchParentSize().border(3.dp, outline, shape))
        Box(Modifier.matchParentSize().focusRing(source, shape))
        if (uploading) {
            if (progress == null) Spinner() else ProgressCircle(progress)
            IconButton(
                icon = MaterialSymbols.Rounded.Close,
                contentDescription = cancelLabel,
                onClick = onRemove,
                kind = ButtonKind.Tertiary,
                size = ButtonSize.Small,
                enabled = enabled,
            )
        } else {
            GrayIconButton(MaterialSymbols.RoundedFilled.Delete, removeLabel, onRemove, enabled)
        }
        if (failed) {
            Icon(MaterialSymbols.RoundedFilled.Error, null, Modifier.align(Alignment.TopEnd).padding(8.dp), size = 18.dp, tint = c.contentNegative)
        }
    }
}

private const val DisabledAlpha = 0.4f

private fun UploadStatus.icon(): ImageVector =
    if (this == UploadStatus.Error) MaterialSymbols.RoundedFilled.Error else MaterialSymbols.RoundedFilled.Check_circle

/** The secondary button with the darker gray of this component. */
@Composable
private fun grayColors(enabled: Boolean): ButtonColors {
    val colors = buttonColors(ButtonKind.Secondary, enabled, selected = false)
    return if (enabled) ButtonColors(BaseTheme.colors.backgroundTertiary, colors.content, colors.spinner, colors.spinnerTrack) else colors
}

@Composable
private fun GrayButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    shape: ButtonShape,
    modifier: Modifier = Modifier,
) {
    ButtonSurface(
        onClick = onClick,
        modifier = modifier,
        kind = ButtonKind.Secondary,
        size = ButtonSize.Medium,
        shape = shape.shape,
        enabled = enabled,
        loading = false,
        selected = false,
        backgroundSafe = false,
        interactionSource = remember { MutableInteractionSource() },
        colors = grayColors(enabled),
    ) {
        ButtonContent(ButtonSize.Medium, leading = { Icon(icon, contentDescription = null) }, trailing = null) {
            Text(text, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun GrayIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    shape: ButtonShape = ButtonShape.Rounded,
    size: ButtonSize = ButtonSize.Small,
) {
    ButtonSurface(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        kind = ButtonKind.Secondary,
        size = size,
        shape = shape.shape,
        enabled = enabled,
        loading = false,
        selected = false,
        backgroundSafe = false,
        interactionSource = remember { MutableInteractionSource() },
        iconOnly = true,
        colors = grayColors(enabled),
    ) { Icon(icon, contentDescription = null, size = size.artwork) }
}
