package io.baseui.catalog

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

@Suppress("ktlint:standard:function-naming")
fun MainViewController(page: String?, rtl: Boolean, fontScale: Float): UIViewController =
    ComposeUIViewController { Catalog(page, rtl, fontScale) }
