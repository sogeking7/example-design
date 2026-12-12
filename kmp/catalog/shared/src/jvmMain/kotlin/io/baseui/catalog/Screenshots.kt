package io.baseui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.theme.BaseTheme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/** Components that float above the screen, opened. */
private val overlays = listOf(
    Demo("Open dialog", "Overlays") {
        Dialog(
            true, {}, "Cancel your ride?", "Cancel ride", {},
            description = "Your driver is already on the way. You may have to pay a fee.", dismissText = "Keep ride", closeLabel = "Close",
        )
    },
    Demo("Open sheet", "Overlays") {
        Sheet(
            true, {}, title = "Payment", description = "Choose how to pay", leadingAction = { SheetAction("Cancel", {}) },
            dock = { ButtonDock { Button("Done", {}, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
        ) { listOf("Visa ••••4242", "Cash").forEach { ListItem(it, onClick = {}) } }
    },
    Demo("Open detent sheet", "Overlays") {
        Sheet(
            true, {}, state = rememberSheetState(SheetDetent.Middle), detents = setOf(SheetDetent.Middle, SheetDetent.Top), title = "Stops",
        ) { repeat(30) { ListItem("Stop ${it + 1}") } }
    },
    Demo("Open drawer", "Overlays") { Drawer(true, {}, width = 320.dp) { Heading("Filters") } },
    Demo("Open modal", "Overlays") { FullScreenModal(true, {}, "Add a card") { TextField("", {}, Modifier.padding(16.dp), label = "Name") } },
    Demo("Open menu", "Overlays") {
        Menu(true, {}, { Button("Options", {}) }, Modifier.padding(16.dp)) {
            Header("Trip")
            Item("Share status", {})
            Item("Edit", {}, description = "Change the destination", trailingText = "2 stops")
            Item("More", {}, submenu = true, selected = true)
            Divider()
            Item("Not available", {}, enabled = false)
            Item("Cancel", {}, destructive = true)
        }
    },
    Demo("Open tooltip", "Overlays") {
        Tooltip("Plan a ride up to 30 days ahead", true, {}, Modifier.padding(start = 24.dp, top = 120.dp)) { Button("Schedule", {}) }
    },
    Demo("Open popover", "Overlays") {
        Popover(
            "Ride with a favorite driver", true, {}, "Next", {}, Modifier.padding(start = 24.dp, top = 300.dp),
            description = "Pick someone you have ridden with.", progressText = "2 of 3", secondaryText = "Previous",
        ) { Button("Favorites", {}) }
    },
)

/** Renders every demo as a PNG in light and dark. */
fun main(args: Array<String>) {
    val folder = File(args.first()).apply { mkdirs() }
    for (demo in demos + overlays) for (dark in listOf(false, true)) {
        val scene = ImageComposeScene(width = 780, height = if (demo in overlays) 1688 else 2800, density = Density(2f)) {
            BaseTheme(darkTheme = dark) {
                Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary).padding(vertical = 16.dp)) { DemoContent(demo) }
            }
        }
        try {
            // A few frames let images, animations and measured layouts settle.
            repeat(40) { scene.render(it * 16_000_000L) }
            val image = scene.render(1_000_000_000L)
            val name = demo.name.lowercase().replace(' ', '-') + if (dark) "-dark" else ""
            File(folder, "$name.png").writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        } finally {
            scene.close()
        }
    }
    println("Rendered ${(demos.size + overlays.size) * 2} images to $folder")
}
