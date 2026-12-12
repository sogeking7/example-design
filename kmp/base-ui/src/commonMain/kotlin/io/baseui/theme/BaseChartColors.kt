package io.baseui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colors for data. They are the same in both themes.
 *
 * The library draws no charts itself. Pick colors by the kind of data:
 * - Different things, such as cities: [series], from the start. Show at most five, and [moreSeries] only when you must.
 * - Amounts from high to low: one scale of one color, such as [blue].
 * - Amounts with more steps than one color allows: a scale of two colors, such as [navyTurquoiseSunflower].
 * - Values around a middle, such as zero or a target: [blueYellow], or [positiveNegative] for good and bad.
 *
 * Never rely on color alone: add labels or patterns.
 */
public object BaseChartColors {
    /** For up to five series, in this order: blue, turquoise, yellow, orange, navy. */
    public val series: List<Color> = colors("5B91F4 3CCECE FFC043 E28454 174291")

    /**
     * For the sixth series and on, in this order. Base's two pictures of this palette label Lime "#5B91F4" and "#A3D1DF",
     * which are the values of blue colors. The library takes Lime from the color of the swatch instead.
     */
    public val moreSeries: List<Color> = colors(
        "FF5B8C ABF0FF 6C78D3 6A126A F7DF90 F47AFF 169E9E FCB09B " +
            "0400C2 B0592D 9FD955 CFBEFF B8EBCD 3AA76D EA6B6B",
    )

    /** Gains, in a chart of gains and losses. */
    public val positive: Color = colors("3AA76D").single()

    /** Losses, in a chart of gains and losses. */
    public val negative: Color = colors("EA6B6B").single()

    /** From high to low. The other scales of one color work the same. */
    public val blue: ColorScale = scale(
        "5B91F4 91B5F8 C7D9FB",
        "5B91F4 84ADF7 ADC8FA D6E3FC",
        "5B91F4 7CA7F6 9DBDF8 BDD3FB DEE9FC",
        "5B91F4 7CA7F6 96B9F8 B1CAFA CADCFB E5EDFC",
    )

    public val turquoise: ColorScale = scale(
        "3CCECE 7CDEDE BCEEEE",
        "3CCECE 6DDADA 9EE7E7 CEF3F3",
        "3CCECE 63D8D8 8AE2E2 B1EBEB D8F5F5",
        "3CCECE 63D8D8 80DFDF A2E8E8 C0EFEF E0F7F7",
    )

    public val yellow: ColorScale = scale(
        "FFC043 FFD581 FFEABF",
        "FFC043 FFD072 FFE0A1 FFEFD0",
        "FFC043 FFCD69 FFD98E FFE6B4 FFF2D9",
        "FFC043 FFCD69 FFD685 FFE1A5 FFEBC3 FFF5E1",
    )

    public val orange: ColorScale = scale(
        "E28454 ECAD8C F5D5C5",
        "E28454 E9A37F F1C2AA F8E0D4",
        "E28454 E89D76 EEB598 F3CEBB F9E6DD",
        "E28454 E89D76 ECAF90 F1C4AD F6D7C8 FAEBE4",
    )

    public val navy: ColorScale = scale(
        "174291 6380B5 B0BFD9",
        "174291 5171AD 8BA1C8 C5D0E3",
        "174291 4568A7 748EBD A2B3D3 D1D9E9",
        "174291 4568A7 6884B7 90A5CA B4C2DC DAE1ED",
    )

    /** Two colors, for more steps than one color can show. The lightness carries the order. */
    public val navyTurquoiseSunflower: ColorScale = scale(
        "174291 2F9BB8 7DD4B9",
        "174291 277DAB 37BAC5 9DD7AE",
        "174291 236EA4 2F9BB8 3BC9CC B2D9A7",
        "174291 2065A0 2A89B0 33ADC0 5FD1C2 C4DBA1",
        "174291 1F609E 277DAB 2F9BB8 37BAC5 82D4B7 D1DC9D",
    )

    public val mintUltramarine: ColorScale = scale(
        "B8EBCD 6A85C8 0400C2",
        "B6E8CE 84A7CA 5063C7 0400C2",
        "B6E8CE 91B8CB 6A85C8 4251C6 0400C2",
        "B8EBCD 99C2CB 7A99C9 5A71C7 3946C5 0400C2",
        "B8EBCD 9EC9CB 84A7CA 6A85C8 5063C7 333EC5 0400C2",
    )

