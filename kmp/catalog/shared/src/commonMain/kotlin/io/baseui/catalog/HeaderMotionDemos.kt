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
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Accessibility_new
import io.baseui.icons.outlined.Arrow_back
import io.baseui.icons.outlined.Home
import io.baseui.icons.outlined.Language
import io.baseui.icons.outlined.Light_mode
import io.baseui.icons.outlined.Lock
import io.baseui.icons.outlined.Logout
import io.baseui.icons.outlined.Notifications
import io.baseui.icons.outlined.Payments
import io.baseui.icons.outlined.Shield
import io.baseui.icons.outlined.Smartphone
import io.baseui.icons.outlined.Star
import io.baseui.icons.outlined.Work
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
    Row(BaseIcons.Outlined.Home, "Home", "Add a home address"),
    Row(BaseIcons.Outlined.Work, "Work", "Add a work address"),
    Row(BaseIcons.Outlined.Star, "Saved places"),
)
private val preferences = listOf(
    Row(BaseIcons.Outlined.Shield, "Security", "Protect your account with 2-step verification"),
    Row(BaseIcons.Outlined.Lock, "Privacy", "Manage what you share"),
    Row(BaseIcons.Outlined.Notifications, "Notifications", "Choose how we reach you and what about"),
    Row(BaseIcons.Outlined.Smartphone, "Simple mode"),
    Row(BaseIcons.Outlined.Light_mode, "Appearance", "Light"),
    Row(BaseIcons.Outlined.Accessibility_new, "Accessibility", "Manage your accessibility settings"),
    Row(BaseIcons.Outlined.Language, "Language", "English"),
)
private val trips = listOf(
    Row(BaseIcons.Outlined.Payments, "Tip automatically", "Set an amount to add to every trip"),
    Row(BaseIcons.Outlined.Logout, "Sign out"),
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
            NavigationHeader("Settings", state = header, navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", back) })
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
