package io.baseui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * True where [FloatingNavigation] shows the platform's own tab bar in place of the library's: on iOS, UIKit's `UITabBar`
 * (the floating Liquid Glass bar from iOS 26). The owner's decision of 2026-12-14.
 */
internal expect val hasNativeFloatingNavigation: Boolean

/** The platform's own tab bar for [FloatingNavigation], where [hasNativeFloatingNavigation]. */
@Composable
internal expect fun NativeFloatingNavigation(
    items: List<FloatingNavigationItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onReselect: ((Int) -> Unit)?,
    modifier: Modifier,
    windowInsets: WindowInsets,
)
