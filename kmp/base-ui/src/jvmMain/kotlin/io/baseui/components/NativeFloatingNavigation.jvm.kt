package io.baseui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// The library's own floating bar here.
internal actual val hasNativeFloatingNavigation: Boolean = false

@Composable
internal actual fun NativeFloatingNavigation(
    items: List<FloatingNavigationItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onReselect: ((Int) -> Unit)?,
    modifier: Modifier,
    windowInsets: WindowInsets,
) = Unit
