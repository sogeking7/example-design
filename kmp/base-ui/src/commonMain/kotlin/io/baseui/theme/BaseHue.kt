package io.baseui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

/** The hues Base uses for content that carries no status, such as tags and avatars. */
public enum class BaseHue {
    Gray,
    Red,
    Orange,
    Yellow,
    Green,
    Blue,
    Purple,
    Magenta,
    Teal,
    Lime,
}

@Composable
@ReadOnlyComposable
internal fun BaseHue.tagColors(): BaseTagColors = with(BaseTheme.colors.tags) {
    when (this@tagColors) {
        BaseHue.Gray -> gray
        BaseHue.Red -> red
        BaseHue.Orange -> orange
        BaseHue.Yellow -> yellow
        BaseHue.Green -> green
        BaseHue.Blue -> blue
        BaseHue.Purple -> purple
        BaseHue.Magenta -> magenta
        BaseHue.Teal -> teal
        BaseHue.Lime -> lime
    }
}
