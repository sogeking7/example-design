# Color

Every color of the library as a named token with a light and a dark value. Code: `BaseTheme.colors`, `BaseTheme.primitives`, `BaseHue` and `BaseChartColors` in `io.baseui.theme`. Base status: current, v1.0.

Source: the color pages of the site (https://base.uber.com/6d2425e9f/p/797362, https://base.uber.com/6d2425e9f/p/33fa5e) are not public. The values here come from Base Web, the npm package `baseui` 18.2.0, which the library is generated from. Nine light values follow the "Color" page of Base's Figma file instead, where it differs from Base Web: `backgroundInverseSecondary`, `borderOpaque`, `rewardsTier2`, blue 600 (with `safety` and `rewardsTier1`), gray 300 and amber 200, 800 and 900. The rules come from the public pages: [accessibility](https://base.uber.com/6d2425e9f/p/4462ce), [states](https://base.uber.com/6d2425e9f/p/65ae6d), [selection](https://base.uber.com/6d2425e9f/p/464328), [elevation](https://base.uber.com/6d2425e9f/p/5483ad) and the component pages. The column "Use it for" follows the token names and the components that use them.

## Code

```kotlin
val colors = BaseTheme.colors
Row(Modifier.fillMaxWidth().background(colors.backgroundPrimary).padding(16.dp)) {
    Column(Modifier.weight(1f)) {
        Text("Visa ending in 4242", color = colors.contentPrimary)
        Text("Expired", color = colors.contentNegative, style = BaseTheme.typography.paragraphSmall)
    }
    Icon(BaseIcons.Filled.Error, contentDescription = null, tint = colors.contentNegative)
}
```

`BaseTheme` follows the light or dark setting of the phone. Change single tokens with `copy`, once for each theme:

```kotlin
// top level
@Composable
fun App(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) {
        BaseDarkColors.copy(backgroundAccent = Color(0xFF1F6F5C))
    } else {
        BaseLightColors.copy(backgroundAccent = Color(0xFF12805C))
    }
    BaseTheme(darkTheme = dark, colors = colors, content = content)
}
```

## How to pick a token

1. Start with the background of the surface.
2. Take the content token that belongs to it:

| Background | Text and icons |
|---|---|
| `backgroundPrimary`, `backgroundSecondary`, `backgroundTertiary` | `contentPrimary`, `contentSecondary`, `contentTertiary` |
| `backgroundInversePrimary`, `backgroundInverseSecondary` | `contentInversePrimary`, `contentInverseSecondary`, `contentInverseTertiary` |
| `backgroundAccent`, `backgroundNegative`, `backgroundPositive` | `contentOnColor` |
| `backgroundWarning` | `contentPrimary` |
| `backgroundAccentLight`, `backgroundNegativeLight`, `backgroundWarningLight`, `backgroundPositiveLight` | `contentPrimary` |
| `backgroundAlwaysDark` | `contentOnColor` |
| `backgroundAlwaysLight` | `contentOnColorInverse` |
| `backgroundStateDisabled` | `contentStateDisabled` |
| a primitive of 500 and darker, in light theme values | `contentOnColor` |
| a primitive of 400 and lighter, in light theme values | `contentOnColorInverse` |

3. Use a status color only when the content has that status.

## Background tokens

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `backgroundPrimary` | #FFFFFF | #161616 | The screen, cards, sheets, the selected part of a segmented control |
| `backgroundSecondary` | #F3F3F3 | #292929 | Quiet areas inside a screen, the light part of a placeholder |
| `backgroundTertiary` | #E8E8E8 | #383838 | Secondary buttons, fields, tracks of a switch, progress bar or segmented control, placeholders |
| `backgroundInversePrimary` | #000000 | #C4C4C4 | Primary buttons, selected buttons and dates, the handle of a sliding button |
| `backgroundInverseSecondary` | #4B4B4B | #ABABAB | Snackbars, tooltips |
| `backgroundStateDisabled` | #F3F3F3 | #292929 | Any disabled background |
| `backgroundOverlay` | black 50% | black 70% | Dims the screen behind a dialog, sheet or drawer |
| `backgroundOverlayArt` | black 0% | black 16% | Dims artwork in the dark theme, below the text. Fully transparent in the light theme. `MessageCard` draws it itself |
| `backgroundAlwaysDark` | #000000 | #292929 | A dark surface that stays dark in both themes, such as a page control on a photo |
| `backgroundAlwaysLight` | #FFFFFF | #DEDEDE | A light surface that stays light in both themes, such as a message card |

## Content tokens

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `contentPrimary` | #000000 | #DEDEDE | Titles, labels, body text and most icons. The default of `Text` and `Icon`. |
| `contentSecondary` | #4B4B4B | #C4C4C4 | Descriptions and supporting lines |
| `contentTertiary` | #5E5E5E | #ABABAB | Hints, placeholder text, empty checkboxes, radios and stars, inactive tabs |
| `contentStateDisabled` | #A6A6A6 | #5D5D5D | Any disabled text or icon |
| `contentInversePrimary` | #FFFFFF | #000000 | Text and icons on `backgroundInversePrimary` and `backgroundInverseSecondary` |
| `contentInverseSecondary` | #DDDDDD | #383838 | Supporting text on an inverse background |
| `contentInverseTertiary` | #A6A6A6 | #484848 | The quietest text on an inverse background |
| `contentOnColor` | #FFFFFF | #DEDEDE | Text and icons on a strong color: accent, negative, positive, most tags and avatars |
| `contentOnColorInverse` | #000000 | #000000 | Text and icons on a light color in both themes: yellow, light message cards |

## Border tokens

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `borderOpaque` | #E8E8E8 | #292929 | Edges of cards and fields, dividers. Decorative: too light to carry meaning |
| `borderTransparent` | black 8% | #DEDEDE 8% | The same edge on a background that is not plain |
| `borderSelected` | #000000 | #DEDEDE | The selected or active item: fields, cards, tiles, tabs, 3 wide on large elements |
| `borderStateDisabled` | #F3F3F3 | #292929 | Edge of a disabled element |
| `borderInverseOpaque` | #4B4B4B | #484848 | Edges and spinner tracks on an inverse background |
| `borderInverseTransparent` | white 20% | #161616 20% | The same on a background that is not plain |
| `borderInverseSelected` | #FFFFFF | #161616 | Selected item on an inverse background |
| `borderAccent` | #FF640A | #FF640A | Focus ring around an element, 3 wide, 2 around a link |

## Status tokens

| Meaning | Strong background | Light | Dark | Light background | Light | Dark | Text and icon | Light | Dark |
|---|---|---|---|---|---|---|---|---|---|
| Information, progress, links to new things | `backgroundAccent` | #FF640A | #AB5727 | `backgroundAccentLight` | #FFF0E9 | #401F0C | `contentAccent` | #C54600 | #FF640A |
| Error, danger, destructive | `backgroundNegative` | #DE1135 | #A32C34 | `backgroundNegativeLight` | #FFF0EE | #4A1216 | `contentNegative` | #DE1135 | #DE5B5D |
| Needs attention, not yet an error | `backgroundWarning` | #F6BC2F | #7A5616 | `backgroundWarningLight` | #FDF2DC | #39240A | `contentWarning` | #9F6402 | #AE8523 |
| Success, completed | `backgroundPositive` | #0E8345 | #306C44 | `backgroundPositiveLight` | #EAF6ED | #162F1E | `contentPositive` | #0E8345 | #5C9D70 |

| Border | Light | Dark | Light border | Light | Dark |
|---|---|---|---|---|---|
| `borderAccent` | #FF640A | #FF640A | `borderAccentLight` | #FFB48C | #8C4922 |
| `borderNegative` | #DE1135 | #C33840 | `borderNegativeLight` | #FFB2AB | #A32C34 |
| `borderWarning` | #9F6402 | #916C1A | `borderWarningLight` | #FFD688 | #7A5616 |
| `borderPositive` | #0E8345 | #3D8351 | `borderPositiveLight` | #7FD99A | #306C44 |

- The strong background is for high severity, the light one for low severity.
- Use the status borders for fields and other controls that show a result, for example `borderNegative` around a field with an error.

## Rules

- MUST use a token of `BaseTheme.colors` for every color. A fixed color does not change in the dark theme. Inside the library `ColorRuleTest` fails on a color written by hand: Telegram gives the motion, Base gives every color (the owner, 2026-12-15).
- MUST check each screen in both themes. The dark theme is easier to read for people with low vision and in the dark, and it is a safety feature for people who drive at night.
- MUST NOT show meaning by color alone. Add text, an icon, an underline or a change of shape. Red and green look alike to many people.
- MUST reach these contrasts:

| What | Contrast |
|---|---|
| Text of 18 and smaller | 4.5:1 |
| Text of 19 and larger | 3:1 |
| Icons, edges of inputs and controls, selected and focused states | 3:1 |

- MUST put a solid background behind an icon or text on a map or photo. Use `FloatingHeaderButton`, or a button with `backgroundSafe = true`.
- MUST NOT change the background of a Base component outside of what its guide allows. Sliding buttons, tiles, tooltips, banners, cards, message cards and navigation headers allow it. Buttons of Base 2.0, badges and snackbars do not.
- MUST use a semantic token when you do change a background, and check that text, icons and buttons stay readable on it, in each of their states.
- MUST use status colors for status, not for decoration.
- MUST NOT invert an illustration or photo in the dark theme. Draw `backgroundOverlayArt` over artwork on a surface of your own, below the text.
- SHOULD keep list rows in the high-contrast colors: `contentPrimary` on `backgroundPrimary`.
- SHOULD use a primitive only when no semantic token fits, such as the fill of a campaign card.
- SHOULD extend a colored header into the content below it. Otherwise the color stops suddenly.
- MUST NOT use pink for women and blue for men in charts and illustrations.

### States

| State | Color |
|---|---|
| Disabled | text and icons `contentStateDisabled`, background `backgroundStateDisabled`, pictures at 40% opacity: `Modifier.dimWhenDisabled()` on a picture in a `ListItem` or `Tile` |
| Hover | 4% black on light elements, 10% white on dark ones |
| Pressed | 8% black on light elements, 20% white on dark ones. Android shows it as the system's ripple, iOS as a highlight of the whole element |
| Focused | `borderAccent`, 3 wide, 2 around a link. Built into the components |
| Selected, small element such as a button | `backgroundInversePrimary` with `contentInversePrimary` |
| Selected, large element such as a tile, list item or field | `borderSelected`, 3 wide |
| Error | `borderNegative` or `contentNegative`, with an icon and a message |
| Text selected in a field | handles `contentAccent`, background `contentAccent` at 30%. Set by `BaseTheme`. The library's own: Base gives no selection colors |

### Artwork of an empty state

| Case | Color |
|---|---|
| First use, onboarding | black |
| Success | green |
| Warning | yellow |
| Failure | red |

## Contrast of common pairs

Calculated from the values above, light / dark. Limits: 4.5 for text up to 18, 3 for larger text, icons and edges.

| Text or icon | on `backgroundPrimary` | on `backgroundSecondary` | on `backgroundTertiary` |
|---|---|---|---|
| `contentPrimary` | 16.9 / 13.5 | 15.2 / 10.8 | 13.8 / 8.7 |
| `contentSecondary` | 8.7 / 10.4 | 7.9 / 8.3 | 7.1 / 6.7 |
| `contentTertiary` | 6.5 / 7.9 | 5.8 / 6.3 | 5.3 / 5.1 |
| `contentAccent` | 4.6 / 5.3 | 4.1 / 4.3 | 3.7 / 3.5 |
| `contentNegative` | 5.0 / 5.0 | 4.5 / 4.0 | 4.0 / 3.2 |
| `contentWarning` | 4.9 / 5.3 | 4.4 / 4.3 | 4.0 / 3.5 |
| `contentPositive` | 4.8 / 5.6 | 4.3 / 4.5 | 3.9 / 3.6 |
| `contentStateDisabled` | 2.4 / 2.7 | 2.2 / 2.2 | 2.0 / 1.8 |
| `borderOpaque` | 1.2 / 1.2 | 1.1 / 1.0 | 1.0 / 1.2 |
| `borderSelected` | 21.0 / 13.5 | 18.9 / 10.8 | 17.1 / 8.7 |
| `borderAccent` | 4.6 / 3.7 | 4.1 / 2.9 | 3.7 / 2.4 |

- On a gray or light status background, the status colors fall below 4.5. Write small text in `contentPrimary` there, and keep the status color for the icon.
- `contentOnColor` on `backgroundAccent`, `backgroundNegative` and `backgroundPositive` is between 4.6 and 5.3 in both themes.
- `contentOnColor` on `backgroundWarning` is only 1.7 in the light theme. Use `contentPrimary`.
- `borderOpaque` is decorative. A line that has a meaning needs 3:1, for example `contentTertiary`.

## Overlay tokens

`BaseTheme` sets a click indication that draws these. `Modifier.clickable` inside a `BaseTheme` uses it without extra code.

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `hoverOverlayAlpha` | black 4% | white 10% | Hover on a light element |
| `hoverOverlayInverseAlpha` | white 10% | black 4% | Hover on a dark element |
| `pressedOverlayAlpha` | black 8% | white 20% | Press on a light element |
| `pressedOverlayInverseAlpha` | white 20% | black 8% | Press on a dark element |
| `hoverNegativeAlpha` | #DE1135 10% | #A32C34 40% | Hover on a destructive text button |
| `pressedNegativeAlpha` | #DE1135 15% | #A32C34 60% | Press on a destructive text button |

## Brand tokens

By default they are the brand orange #FF640A and its shades, the library's own: Base's default is blue #266EF1. The accent tokens (`backgroundAccent`, `contentAccent`, `borderAccent` and their light forms) are the same orange. Text in the accent color is the darker #C54600 on light themes, because #FF640A on white has a contrast of only 3:1; white text on `backgroundAccent` has the same 3:1 in the light theme, so keep it short and bold. Replace them with `copy` to bring in your own brand color.

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `brandBackgroundPrimary` | #FF640A | #AB5727 | A strong surface in the brand color |
| `brandBackgroundSecondary` | #FFF0E9 | #401F0C | A light brand surface |
| `brandBackgroundTertiary` | #FFFFFF | #FFFFFF | A white element on a brand surface, such as a button of kind `OnBrand` |
| `brandBackgroundDisabled` | #FFF0E9 | #401F0C | Disabled brand surface |
| `brandContentPrimary` | #C54600 | #FF640A | Brand-colored text and icons on a neutral background |
| `brandContentOnPrimary` | #000000 | #FFFFFF | Text on `brandBackgroundPrimary` |
| `brandContentOnSecondary` | #A33B04 | #ED9E74 | Text on `brandBackgroundSecondary` |
| `brandContentOnTertiary` | #000000 | #000000 | Text on `brandBackgroundTertiary` |
| `brandContentOnGradient` | #FFFFFF | #FFFFFF | Text on a brand gradient |
| `brandContentDisabled` | #FFB48C | #8C4922 | Disabled brand text |
| `brandBorderAccessible` | #C54600 | #FF640A | A brand border that must be seen |
| `brandBorderSubtle` | #FEE2D4 | #8C4922 | A decorative brand border |

The logotype and the app icon of the catalog are the library's own: Base gives no logo. They come from the Ushu project (`mobile-apps/ushu-delivery`): the mark is its `branding/ushu-mark.svg`, and the iOS icon is a copy of its Icon Composer document `branding/icon-composer/logo.icon` as the owner edited it on 2026-12-13: a plain black mark on a solid orange (the copy turns the glass of the mark off, the owner, 2026-12-13) (display-p3 0.97909, 0.52795, 0.24548), the mark's 300 box at 717 of a 1024 side (scale 2.39), moved 7 left and 53 down. In the catalog's copies of the mark the top right corner of the stem of the U is rounder (a radius of 46 where Ushu has about 27), and the four speed lines differ from Ushu's (the owner, 2026-12-13, after the 3D picture of the logo): they run parallel to the upper left and lower right edges of the box, 30.9 degrees from level (the owner, 2026-12-13; they were 22.5 degrees before), leave the left side of the box at equal steps, and have different lengths (short, long, long, medium from top to bottom), so their tails make a bow. The Android icon and the "Logotype" page of the catalog repeat that layout without the glass. The Android icon's orange is #FA873F, as in the Ushu Android app (the owner, 2026-12-13); the page has the same orange brought into sRGB, #FF7F22. Neither is a token. The files are `catalog/brand/ushu-mark.svg` and `catalog/brand/app-icon.svg`. The mark has more copies that must change with it: `LogoDemos.kt`, the Android `ic_launcher_foreground.xml`, the iOS `AppIcon.icon/Assets/Frame 2.svg`, and the Android `mipmap-*/ic_launcher*.png` for Android 7, which `tools/launcher_pngs.py` draws again from `ushu-mark.svg`.

## Program tokens

Colors of Uber programs. They are the same in both themes. Most apps do not need them.

| Token | Light | Dark | Use it for |
|---|---|---|---|
| `safety` | #266EF1 | #276EF1 | Safety features |
| `membership` | #9F6402 | #9F6402 | Membership program |
| `rewardsTier1` | #266EF1 | #276EF1 | Rewards, tier 1 |
| `rewardsTier2` | #FFC043 | #F6BC2F | Rewards, tier 2 |
| `rewardsTier3` | #8EA3AD | #8EA3AD | Rewards, tier 3 |
| `rewardsTier4` | #000000 | #000000 | Rewards, tier 4 |
| `eatsGreen400` | #0E8345 | #0E8345 | Food delivery brand |
| `freightBlue400` | #0E1FC1 | #0E1FC1 | Freight brand |

## Tag colors

`BaseHue` names ten hues for content without a status. `Tag` and `Avatar` take one and choose the right roles themselves. The raw values are in `BaseTheme.colors.tags`, for your own components.

```kotlin
Tag("Vegan", color = BaseHue.Green)

val hue = BaseTheme.colors.tags.purple
Box(Modifier.clip(BaseRadius.radius6).background(hue.backgroundSecondary).padding(horizontal = 8.dp, vertical = 4.dp)) {
    Text("New route", color = hue.contentSecondary, style = BaseTheme.typography.labelSmall)
}
```

- The primary roles are for a strong fill, the secondary roles for a light fill.
- Give several people on one screen different avatar colors, in this order: blue, red, yellow, purple, green, magenta, gray, orange.

Light theme:

| Hue | `backgroundPrimary` | `contentPrimary` | `borderPrimaryUnselected` | `backgroundSecondary` | `contentSecondary` | `borderSecondaryUnselected` | `borderSecondarySelected` | `backgroundStateDisabled` | `contentStateDisabled` |
|---|---|---|---|---|---|---|---|---|---|
| gray | #727272 | #FFFFFF | #5E5E5E | #F3F3F3 | #5E5E5E | #E8E8E8 | #727272 | #F3F3F3 | #BBBBBB |
| red | #DE1135 | #FFFFFF | #BB032A | #FFF0EE | #BB032A | #FFE1DE | #DE1135 | #FFF0EE | #FFB2AB |
| orange | #C54600 | #FFFFFF | #A33B04 | #FFF0E9 | #A33B04 | #FEE2D4 | #C54600 | #FFF0E9 | #FFB48C |
| yellow | #F6BC2F | #000000 | #D79900 | #FDF2DC | #845201 | #FBE5B6 | #9F6402 | #FDF2DC | #FFD688 |
| green | #0E8345 | #FFFFFF | #166C3B | #EAF6ED | #166C3B | #D3EFDA | #0E8345 | #EAF6ED | #7FD99A |
| blue | #266EF1 | #FFFFFF | #175BCC | #EFF4FE | #175BCC | #DEE9FE | #266EF1 | #EFF4FE | #A9C9FF |
| purple | #944DE7 | #FFFFFF | #7C3EC3 | #F9F1FF | #7C3EC3 | #F2E3FF | #944DE7 | #F9F1FF | #DDB9FF |
| magenta | #CA26A5 | #FFFFFF | #A91A90 | #FEEFF9 | #A91A90 | #FEDFF3 | #CA26A5 | #FEEFF9 | #FFACE5 |
| teal | #007F8C | #FFFFFF | #016974 | #E2F8FB | #016974 | #CDEEF3 | #007F8C | #E2F8FB | #77D5E3 |
| lime | #4F7F06 | #FFFFFF | #3F6900 | #EEF6E3 | #3F6900 | #DEEEC6 | #4F7F06 | #EEF6E3 | #A6D467 |

Dark theme:

| Hue | `backgroundPrimary` | `contentPrimary` | `borderPrimaryUnselected` | `backgroundSecondary` | `contentSecondary` | `borderSecondaryUnselected` | `borderSecondarySelected` | `backgroundStateDisabled` | `contentStateDisabled` |
|---|---|---|---|---|---|---|---|---|---|
| gray | #5D5D5D | #DEDEDE | #717171 | #292929 | #ABABAB | #717171 | #C4C4C4 | #292929 | #5D5D5D |
| red | #A32C34 | #F2D7D5 | #C33840 | #4A1216 | #EA9B98 | #C33840 | #EFBCB9 | #4A1216 | #A32C34 |
| orange | #8C4922 | #F8D6C5 | #AB5727 | #401F0C | #ED9E74 | #AB5727 | #F1BDA3 | #401F0C | #8C4922 |
| yellow | #D7AC57 | #211201 | #E6C681 | #39240A | #F3DCAE | #916C1A | #E6C681 | #39240A | #7A5616 |
| green | #306C44 | #CBE6D2 | #3D8351 | #162F1E | #8FC19C | #3D8351 | #AED6B8 | #162F1E | #306C44 |
| blue | #335BA3 | #D1DFF6 | #3F6EC5 | #182946 | #93B4EE | #3F6EC5 | #B3CCF6 | #182946 | #335BA3 |
| purple | #694B96 | #E2D9F5 | #7F5BB6 | #2F2044 | #BDA7E4 | #7F5BB6 | #D2C1EF | #2F2044 | #694B96 |
| magenta | #8E3777 | #F1D4E7 | #AB4490 | #411636 | #E099C9 | #AB4490 | #EEB6DB | #411636 | #8E3777 |
| teal | #216972 | #C5E5EA | #217F8B | #0C2E34 | #72C1CD | #217F8B | #9CD5DF | #0C2E34 | #216972 |
| lime | #4A682B | #D6E3CB | #5A7E35 | #202E13 | #9EC080 | #5A7E35 | #BDD4AB | #202E13 | #4A682B |

## Chart colors

`BaseChartColors` holds the colors for data. They are the same in both themes. The library draws no charts itself.

| Data | Colors |
|---|---|
| Different things, such as cities | `series`: blue, turquoise, yellow, orange, navy, in this order. `moreSeries` from the sixth on, only when you must |
| Gains and losses | `positive`, `negative` |
| Amounts from high to low | one color: `blue`, `turquoise`, `yellow`, `orange` or `navy`, in 3 to 6 steps |
| Amounts with more steps | two colors: `navyTurquoiseSunflower`, `mintUltramarine`, `plumAqua`, `aquaWatermelon` or `peacockYellow`, in 3 to 7 steps |
| Values around a middle, such as zero or a target | `blueYellow`, the library's default (Base shows it first and names no default), `blueWatermelon`, `positiveNegative` or `turquoiseClay`, in 5, 7, 9 or 11 steps |

```kotlin
val shades = BaseChartColors.blue[4]
Row(Modifier.fillMaxWidth().height(24.dp)) {
    shades.forEach { shade -> Spacer(Modifier.weight(1f).fillMaxHeight().background(shade)) }
}
```

`BaseChartColors.blue.steps` lists the numbers of steps a scale has. Another number crashes. For the rules see [Charts](../components/charts.md).

## Primitives

`BaseTheme.primitives` holds the raw palette: `white`, `black` and the ramps below. In the light theme a ramp runs from light (`c50`) to dark (`c900`). In the dark theme it runs the other way. `platinum`, `cobalt` and `brown` are the same in both themes.

Light theme:

| Ramp | c50 | c100 | c200 | c300 | c400 | c500 | c600 | c700 | c800 | c900 |
|---|---|---|---|---|---|---|---|---|---|---|
| `gray` | #F3F3F3 | #E8E8E8 | #DDDDDD | #BBBBBB | #A6A6A6 | #868686 | #727272 | #5E5E5E | #4B4B4B | #282828 |
| `platinum` | #F4FAFB | #EBF5F7 | #CCDFE5 | #A1BDCA | #8EA3AD | #6C7C83 | #556268 | #394145 | #142328 | #142328 |
| `red` | #FFF0EE | #FFE1DE | #FFD2CD | #FFB2AB | #FC7F79 | #F83446 | #DE1135 | #BB032A | #950F22 | #520810 |
| `orange` | #FFF0E9 | #FEE2D4 | #FFD3BC | #FFB48C | #FC823A | #E65300 | #C54600 | #A33B04 | #823006 | #461A00 |
| `amber` | #FFF1E1 | #FFE4B7 | #FFC67C | #FFB749 | #DF9500 | #C46E00 | #A95F03 | #904A07 | #6B4100 | #3E2000 |
| `yellow` | #FDF2DC | #FBE5B6 | #FFD688 | #F6BC2F | #D79900 | #B97502 | #9F6402 | #845201 | #6B4100 | #392300 |
| `lime` | #EEF6E3 | #DEEEC6 | #CAE6A0 | #A6D467 | #77B71C | #5B9500 | #4F7F06 | #3F6900 | #365310 | #1B2D00 |
| `green` | #EAF6ED | #D3EFDA | #B1EAC2 | #7FD99A | #06C167 | #009A51 | #0E8345 | #166C3B | #0D572D | #002F14 |
| `teal` | #E2F8FB | #CDEEF3 | #B0E7EF | #77D5E3 | #01B8CA | #0095A4 | #007F8C | #016974 | #1A535A | #002D33 |
| `blue` | #EFF4FE | #DEE9FE | #CDDEFF | #A9C9FF | #6DAAFB | #068BEE | #266EF1 | #175BCC | #1948A3 | #002661 |
| `cobalt` | #EBEDFA | #D2D7F0 | #949CE3 | #535FCF | #0E1FC1 | #0A1899 | #081270 | #050C4D | #050C4D | #050C4D |
| `purple` | #F9F1FF | #F2E3FF | #EBD5FF | #DDB9FF | #C490F9 | #A964F7 | #944DE7 | #7C3EC3 | #633495 | #3A1659 |
| `magenta` | #FEEFF9 | #FEDFF3 | #FFCEF2 | #FFACE5 | #F877D2 | #E142BC | #CA26A5 | #A91A90 | #891869 | #50003F |
| `brown` | #F6F0EA | #EBE0DB | #D2BBB0 | #B18977 | #99644C | #744C3A | #5C3C2E | #3D281E | #3D281E | #3D281E |
| `brandDefault` | #EFF4FE | #DEE9FE | #CDDEFF | #A9C9FF | #6DAAFB | #068BEE | #266EF1 | #175BCC | #1948A3 | #002661 |

Dark theme:

| Ramp | c50 | c100 | c200 | c300 | c400 | c500 | c600 | c700 | c800 | c900 |
|---|---|---|---|---|---|---|---|---|---|---|
| `gray` | #161616 | #292929 | #383838 | #484848 | #5D5D5D | #717171 | #8C8C8C | #ABABAB | #C4C4C4 | #DEDEDE |
| `red` | #2E0608 | #4A1216 | #621C20 | #7F1F26 | #A32C34 | #C33840 | #DE5B5D | #EA9B98 | #EFBCB9 | #F2D7D5 |
| `orange` | #260F03 | #401F0C | #562A12 | #6D3715 | #8C4922 | #AB5727 | #C97245 | #ED9E74 | #F1BDA3 | #F8D6C5 |
| `amber` | #241003 | #3C220F | #502F18 | #653D18 | #805127 | #956724 | #B68131 | #DEA85E | #EEC28D | #F6D9B7 |
| `yellow` | #211201 | #39240A | #4C3111 | #624013 | #7A5616 | #916C1A | #AE8523 | #D7AC57 | #E6C681 | #F3DCAE |
| `lime` | #0F1A03 | #202E13 | #2C3F19 | #39501F | #4A682B | #5A7E35 | #759954 | #9EC080 | #BDD4AB | #D6E3CB |
| `green` | #081B0E | #162F1E | #20402A | #2A5237 | #306C44 | #3D8351 | #5C9D70 | #8FC19C | #AED6B8 | #CBE6D2 |
| `teal` | #071A1C | #0C2E34 | #113F46 | #155158 | #216972 | #217F8B | #3B9BA8 | #72C1CD | #9CD5DF | #C5E5EA |
| `blue` | #061431 | #182946 | #22375C | #2D4775 | #335BA3 | #3F6EC5 | #5E8BDB | #93B4EE | #B3CCF6 | #D1DFF6 |
| `purple` | #1B0E2D | #2F2044 | #3F2D59 | #513974 | #694B96 | #7F5BB6 | #9A78CE | #BDA7E4 | #D2C1EF | #E2D9F5 |
| `magenta` | #28071F | #411636 | #581F48 | #6E2A5B | #8E3777 | #AB4490 | #C664A9 | #E099C9 | #EEB6DB | #F1D4E7 |
| `brandDefault` | #09152C | #182946 | #22375C | #2D4775 | #335BA3 | #3F6EC5 | #5E8BDB | #93B4EE | #B3CCF6 | #D1DFF6 |

## Related

[Elevation](elevation.md) for the lighter surfaces of the dark theme, [Charts](../components/charts.md) for data colors, [Maps](maps.md) for the map palette, [Tag](../components/tag.md), [States](../patterns/states.md)
