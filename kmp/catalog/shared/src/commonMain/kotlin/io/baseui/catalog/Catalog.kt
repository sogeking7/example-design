package io.baseui.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Arrow_back
import io.baseui.components.*
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * One page of the catalog.
 *
 * @param scrolls false gives the content the whole page, for surfaces that fill the screen themselves.
 * @param header false leaves out the catalog's header, for a page that brings its own; it goes back with [LocalDemoBack].
 */
class Demo(
    val name: String,
    val group: String,
    val scrolls: Boolean = true,
    val header: Boolean = true,
    val content: @Composable ColumnScope.() -> Unit,
)

/** Leaves the open page, for a [Demo] without the catalog's header. */
internal val LocalDemoBack = staticCompositionLocalOf<() -> Unit> { {} }

val demos: List<Demo> = fontDemos + actionDemos + inputDemos + displayDemos + feedbackDemos + navigationDemos + headerMotionDemos + surfaceDemos + colorDemos + foundationDemos + logoDemos + motionDemos + motionLabDemos + labDemos

/**
 * The app: a list of all components and a page for each.
 *
 * @param page opens this page right away.
 * @param rtl lays the app out from right to left.
 * @param fontScale multiplies the text size of the system.
 */
@Composable
fun Catalog(page: String? = null, rtl: Boolean = false, fontScale: Float = 1f) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LocalLayoutDirection.current,
        LocalDensity provides Density(density.density, density.fontScale * fontScale),
    ) { App(page) }
}

@Composable
private fun App(page: String?) {
    val system = isSystemInDarkTheme()
    var chosen by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var open by rememberSaveable { mutableStateOf(page) }
    val dark = chosen ?: system
    var font by rememberSaveable { mutableStateOf(CatalogFont.Library) }
    // Kept between recompositions: a new value of a static local would draw every page again on each navigation.
    val fontChoice = remember(font) { FontChoice(font) { font = it } }
    CompositionLocalProvider(LocalFontChoice provides fontChoice) {
        BaseTheme(darkTheme = dark, typography = catalogTypography(font)) {
            Pages(open, { open = it }, dark) { chosen = it }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Pages(open: String?, onOpen: (String?) -> Unit, dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) {
        BackHandler(enabled = open != null) { onOpen(null) }
        val transitions = BaseTheme.transitions
        val pages = rememberSaveableStateHolder()
        AnimatedContent(open, transitionSpec = { if (targetState == null) transitions.drillBack() else transitions.drillForward() }) { name ->
            pages.SaveableStateProvider(name.orEmpty()) {
                val demo = demos.find { it.name == name }
                Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) {
                    if (demo == null) Home(dark, onDarkChange) { onOpen(it.name) } else DemoPage(demo) { onOpen(null) }
                }
            }
        }
    }
}

@Composable
private fun Home(dark: Boolean, onDarkChange: (Boolean) -> Unit, onOpen: (Demo) -> Unit) {
    val header = rememberNavigationHeaderState()
    Column(Modifier.nestedScroll(header.connection)) {
        NavigationHeader("Base", state = header)
        LazyColumn(contentPadding = WindowInsets.navigationBars.asPaddingValues()) {
            item { ListItem("Dark theme", trailing = { Switch(dark, null) }, onClick = { onDarkChange(!dark) }) }
            demos.groupBy { it.group }.forEach { (group, pages) ->
                // Groups and pages key apart: a page may share its group's name, as "Design test" does, and a key
                // used twice in a lazy list crashes the app at launch.
                item("group:$group") { SectionHeading(group) }
                items(pages, { "page:${it.name}" }) { ListItem(it.name, trailing = { ListItemChevron() }, onClick = { onOpen(it) }) }
            }
        }
    }
}

@Composable
private fun DemoPage(demo: Demo, onBack: () -> Unit) {
    if (!demo.header) {
        CompositionLocalProvider(LocalDemoBack provides onBack) { Column(Modifier.fillMaxSize()) { demo.content(this) } }
        return
    }
    Column {
        NavigationHeader(demo.name, navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", onBack) })
        if (!demo.scrolls) return@Column demo.content(this)
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars).padding(vertical = 16.dp),
        ) { DemoContent(demo) }
    }
}

@Composable
fun DemoContent(demo: Demo) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { demo.content(this) }
}

/** A labelled group of examples with the page's margins. */
@Composable
internal fun Example(title: String? = null, inset: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = if (inset) 16.dp else 0.dp),
        Arrangement.spacedBy(8.dp),
    ) {
        if (title != null) {
            Text(
                title,
                Modifier.padding(horizontal = if (inset) 0.dp else 16.dp),
                BaseTheme.colors.contentTertiary,
                BaseTheme.typography.labelSmall,
            )
        }
        content()
    }
}

@Composable
internal fun Flow(content: @Composable FlowRowScope.() -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** A look that a page holds still, to show it next to the others as the Figma file does. */
internal enum class Held { Pressed, Focused }

/**
 * An interaction source that stays in [state], for the `interactionSource` of a component: it then looks pressed or
 * focused without a finger or a keyboard. A real tap still works on top of it.
 *
 * Each listener gets the held interaction first. A source that only emitted it once would lose it: an interaction source
 * keeps nothing for listeners that come later, and a text field starts listening after the page's first effects ran.
 */
@Composable
internal fun rememberHeld(state: Held): MutableInteractionSource =
    remember(state) { HeldInteractionSource(if (state == Held.Pressed) PressInteraction.Press(Offset.Zero) else FocusInteraction.Focus()) }

private class HeldInteractionSource(private val held: Interaction) : MutableInteractionSource {
    private val live = MutableSharedFlow<Interaction>(extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    override val interactions: Flow<Interaction> = flow {
        emit(held)
        emitAll(live)
    }
    override suspend fun emit(interaction: Interaction) = live.emit(interaction)
    override fun tryEmit(interaction: Interaction): Boolean = live.tryEmit(interaction)
}

/** One variant with its Figma name below it, for parts that have no text of their own, such as a badge or a spinner. */
@Composable
internal fun Variant(name: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        content()
        Text(name, color = BaseTheme.colors.contentTertiary, style = BaseTheme.typography.paragraphSmall)
    }
}

/** The title of a group of variants, named as in the Figma file: "Rect Primary", "Size", "State". */
@Composable
internal fun VariantGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Heading(title, Modifier.padding(horizontal = 16.dp).padding(top = 8.dp), BaseTheme.colors.contentPrimary, BaseTheme.typography.headingXSmall)
        content()
    }
}
