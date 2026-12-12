package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

/** Whether the component around is enabled. Rows, tiles and accordions set it for the artwork inside them. */
public val LocalEnabled: ProvidableCompositionLocal<Boolean> = compositionLocalOf { true }

/**
 * Shows a picture at 40% while the row or tile around it is disabled. Icons and text change their color by themselves.
 *
 * ```
 * ListItem("Home", enabled = false, leading = { Image(photo, null, Modifier.size(48.dp).dimWhenDisabled()) })
 * ```
 */
@Composable
public fun Modifier.dimWhenDisabled(): Modifier = if (LocalEnabled.current) this else alpha(0.4f)