    public val plumAqua: ColorScale = scale(
        "6A126A 7E5798 99B1D5",
        "6A126A 79448C 8E8CBC 9FC7E3",
        "6A126A 743481 8368A4 939DC7 A5DCF2",
        "6A126A 712B7B 7F599A 8C86B8 98B0D4 A9EAFB",
        "6A126A 763A85 7F5899 897CB1 9197C3 9CBBDB ABF0FF",
    )

    public val aquaWatermelon: ColorScale = scale(
        "BCF3FF C8BED8 E48BB1",
        "BCF3FF C0CCE3 D6A5C5 EB80A9",
        "BCF3FF BCD3E9 CDB5D2 DE97BA EF79A3",
        "BCF3FF B9D9ED C7BFD9 D6A5C5 E38DB3 FA6594",
        "BCF3FF B7DBEF C4C4DD D2ACCB DC9ABD E884AC FF5C8D",
    )

    public val peacockYellow: ColorScale = scale(
        "169E9E 64AA80 F2BF49",
        "169E9E 4FA788 8CB071 F2BF49",
        "169E9E 44A58D 73AC7B A3B368 F2BF49",
        "169E9E 3BA490 64AA80 8CB071 B3B561 E7BD4D",
        "169E9E 49A68B 6AAB7E 89AF72 ABB465 CBB958 F2BF49",
    )

    /** Two colors around a neutral middle. This pair is the library's default: Base shows it first and names no default. */
    public val blueYellow: ColorScale = scale(
        "5B91F4 9DBDF8 EBEDF2 FFD98E FFC043",
        "5B91F4 97AFF4 E2E7F9 F1F1F1 FCE0B9 FFD081 FFC043",
        "5B91F4 8AA8F4 B0BFF3 D1D8F2 F1F1F1 FAE4C7 FFD89D FFCC72 FFC043",
        "5B91F4 82A3F4 A1B6F4 BEC9F3 D8DCF2 F1F1F1 F8E7CF FCDDAE FFD38C FFC969 FFC043",
    )

    public val blueWatermelon: ColorScale = scale(
        "5B91F4 9DBDF8 EBEDF2 FF9DBA FF5B8C",
        "5B91F4 97AFF4 E2E7F9 F1F1F1 FCC3CE FF93AC FF5B8C",
        "5B91F4 8AA8F4 B0BFF3 D1D8F2 F1F1F1 FACFD6 FFABBD FF86A4 FF5B8C",
        "5B91F4 82A3F4 A1B6F4 BEC9F3 D8DCF2 F1F1F1 F8D5DC FCBAC7 FF9DB3 FF7E9F FF5B8C",
    )

    public val positiveNegative: ColorScale = scale(
        "3AA76D 9DD3B6 F1F1F1 F5B5B5 EA6B6B",
        "3AA76D 7BC49D BCE1CD F1F1F1 F8CDCD F19C9C EA6B6B",
        "3AA76D 6BBD92 9DD3B6 CEE9DA F1F1F1 FADADA F5B5B5 EF9090 EA6B6B",
        "3AA76D 61B98A 89CAA7 B0DCC5 D8EDE2 F1F1F1 FBE1E1 F7C4C4 F2A6A6 EE8989 EA6B6B",
    )

    public val turquoiseClay: ColorScale = scale(
        "3CCECE 99E0E0 F0EEED D2A792 B0592D",
        "3CCECE 7DDBDB B8E6E6 F0EEED DDC2B4 C78F73 B0592D",
        "3CCECE 6CD8D8 9BE0E0 C6E9E9 F0EEED E2CDC3 D2A893 C18161 B0592D",
        "3CCECE 6ED8D8 87DDDD ACE4E4 CFEBEB F0EEED E5D6CE D8B7A6 CB987E BE7A57 B0592D",
    )
}

/** Colors for a number of steps. Ask for them with `scale[5]`. */
@Immutable
public class ColorScale internal constructor(private val options: List<List<Color>>) {
    /** The numbers of steps it has colors for. */
    public val steps: List<Int> get() = options.map { it.size }

    /** The colors for this number of [steps]. */
    public operator fun get(steps: Int): List<Color> =
        requireNotNull(options.find { it.size == steps }) { "This scale has ${this.steps.joinToString()} steps, not $steps" }
}

private fun scale(vararg rows: String) = ColorScale(rows.map(::colors))

private fun colors(hex: String): List<Color> = hex.split(' ').map { Color(0xFF000000 or it.toLong(16)) }
