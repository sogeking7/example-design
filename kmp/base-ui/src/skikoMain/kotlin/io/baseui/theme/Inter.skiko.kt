package io.baseui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlin.io.encoding.Base64

/** One variable font for all weights, decoded once, when the first type scale is built. */
internal actual val InterFamily: FontFamily by lazy {
    val data = Base64.decode(InterData.joinToString(""))
    FontFamily(
        listOf(400, 500, 700, 800).map { weight ->
            Font(
                identity = "base-ui Inter $weight",
                data = data,
                weight = FontWeight(weight),
                variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
            )
        },
    )
}
