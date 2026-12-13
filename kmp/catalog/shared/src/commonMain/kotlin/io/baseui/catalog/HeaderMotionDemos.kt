package io.baseui.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Accessibility_new
import com.composables.icons.materialsymbols.rounded.Arrow_back
import com.composables.icons.materialsymbols.rounded.Home
import com.composables.icons.materialsymbols.rounded.Language
import com.composables.icons.materialsymbols.rounded.Light_mode
import com.composables.icons.materialsymbols.rounded.Lock
import com.composables.icons.materialsymbols.rounded.Logout
import com.composables.icons.materialsymbols.rounded.Notifications
import com.composables.icons.materialsymbols.rounded.Payments
import com.composables.icons.materialsymbols.rounded.Shield
import com.composables.icons.materialsymbols.rounded.Smartphone
import com.composables.icons.materialsymbols.rounded.Star
import com.composables.icons.materialsymbols.rounded.Work
import io.baseui.components.Avatar
import io.baseui.components.HeaderIcon
import io.baseui.components.Icon
import io.baseui.components.ListItem
import io.baseui.components.ListItemChevron
import io.baseui.components.NavigationHeader
import io.baseui.components.SectionHeading
import io.baseui.components.rememberNavigationHeaderState

private class Row(val icon: ImageVector, val text: String, val description: String? = null)

private val places = listOf(
    Row(MaterialSymbols.Rounded.Home, "Home", "Add a home address"),
    Row(MaterialSymbols.Rounded.Work, "Work", "Add a work address"),
    Row(MaterialSymbols.Rounded.Star, "Saved places"),
)
private val preferences = listOf(
    Row(MaterialSymbols.Rounded.Shield, "Security", "Protect your account with 2-step verification"),
    Row(MaterialSymbols.Rounded.Lock, "Privacy", "Manage what you share"),
    Row(MaterialSymbols.Rounded.Notifications, "Notifications", "Choose how we reach you and what about"),
    Row(MaterialSymbols.Rounded.Smartphone, "Simple mode"),
    Row(MaterialSymbols.Rounded.Light_mode, "Appearance", "Light"),
    Row(MaterialSymbols.Rounded.Accessibility_new, "Accessibility", "Manage your accessibility settings"),
    Row(MaterialSymbols.Rounded.Language, "Language", "English"),
)
private val trips = listOf(
    Row(MaterialSymbols.Rounded.Payments, "Tip automatically", "Set an amount to add to every trip"),
    Row(MaterialSymbols.Rounded.Logout, "Sign out"),
)

/**
 * A settings screen with a [NavigationHeader] that collapses: the large title shrinks into the bar while the list scrolls
 * up, a line shows under the bar once it is collapsed, and a header left part way settles open or shut. The motion is
 * the one of the settings screen of the Uber app on Android (a screen recording of the owner, 2026-12-13).
 */
internal val headerMotionDemos = listOf(
    Demo("Collapsing header", "Navigation", scrolls = false, header = false) {
        val back = LocalDemoBack.current
        val header = rememberNavigationHeaderState()
        Column(Modifier.fillMaxSize().nestedScroll(header.connection)) {
            NavigationHeader("Settings", state = header, navigation = { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", back) })
            LazyColumn(contentPadding = WindowInsets.navigationBars.asPaddingValues()) {
                item {
                    ListItem(
                        "Maria Lopez", description = "+1 555 010 0199", supporting = "maria@example.com",
                        leading = { Avatar("Maria Lopez") }, trailing = { ListItemChevron() }, onClick = {},
                    )
                }
                items(places) { SettingsRow(it) }
                item { SectionHeading("Preferences") }
                items(preferences) { SettingsRow(it) }
                item { SectionHeading("Trip preferences") }
                items(trips) { SettingsRow(it) }
            }
        }
    },
)

@Composable
private fun SettingsRow(row: Row) {
    ListItem(
        row.text, description = row.description, leading = { Icon(row.icon, null) }, trailing = { ListItemChevron() }, onClick = {},
    )
}
