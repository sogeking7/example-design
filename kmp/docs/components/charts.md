# Charts

Pictures of numbers: bars, lines, shares, flows. Code: `BaseChartColors` in `io.baseui.theme` has the colors. Not in the
library: a chart component. This guide has what you need to build one with Canvas or any chart library. Base status: current.

Source: https://base.uber.com/6d2425e9f/p/61b6c1

## Use it for

- Showing a trend, a comparison, a distribution, a share or a relation faster than numbers could.

## Use something else

| Need | Use |
|---|---|
| Exact values that people look up | [Table](table.md) |
| One number, or two | the number itself in a large style, with a trend arrow |
| Progress of a task | [ProgressBar](progress-bar.md), [ProgressCircle](progress-circle.md) |
| A rating | [DescriptiveRating](star-rating.md) |

Base's chart page names only the table. The other rows are the library's own advice.

## Choose the type

Answer three questions: What do you want to show? How many variables do you have? Does it change over time?

| You want to show | Over time | Not over time |
|---|---|---|
| Comparison: which is larger | line, several lines, vertical bars | vertical bars, bars ordered by size, grouped bars |
| Ranking and how it changes | bump chart | bars ordered by size, stacked bars ordered by size |
| Change | line, sparkline, bars, stacked bars, grouped bars | |
| Distribution: how often each value occurs | heatmap, histogram | heatmap, histogram, area, bell curve |
| Composition: parts of a whole | stacked area, 100% stacked area, 100% stacked bars, stacked bars | pie, donut, treemap |
| How single steps add up to a result | waterfall | |
| Relation of two variables | scatter plot | scatter plot |
| Relation of three variables | bubble chart | bubble chart |
| Flow between steps or groups | | sankey |
| Open, close, high and low | | candlestick |
| Two measures at once, such as amount and rate | combination of bars and line | combination of bars and line |
| Many exact values | [table](table.md) | [table](table.md) |

## Types and their rules

