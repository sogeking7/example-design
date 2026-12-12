# Accessible design process

What to do at each step, from research to the finished build, so that accessibility never becomes a repair job.

Source: https://base.uber.com/6d2425e9f/p/4462ce

Fixing accessibility later costs 3 to 4 times as much as doing it while building.

## Order of work

1. Start with the components of the library. They bring roles, states, targets and contrast. Use the same component for the same
   job everywhere, so that the app is predictable (WCAG 3.2).
2. Research with people who have disabilities.
3. Write the content and its order.
4. Design text size, color and contrast.
5. Design touch, time and motion.
6. Build, then test with assistive technology.

## Research

- MUST include people with disabilities from the start. Finding them takes longer: plan some extra weeks.
- Ask the same questions as always, and a few more: How do you use your assistive technology? How does your disability change how
  you use this? Which workarounds do you have?
- With blind people you can test an early idea without a prototype: write the screen as a script and read it aloud.

## Content

| Rule | WCAG |
|---|---|
| MUST give every screen, sheet and dialog a title. People who do not see the transition learn from it where they are | 2.4.2 |
| MUST split a screen into sections with short headings that describe them. Screen reader users jump from heading to heading. Big bold text alone is not a heading | 2.4.6, 2.4.10, 1.3.1 |
| MUST write clearly and shortly, at the level of 6th to 8th grade (about 12 to 14 years). No jargon. Spell out acronyms at first use | 3.1.3, 3.1.4, 3.1.5 |
| MUST order content from top to bottom as it should be read aloud. A value that changes, such as a total, comes after the controls that change it, not before | 1.3.2, 2.4.3 |
| MUST give text for everything that is not text: icons, icon buttons, pictures, maps. Voice control needs the same labels: people say them to tap | 1.1, 1.1.1 |
| MUST say in words what a map shows: which side of the street, where to meet, how far | 1.1.1 |

```kotlin
// top level
@Composable
fun CartScreen(extras: Map<String, Boolean>, onExtra: (String, Boolean) -> Unit, total: String, onBack: () -> Unit, onOrder: () -> Unit) {
    Column {
        // Title of the screen. NavigationHeader marks it as a heading.
        NavigationHeader(
            title = "Your order",
            navigation = { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", onBack) },
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            SectionHeading("Extras") // a real heading for screen readers
            extras.forEach { (name, chosen) ->
                ListItem(
                    text = name,
                    trailing = { Checkbox(chosen, onCheckedChange = null) },
                    modifier = Modifier.toggleable(chosen, role = Role.Checkbox) { onExtra(name, it) },
                )
            }
            // The total follows the extras that change it.
            ListItem("Total", trailing = { ListItemTrailingText(total) })
        }
        ButtonDock { Button("Place order", onOrder, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) }
    }
}
```

## Text size

- MUST use 16 for most text and 14 for secondary text.
- MUST NOT use smaller text (the XSmall styles, 12), except for something like a disclaimer. That a style exists does not mean that
  it fits everything.
- MUST follow the text size of the phone. See [Text resizing](text-resizing.md).

## Color and contrast

| What | At least | WCAG |
|---|---|---|
| Text of size 18 and smaller | 4.5:1 | 1.4.3 |
| Text of size 19 and larger | 3:1 | 1.4.3 |
| Icons, edges of inputs and controls, selected and focused states | 3:1 | 1.4.11 |

- MUST NOT use color as the only sign (WCAG 1.4.1). Red and green look alike to many people. Add an icon or text. An input with an
  error has a red border, a warning icon and a text such as "Required field".
- MUST use color tokens, never fixed colors. Dark mode then works by itself. Dark mode helps people with low vision and everybody at
  night, and is safer while driving. See [Color](../foundations/color.md).
- MUST put a background behind an icon on a map or photo, such as a round button in the background color. Use
  `FloatingHeaderButton`, or a `Button` or `IconButton` with `backgroundSafe = true`.

```kotlin
// Good: icon, border and words tell the same story. Also works without color.
TextField(value = "", onValueChange = { }, label = "Last name", status = FieldStatus.Error, hint = "Required field")

// Good: the icon has its own surface above the map.
FloatingHeader(navigation = { FloatingHeaderButton(MaterialSymbols.Rounded.Arrow_back, "Back", onClick = { }) })
```

## Touch targets

- MUST be at least 48 x 48, also when the drawing is smaller. A button that looks 36 high still reacts in an area of 48
  (WCAG "Target size").
- MUST use a [button](../components/button.md) or [link](../components/link.md) component for actions. Text that was made clickable
  is only as high as its letters, about 16.

```kotlin
Box(
    Modifier
        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
        .clickable(onClickLabel = "Open the map", role = Role.Button) { },
    Alignment.Center,
) { Icon(MaterialSymbols.Rounded.Map, contentDescription = "Map", size = 20.dp) }
```

## Time

People who move slowly, listen to a screen reader, read in their second language or need time to think all need longer.

- MUST remove time limits where possible (WCAG 2.2.3).
- If a limit must stay, MUST let people turn it off, change it, or make it at least 10 times as long (WCAG 2.2.1).
- MUST NOT put the only way to an action into something that vanishes. A [snackbar](../components/snackbar.md) and a
  [toast](../components/toast.md) stay longer on Android when the person asked the system for more time. While a screen reader
  runs, a snackbar with a button and a toast with a close button wait for the person. For anything important pass
  `durationMillis = null`.
- A [timed button](../components/timed-button.md) needs a way to stop it. Use its `paused` parameter.

## Motion

- MUST let people pause, stop or hide everything that moves, blinks or scrolls by itself (WCAG "Pause, stop, hide").
- MUST let people move on at their own speed, for example in onboarding: a button, not a timer.
- MUST respect reduced motion. The library does, your own animations must read `BaseTheme.reducedMotion`. See
  [Motion](../foundations/motion.md).

## Build and test

Go through every new screen with this list, on both platforms:

1. Screen reader on, screen dark: can you finish the task? See [VoiceOver](voiceover.md) and [TalkBack](talkback.md).
2. Swipe through: the order is the reading order, one stop per thing, nothing is read twice or without a name.
3. Jump by headings: every section is there.
4. Each state change is spoken: selected, expanded, loading, error.
5. The way back works: the escape gesture closes each dialog and sheet, and focus returns to where it was.
6. Largest text size: nothing is cut off or overlaps.
7. Dark mode, and a filter for color blindness: everything is still clear, nothing depends on color alone.
8. Right-to-left: the layout turns around (the library's own check).
9. Every target is at least 48 x 48.
10. Wait without touching: nothing important disappears.
11. Voice control: every action can be started by its name.
