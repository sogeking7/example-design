package io.baseui.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.*
import com.composables.icons.materialsymbols.roundedfilled.Favorite
import com.composables.icons.materialsymbols.roundedfilled.Home
import com.composables.icons.materialsymbols.roundedfilled.Star
import io.baseui.components.*
import io.baseui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal val motionDemos = listOf(
    Demo("Icons", "Foundations") {
        Example("Any Material Symbol fits in") {
            Flow {
                val symbols = with(MaterialSymbols.Rounded) { listOf(Home, Shopping_cart, Favorite, Person, Settings, Local_taxi, Credit_card, Map) }
                symbols.forEach { Icon(it, null) }
            }
        }
        Example("Filled") {
            Flow { with(MaterialSymbols.RoundedFilled) { listOf(Home, Favorite, Star) }.forEach { Icon(it, null) } }
        }
        Example("In components") {
            Button("Add to cart", {}, leading = { Icon(MaterialSymbols.Rounded.Shopping_cart, null) }, kind = ButtonKind.Primary)
            ListItem("Home", leading = { Icon(MaterialSymbols.Rounded.Home, null) }, trailing = { ListItemChevron() })
        }
    },
    Demo("Screen transitions", "Foundations") {
        val transitions = BaseTheme.transitions
        TransitionDemo("Context change", { transitions.contextChange() }, { transitions.contextChange() })
        TransitionDemo("Drill forward and back", { transitions.drillForward() }, { transitions.drillBack() })
        TransitionDemo("Slide forward and back", { transitions.slideForward() }, { transitions.slideBack() })
        TransitionDemo("Loaded", { transitions.loaded() }, { transitions.loaded() })
    },
    Demo("Motion and haptics", "Foundations") {
        val scope = rememberCoroutineScope()
        var dialog by remember { mutableStateOf(false) }
        var shakes by remember { mutableIntStateOf(0) }
        var banner by remember { mutableStateOf(false) }
        var paying by remember { mutableStateOf(false) }
        var failed by remember { mutableStateOf(false) }
        Example("System banner", inset = false) {
            SystemBanner("You are offline", status = Status.Warning, visible = banner)
            Button(if (banner) "Hide" else "Show", { banner = !banner }, Modifier.padding(horizontal = 16.dp), kind = ButtonKind.Secondary)
        }
        Example("Dialog that shakes on an error") { Button("Open", { dialog = true }, kind = ButtonKind.Secondary) }
        Example("Sliding button: fails the first time, then works") {
            SlidingButton(
                "Slide to pay",
                onComplete = {
                    val fails = !failed
                    failed = false
                    paying = true
                    scope.launch {
                        delay(1000)
                        failed = fails
                        paying = false
                    }
                },
                loading = paying,
                failed = failed,
                slideBackAfterMillis = 2000,
            )
        }
        Example("Active step") { ProgressBar(0.4f, segments = 4, pulseActiveSegment = true) }
        Dialog(
            dialog, { dialog = false }, "Enter the code", "Confirm", { shakes++ },
            description = if (shakes == 0) "Confirm shakes the dialog." else "That code is not right. Try again.",
            dismissText = "Cancel", shakeCount = shakes,
        )
    },
)

@Composable
private fun TransitionDemo(title: String, forward: () -> ContentTransform, back: () -> ContentTransform) {
    var page by remember { mutableIntStateOf(1) }
    Example(title) {
        AnimatedContent(
            targetState = page,
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(BaseRadius.large),
            transitionSpec = { if (targetState > initialState) forward() else back() },
        ) {
            val c = BaseTheme.colors
            Box(Modifier.fillMaxSize().background(if (it == 1) c.backgroundSecondary else c.backgroundAccentLight), Alignment.Center) {
                Text("Screen $it", color = c.contentPrimary, style = BaseTheme.typography.headingSmall)
            }
        }
        Button(if (page == 1) "Forward" else "Back", { page = 3 - page }, kind = ButtonKind.Secondary, size = ButtonSize.Small)
    }
}