| Type | Data | Rules |
|---|---|---|
| Vertical bars | one value per category or time step | Small gaps between bars. Flat ends only: no rounded ends, no 3D (the library's own rule) |
| Horizontal bars | as above | For long labels. Never rotate or cut labels to fit vertical bars |
| Stacked bars | total and its parts, two categories | Compares totals. Only the part at the base line can be compared well |
| 100% stacked bars | shares of a whole | All bars have the same length. The totals are lost. Parts at both ends can be compared |
| Grouped bars | one value for two categories | One color per item of the group, the same in each group |
| Waterfall | start, gains and losses, end | Start and end stand on the base line, the steps between float. Gains green, losses red, dotted line at the start value |
| Histogram | how often values fall into each range | Bars stand 1 apart. Clearer than a line for the amount per range. A line is better to compare the distribution of two groups |
| Bell curve | a normal distribution | The only line that is smooth (the library's own rule) |
| Line | change over time | At most 5 lines, unless they are well apart. Straight segments: MUST NOT smooth them, it shows values that do not exist. MUST NOT be used for categories: use bars |
| Comparison line | this period and an earlier one | The earlier one is dotted |
| Sparkline | trend in a line of text or a table cell | Small, no axes, no labels. At most start, end, lowest and highest number next to it |
| Bump chart | rank over time | Ring at each point, vertical grid lines |
| Area | amount over time | A line with color down to the base line |
| Stacked area | total and its parts over time | Each layer sits on the one below. Only the lowest layer and the total can be read exactly |
| 100% stacked area | shares over time | All layers together always fill the height |
| Pie | parts of one whole | With more than 5 slices, consider another type. Starts at 12 o'clock. Largest first, or the natural order. Compare each slice with the whole, not with each other |
| Donut | as pie | The center holds the total or the main value |
| Scatter plot | two numbers per item | With very many points they cover each other: use a heatmap. A trend line helps |
| Bubble chart | three numbers per item: x, y, size | The AREA follows the value, not the radius (radius = square root). Few bubbles, partly transparent |
| Treemap | large sets with levels, in little space | Area and color can carry two different values. Tap opens the next level |
| Sankey | flow from many to many | Nodes and links. The width of a link is its amount |

Order the categories by size, unless they have their own order, such as months, sizes or ages.

## Anatomy

| Part | Required | Notes |
|---|---|---|
| Title | no | Leave it out when the screen already says it |
| Legend | no | May be left out, depending on the data. Base's one-series charts come with and without one |
| Y axis and labels | yes, except pie, donut, treemap, sankey, sparkline | At the start. It may be at the end |
| X axis and labels | same | Below. It may be above |
| Grid lines | recommended | Horizontal for most charts. Both directions when people must read exact points |
| The marks: bars, lines, points | yes | |

Base leaves axes and grid lines to the designer: "yes" and "recommended" for them are the library's own.

## Rules

- MUST use `BaseChartColors`. MUST NOT use the colors of the interface for data: blue means safety in Base, black means an
  action.
- MUST keep labels from touching. Show every second or third one, or only the one at the touched point.
- MAY show labels only on touch when there is no room for all: a vertical line at the touched point and its label.
- MUST NOT rely on color alone, see [Accessibility](#accessibility).
- SHOULD draw tick marks only when they make the chart clearer.
- SHOULD draw grid lines dotted when they compete with the data.
- SHOULD place the labels of the grid either on top of the line or centered on it. Keep one way in the whole app (the
  library's own rule).
- Legend marker: a short line for lines, bump charts and trend lines, a circle for scatter and bubble charts, a square for all
  others.

## Content

- Title: what is measured and for when (the library's own rule), in sentence case: "Trips per week".
- Labels: numbers with a unit: "12,000", "40%". No K, M or B, even when space is tight: for a million or more, numerals and
  words, "3 million". One format per axis (the library's own rule).

## Specs

Base publishes no table of sizes. These values are measured in its pictures, drawn 638 wide. On a phone, keep strokes, gaps and
text, and let the width of bars follow the space.

| Part | Value |
|---|---|
| Grid line | 1, E2E2E2 |
| Axis line | 1, 5E5E5E |
| Tick mark | 1 wide, 5 long, 5E5E5E |
| Axis and legend text | 12 (`paragraphXSmall`), 757575 |
| Title | 18 (`labelLarge`), `contentPrimary` |
| Legend marker | square 12 x 12, or line 12 x 3. 7 to the text |
| Vertical bars | bar and gap about equally wide: 37 and 38 |
| Horizontal bars | 37 high, gap 18 |
| Grouped bars, vertical | 17 wide, 1 inside the group, 22 between groups |
| Grouped bars, horizontal | 11 high, 2 inside the group, 18 between groups |
| Histogram | gap 1 |
| Line | 3, straight joints |
| Area | fill of the series color at 50%, with a line of 3 on top |
| Stacked area | full color, a line of 3 in the background color between layers |
| Pie and donut | thin line in the background color between slices. Donut ring 22 wide at a diameter of 245 |
| Center of a donut | small label, below it the value in bold |
| Bubbles | about 90% opacity |
| Links of a sankey | about 50% opacity |
| Treemap | 1 to 2 in the background color between tiles |
| Trend line | thin, F25138 |
| Waterfall | start and end `series[0]`, gains 49CB80, losses F25138. Not `positive` and `negative` of `BaseChartColors` |
| Comparison line | the earlier period in `series[1]`, as round dots: 3 wide, one every 6 |

Base's waterfall pictures disagree: those under "Chart types" and "Part to whole" draw gains 49CB80 and losses F25138,
the one under "Flow" draws 048848 and EA6B6B. The values above follow the first two.

In the dark theme Base shows its palette on a dark background but gives no values for lines and text. Use tokens there, and
best in both themes: grid `borderOpaque`, axis line and text `contentTertiary`, title `contentPrimary`, gaps
`backgroundPrimary`.

## Colors

`BaseChartColors` holds all of them. They are the same in the light and the dark theme.

### Series: up to 5

`BaseChartColors.series`. Take them from the start, in this order.

| # | Name | Hex | Text on it |
|---|---|---|---|
| 1 | Blue | `5B91F4` | black or white |
| 2 | Turquoise | `3CCECE` | black or white |
| 3 | Yellow | `FFC043` | black |
| 4 | Orange | `E28454` | black or white |
| 5 | Navy | `174291` | white |

### Series: 6 and more

`BaseChartColors.moreSeries`. Only when five are not enough, or for a special case. Again from the start.

| # | Name | Hex | Text on it |
|---|---|---|---|
| 6 | Watermelon | `FF5B8C` | black or white |
| 7 | Aqua | `ABF0FF` | black |
| 8 | Blueberry | `6C78D3` | white |
| 9 | Plum | `6A126A` | white |
| 10 | Sunflower | `F7DF90` | black |
| 11 | Jewel | `F47AFF` | black or white |
| 12 | Peacock | `169E9E` | white |
| 13 | Salmon | `FCB09B` | black |
| 14 | Ultramarine | `0400C2` | white |
| 15 | Clay | `B0592D` | white |
| 16 | Lime | `9FD955` | black |
| 17 | Lavender | `CFBEFF` | black |
| 18 | Mint | `B8EBCD` | black |
| 19 | Positive green, also `BaseChartColors.positive` | `3AA76D` | black or white |
| 20 | Negative red, also `BaseChartColors.negative` | `EA6B6B` | black or white |

Base's two pictures of this palette label Lime "#5B91F4" and "#A3D1DF", which are blues. The library takes `9FD955` from the
color of the swatch.

- Use full opacity for text on a color. At 75% or 50% it may become unreadable, above all on Mint, Aqua, Lavender, Yellow,
  Sunflower, Salmon, Ultramarine, Navy, Plum and Blueberry.
- Calculated from the hex values, not from Base: on white, Turquoise, Yellow, Aqua, Sunflower, Salmon, Lime, Lavender and Mint
  have a contrast below 2:1. On the dark `backgroundPrimary`, Navy, Plum and Ultramarine do. Give such marks a label or an
  outline, or pick another color of the list for that theme.

### Which kind of scale

| Data | Colors |
|---|---|
| Categories without order (cities) or with order (small, medium, large) | different colors, from the lists above |
| Numbers, low to high | sequential: steps of one color. Light is low, dark is high |
| Two crossed measures, or more steps than one color allows | sequential with several hues. The lightness carries the order, not the hue |
| Numbers with a meaningful middle: zero, average, target | divergent: two colors with a neutral middle. It stresses both extremes |

### Scales

Each scale holds the exact steps of Base. Ask for the number of steps you need: `BaseChartColors.blue[5]` is a list of 5 colors.
Other numbers throw an error; `steps` lists the ones a scale has.

| Kind | `BaseChartColors` | Steps |
|---|---|---|
| Sequential, one color | `blue`, `turquoise`, `yellow`, `orange`, `navy` | 3 to 6 |
| Sequential, several hues | `navyTurquoiseSunflower`, `mintUltramarine`, `plumAqua`, `aquaWatermelon`, `peacockYellow` | 3 to 7 |
| Divergent | `blueYellow` (the library's default; Base names none), `blueWatermelon`, `positiveNegative`, `turquoiseClay` | 5, 7, 9, 11 |

- Sequential scales start with the high values, except `mintUltramarine` and `aquaWatermelon`: they start with their light end.
  Use `reversed()` to turn a scale around.
- The middle color of a divergent scale is the neutral value. The list runs in the order of the name: `positiveNegative` starts
  with the gains.
- Use green and red only for good and bad.

### Continuous scales

- Sequential gradient: from the full color to its 20% tint.
- Divergent gradient: from one end color over `EBEDF2` to the other.
- Your own steps: the difference between two neighbors MUST be visible. Aim for a color difference (Delta E 2000) above 5, and
  never below 5 with 7 steps. Fewer steps allow larger differences.

## Code

The chart heights, insets and label distances in these samples are the library's own; Base gives none.

```kotlin
// Vertical bars on Canvas. A screen reader gets one sentence for the whole chart.
// top level
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

/** [step] is the distance between two grid lines. */
@Composable
fun BarChart(values: List<Pair<String, Int>>, step: Int, summary: String, modifier: Modifier = Modifier) {
    val c = BaseTheme.colors
    val measurer = rememberTextMeasurer()
    val label = BaseTheme.typography.paragraphXSmall.copy(color = c.contentTertiary)
    val lines = (values.maxOf { it.second } + step - 1) / step

    Canvas(modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = summary }) {
        val start = measurer.measure("${lines * step}", label).size.width + 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 24.dp.toPx()
        for (line in 0..lines) {
            val y = bottom - (bottom - top) * line / lines
            drawLine(if (line == 0) c.contentTertiary else c.borderOpaque, Offset(start, y), Offset(size.width, y), 1.dp.toPx())
            val text = measurer.measure("${line * step}", label)
            drawText(text, topLeft = Offset(0f, y - text.size.height / 2))
        }
        val slot = (size.width - start) / values.size
        values.forEachIndexed { index, (name, value) ->
            val height = (bottom - top) * value / (lines * step)
            val x = start + slot * index
            drawRect(BaseChartColors.series[0], Offset(x + slot / 4, bottom - height), Size(slot / 2, height))
            val text = measurer.measure(name, label)
            drawText(text, topLeft = Offset(x + (slot - text.size.width) / 2, bottom + 4.dp.toPx()))
        }
    }
}

@Composable
fun TripsCard() {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
        Heading("Trips this week", style = BaseTheme.typography.labelLarge)
        BarChart(
            values = listOf("Mon" to 4, "Tue" to 7, "Wed" to 5, "Thu" to 9, "Fri" to 12),
            step = 4,
            summary = "Bar chart of trips this week. Monday 4, Tuesday 7, Wednesday 5, Thursday 9, Friday 12.",
        )
    }
}
```

```kotlin
// Line with straight segments, and a dotted line in the second series color for the earlier period.
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

val thisWeek = listOf(12f, 18f, 15f, 22f, 30f)
val lastWeek = listOf(10f, 11f, 17f, 16f, 21f)

Canvas(
    Modifier.fillMaxWidth().height(160.dp).semantics {
        contentDescription = "Line chart of earnings. This week they rise from 12 to 30 dollars a day, last week from 10 to 21."
    },
) {
    fun path(values: List<Float>) = Path().apply {
        values.forEachIndexed { index, value ->
            val point = Offset(size.width * index / (values.size - 1), size.height * (1 - value / 32))
            if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
    }
    // Round dots: dashes of length 0 with round ends, one every 6.
    val dots = PathEffect.dashPathEffect(floatArrayOf(0f, 6.dp.toPx()))
    drawPath(path(lastWeek), BaseChartColors.series[1], style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = dots))
    drawPath(path(thisWeek), BaseChartColors.series[0], style = Stroke(3.dp.toPx()))
}
```

Canvas does not mirror itself in right-to-left layouts, and Base does not say how charts look there. Check
`LocalLayoutDirection.current` when your app supports such a language.

## Accessibility

- About 8% of men and fewer than 1% of women see colors differently. Most of them confuse red and green. Trouble with blue is
  very rare.
- MUST NOT carry meaning with color alone. Add labels at the marks, different line styles or markers, or order.
- For red-green color blindness, these colors look alike. Do not place two of one group next to each other:
  - Mint, Salmon, Sunflower
  - Lime, Orange, Yellow
  - Clay, Negative red, Positive green
  - Turquoise, Watermelon
  - Aqua, Lavender, Jewel, Peacock
  - Blueberry, Blue, Navy
- Base calls the five series colors very accessible as a group. Prefer them, and check the chart in a color blindness
  simulator.
- Green and red for gains and losses need a second sign: a plus or minus, as Base marks them. An arrow or the position
  above and below zero also work (the library's own).
- Base asks for alt text on graphs ([Alternative text](../accessibility/alternative-text.md)) but gives no wording. A Canvas is
  silent, so give it a `contentDescription`: type, subject, main
  message, and the values when there are few. With many values offer the same data as a [Table](table.md).
