# Building with Base

How to build screens with the library, and how to add your own components without breaking the system.

Source: https://base.uber.com/6d2425e9f/p/6156d1 (Welcome), https://base.uber.com/6d2425e9f/p/434226 (Playbook), https://base.uber.com/6d2425e9f/p/283068 (Extension library). The chapters of the playbook, the courses and the pages about AI tools are not public.

## Base first

1. Look for a component in [Choosing a component](choosing-a-component.md).
2. If one fits, use it as it is. Change only what its guide allows.
3. If none fits, combine existing components.
4. Build a new one only as the last step, from tokens and existing parts.

This keeps screens consistent and means less code to maintain.

## Code

Set the theme once at the top of the app. Every component inside it reads colors, text styles, motion and default words from it.

```kotlin
// top level
@Composable
fun App() {
    BaseTheme {
        Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) {
            AccountScreen()
        }
    }
}

@Composable
fun AccountScreen() {
    Column {
        NavigationHeader("Account")
        ListItem(
            text = "Payment",
            leading = { Icon(MaterialSymbols.Rounded.Credit_card, contentDescription = null) },
            onClick = {},
        )
    }
}
```

What `BaseTheme` takes:

| Parameter | What it changes | Guide |
|---|---|---|
| `darkTheme` | light or dark. Follows the phone by default | [Color](../foundations/color.md) |
| `colors`, `elevatedColors`, `primitives` | the color tokens, for your own brand | [Color](../foundations/color.md), [Elevation](../foundations/elevation.md) |
| `typography` | the fonts: `baseTypography(…)` | [Typography](../foundations/typography.md) |
| `strings` | the words that components show or say themselves: `BaseStrings(…)` | [Global writing](../content/global-writing.md#default-strings-of-the-library) |
| `reducedMotion` | less movement. Follows the phone by default | [Motion](../foundations/motion.md) |

A component of your own, made only from tokens and Base parts:

```kotlin
// top level
@Composable
fun PriceRow(label: String, price: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = BaseSizing.scale600, vertical = BaseSizing.scale500),
    ) {
        Text(label, Modifier.weight(1f), color = BaseTheme.colors.contentSecondary)
        Text(price, style = BaseTheme.typography.monoLabelMedium)
    }
}
```

## The parts of Base

| Part | What it holds | Guides |
|---|---|---|
| Foundations | Color, type, spacing, corners, shadows, motion, icons | [Layout](../foundations/layout.md), [Typography](../foundations/typography.md), [Color](../foundations/color.md), [Corner radius](../foundations/corner-radius.md), [Elevation](../foundations/elevation.md), [Motion](../foundations/motion.md), [Icons](../foundations/icons.md) |
| Components | Actions, input and control, data display, feedback and status, surfaces, navigation, data and tables | [Choosing a component](choosing-a-component.md) |
| Patterns | Combinations of components for common tasks | [Forms](forms.md), [Selection](selection.md), [States](states.md), [Modality](modality.md), [Feedback and status](feedback-and-status.md) |
| Principles | Content and accessibility | [Writing principles](../content/writing-principles.md), [Accessibility](../accessibility/principles.md) |
| Extensions | Styles and components for one product or topic, built on top of the core | [AI](ai.md), [Maps](../foundations/maps.md) |

## Versions

- Base 1.0 is the current version. The library follows it.
- Base 2.0 is coming step by step. Its new foundations are material, a new shadow ramp, larger corners, and new colors. The guides name them under "Coming in Base 2.0". Do not mix them into 1.0 screens (the library's own rule: Base only says 2.0 is not yet widely available). One exception in the library: the dark elevated theme of
  [Elevation](../foundations/elevation.md) comes from 2.0, because 1.0 has no rule for the dark theme.

## Your own library on top of Base

When several screens or teams need the same own components, collect them in a library of their own. The playbook lists these steps:

1. **Take stock.**
   - [ ] List the components in the code and in the designs.
   - [ ] Collect all screens and flows in one overview.
   - [ ] Find doubles, agree on one version, and decide what comes first.
2. **Find owners.**
   - [ ] Name the people who design, build and decide, and how much time they have.
   - [ ] Get the support of the people who lead the product.
3. **Build.**
   - [ ] Break screens down into parts and rebuild them with core components.
   - [ ] Build what is left as new components, from tokens.
   - [ ] Name and group them in one way.
   - [ ] Review them with others before you publish.
4. **Document.**
   - [ ] Write for each component when to use it, how, and in which states.
   - [ ] Keep notes for designers and for developers.
5. **Maintain.**
   - [ ] Agree on who does what.
   - [ ] Release on a regular schedule and tell people what changed.
   - [ ] Make contributions a normal part of the work.

Keep a list with the status of each component.

## Rules

- MUST wrap the app in `BaseTheme` once, and pass translated `strings` when the app is not only in English.
- MUST use a Base component when one exists.
- MUST NOT copy a component to change its size, color or corners.
- MUST build own components from tokens: `BaseTheme.colors`, `BaseTheme.typography`, `BaseSizing`, `BaseRadius`, `BaseMotion`, and `BaseChartColors` for data.
- MUST give decorative pictures inside a tappable row `contentDescription = null`, and put what they mean into the text of the row. VoiceOver skips the text of a row when something inside has a description. See [Alternative text](../accessibility/alternative-text.md#pictures-inside-a-row).
- MUST check own components in the light and dark theme, with a large font, right-to-left, with a screen reader and with reduced motion.
- SHOULD extend the core, not replace it. An extension holds only what is special for its product.

## Related

[Choosing a component](choosing-a-component.md), [Design process](../accessibility/design-process.md)
