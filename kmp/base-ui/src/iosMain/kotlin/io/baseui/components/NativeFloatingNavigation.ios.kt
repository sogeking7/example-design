package io.baseui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import io.baseui.theme.BaseTheme
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.UITabBar
import platform.UIKit.UITabBarDelegateProtocol
import platform.UIKit.UITabBarItem
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.setAccessibilityValue
import platform.darwin.NSObject

internal actual val hasNativeFloatingNavigation: Boolean = true

/** UIKit's size for an icon of a tab bar. */
private const val TabIconPoints = 25

/**
 * UIKit's own `UITabBar`: from iOS 26 the floating Liquid Glass bar, with its own selection, press and badges. The tabs
 * keep the library's colors: contentPrimary picked, contentTertiary not; counts in the accent, or the negative color for
 * an error. The icons are drawn from the items' vectors.
 *
 * Not carried over from the library's bar: an item's own long press ([FloatingNavigationItem.onLongClick]), the press and
 * slide across the tabs, and Telegram's motion; UIKit's bar moves as iOS does.
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal actual fun NativeFloatingNavigation(
    items: List<FloatingNavigationItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onReselect: ((Int) -> Unit)?,
    modifier: Modifier,
    windowInsets: WindowInsets,
) {
    val c = BaseTheme.colors
    val dark = c.backgroundPrimary.luminance() < 0.5f
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val icons = items.map { vectorImage(it.icon, density, direction) }
    val selectedIcons = items.map { vectorImage(it.selectedIcon, density, direction) }
    val currentSelect by rememberUpdatedState(onSelect)
    val currentReselect by rememberUpdatedState(onReselect)
    // UITabBar holds its delegate weakly: this keeps it alive as long as the bar.
    val delegate = remember { TabBarDelegate() }
    delegate.selected = selected
    delegate.onSelect = { currentSelect(it) }
    delegate.onReselect = { currentReselect?.invoke(it) }
    var height by remember { mutableStateOf(49.dp) }

    UIKitView(
        factory = { UITabBar().apply { this.delegate = delegate } },
        // Above Compose's layer, so that the glass shows the content under it.
        properties = UIKitInteropProperties(placedAsOverlay = true),
        modifier = modifier.windowInsetsPadding(windowInsets).fillMaxWidth().height(height),
        update = { bar ->
            bar.overrideUserInterfaceStyle = if (dark) UIUserInterfaceStyle.UIUserInterfaceStyleDark else UIUserInterfaceStyle.UIUserInterfaceStyleLight
            bar.tintColor = c.contentPrimary.toUIColor()
            bar.unselectedItemTintColor = c.contentTertiary.toUIColor()
            val tabs = items.mapIndexed { index, item ->
                UITabBarItem(title = item.label, image = icons[index], selectedImage = selectedIcons[index]).apply {
                    badgeValue = item.counter?.takeIf { it.isNotEmpty() }
                    badgeColor = (if (item.counterError) c.contentNegative else c.contentAccent).toUIColor()
                    setAccessibilityValue(item.counterDescription)
                }
            }
            bar.setItems(tabs, animated = false)
            bar.selectedItem = tabs.getOrNull(selected)
            val fit = bar.sizeThatFits(CGSizeMake(bar.bounds.useContents { size.width }.coerceAtLeast(1.0), 0.0))
            height = fit.useContents { this.height }.dp.coerceAtLeast(49.dp)
        },
    )
}

/** Hands taps on the bar to Compose; the picked tab shows only once [selected] changes, as every control of the library. */
private class TabBarDelegate : NSObject(), UITabBarDelegateProtocol {
    var selected = 0
    var onSelect: (Int) -> Unit = {}
    var onReselect: (Int) -> Unit = {}

    override fun tabBar(tabBar: UITabBar, didSelectItem: UITabBarItem) {
        val tabs = tabBar.items ?: return
        val index = tabs.indexOf(didSelectItem)
        if (index < 0) return
        // UIKit moved the selection on its own: put it back until the app picks the tab.
        tabBar.selectedItem = tabs.getOrNull(selected) as? UITabBarItem
        if (index == selected) onReselect(index) else onSelect(index)
    }
}

/** [vector] drawn at UIKit's tab icon size as a template image, which the bar tints. */
@OptIn(ExperimentalForeignApi::class)
@Composable
private fun vectorImage(vector: ImageVector, density: Density, direction: LayoutDirection): UIImage {
    val painter = rememberVectorPainter(vector)
    return remember(vector, density, direction) { painter.toUIImage(density, direction) }
}

@OptIn(ExperimentalForeignApi::class)
private fun VectorPainter.toUIImage(density: Density, direction: LayoutDirection): UIImage {
    val px = (TabIconPoints * density.density).toInt().coerceAtLeast(1)
    val bitmap = ImageBitmap(px, px)
    CanvasDrawScope().draw(density, direction, Canvas(bitmap), Size(px.toFloat(), px.toFloat())) {
        with(this@toUIImage) { draw(size) }
    }
    val bytes = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: ByteArray(0)
    val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
    val image = UIImage.imageWithData(data, scale = density.density.toDouble()) ?: UIImage()
    return image.imageWithRenderingMode(UIImageRenderingMode.UIImageRenderingModeAlwaysTemplate)
}

private fun Color.toUIColor(): UIColor = UIColor(red = red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = alpha.toDouble())
