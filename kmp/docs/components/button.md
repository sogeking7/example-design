# Button

Lets people take an action, confirm a choice or move forward in a flow. Code: `Button` (with a label) and `IconButton` (one icon, or up to two characters) in `io.baseui.components`. Base status: transitional, v1.5.

Source: https://base.uber.com/6d2425e9f/p/756216

## Use it for

- Anything that does something: submit a form, save, confirm, edit, open a dialog or a menu.
- Acknowledging a message ("OK", "Got it") or leaving a step ("Skip").

## Use something else

| Need | Use |
|---|---|
| Go to a page, document or website, above all from inside text | [Link](link.md) |
| Keep the main actions visible at the bottom of the screen | `Button`s in a [ButtonDock](button-dock.md) |
| Filters, choices or related actions side by side | [ButtonGroup](button-group.md) |
| Stop an important action from happening by accident | [SlidingButton](sliding-button.md) |
| An action with a countdown and a default outcome | [TimedButton](timed-button.md) |
| A button above a map, photo or feed | `backgroundSafe = true`, see [Floating action button](floating-action-button.md) |
| The whole row is one target | `ListItem(onClick = ...)`, see [List item](list-item.md) |
| One setting that is on or off | [Switch](switch.md) |

## Code

```kotlin
var saving by remember { mutableStateOf(false) }

// The main action: full width, large.
Button(
    text = "Save address",
    onClick = { saving = true },
    modifier = Modifier.fillMaxWidth(),
    size = ButtonSize.Large,
    loading = saving,
    kind = ButtonKind.Primary,
)

// The way out.
Button(
    text = "Not now",
    onClick = { },
    modifier = Modifier.fillMaxWidth(),
    kind = ButtonKind.Tertiary,
    size = ButtonSize.Large,
)

// Next to other content: secondary, small, rounded.
Button("Edit", onClick = { }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)

// Opens a menu: the caret goes after the label.
Button(
    text = "Sort",
    onClick = { },
    kind = ButtonKind.Secondary,
    size = ButtonSize.Small,
    shape = ButtonShape.Rounded,
    trailing = { Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, contentDescription = null) },
)

// Artwork only. Name the action, not the picture.
IconButton(MaterialSymbols.Rounded.Call, contentDescription = "Call courier", onClick = { })

// Initials or a number from 1 to 9 in a circle.
IconButton(text = "DK", contentDescription = "Profile of Dana K.", onClick = { })

// Two digits in a square, as Figma's "Label only" square shows.
IconButton(text = "01", contentDescription = "Seat 1", onClick = { }, shape = ButtonShape.Rectangular)
```

`IconButton` with `text` takes the same `shape` and `loading` as the one with an icon. While it loads, a spinner replaces the
text and the button ignores taps. The Figma file draws the loading state with an icon only: a loading `text` button looks
the same, the library's own.

A destructive action takes two steps. First a quiet button, then a confirmation:

```kotlin
var confirm by remember { mutableStateOf(false) }

Button("Delete account", onClick = { confirm = true }, modifier = Modifier.fillMaxWidth(), kind = ButtonKind.DangerSecondary)

Dialog(
    visible = confirm,
    onDismissRequest = { confirm = false },
    title = "Delete your account?",
    description = "This removes your profile, trips and saved places. You can't undo it.",
    primaryText = "Delete account",
    onPrimaryClick = { confirm = false },
    dismissText = "Keep account",
    destructive = true,
)
```

`Button` is `Secondary`, `Rectangular` and `Medium` by default: Base says secondary buttons handle most actions and should be used whenever possible, and Base 2.0 calls secondary the default choice. Pass `kind = ButtonKind.Primary` for the one main action of a screen. `IconButton` is `Secondary`, `Rounded` and `Medium` by default. Base names `Medium` the default size and secondary the kind for most icon buttons. The default shape is the library's own: Base gives none.

## Anatomy

| Part | Required | Notes |
|---|---|---|
| Label | yes (`text`) | One line, or two when people enlarge their text |
| Leading artwork | no (`leading`) | Repeats the meaning of the label, such as a heart with "Favorite" |
| Trailing artwork | no (`trailing`) | Shows what comes next or that there are more options, such as a caret for a menu |
| Icon, or `text` of 1 or 2 characters | yes, `IconButton` only | Nothing else fits in it |

`leading` and `trailing` can be used together. An `Icon` in them takes the size and color of the button by itself.

## Variants

| `ButtonKind` | Use for |
|---|---|
| `Primary` | The main action. One per screen |
| `Secondary` | Most buttons: supporting actions next to other content, and icon buttons |
| `Tertiary` | Ways out: cancel, dismiss, skip |
| `DangerSecondary` | The first step of an action that destroys data |
| `DangerPrimary` | The confirmation of that action |
| `DangerTertiary` | A destructive action with low emphasis |
| `Outline` | Only inside a [ButtonGroup](button-group.md). Has no danger variant |
| `OnBrand` | On a brand colored surface, such as a membership screen. Has no danger variant |

| `ButtonSize` | Use for |
|---|---|
| `Large` | Prominent calls to action, the dock at the bottom, dense toolbars |
| `Medium` | The default |
| `Small` | Compact rows, secondary actions, tight layouts |
| `XSmall` | Inline or supporting actions |

| `ButtonShape` | Use for |
|---|---|
| `Rectangular` | Full-width, prominent actions. An icon button becomes a square, also one with `text` |
| `Rounded` | Buttons that sit next to other content and controls. An icon button becomes a circle |

Width: a button hugs its label. `Modifier.fillMaxWidth()` makes it fill the container. Then the label with the leading artwork stays centered and the trailing artwork moves to the end edge.

## Rules

- MUST have at most one primary button per screen, for the action people will most likely take. Web only: one per panel in a tool with several panels.
- MUST NOT put a primary button in the middle of a page. Use a secondary one there. Primary belongs at the bottom, in a sheet or in the top toolbar.
- SHOULD use secondary whenever it is possible. Its gray fill makes it easy to see.
- MUST use `Tertiary` for "Cancel" and other ways out, not `Secondary`.
- MUST NOT use a bare icon as a button. Give it a fill with `IconButton(kind = ButtonKind.Secondary)`. A bare icon is only a status or a hint that the whole row can be tapped (chevron).
- MUST use the danger kinds only when data is lost for good. Logging out or canceling a task is not danger: use `Primary`, `Secondary` or `Tertiary`.
- MUST confirm a destructive action in a dialog that says exactly what will be removed, with `DangerPrimary` as the last step.
- SHOULD NOT disable a button. Keep it enabled, and on tap show which information is missing or wrong and how to fix it.
- MUST explain a button that has to be disabled, with text, an error message or a tooltip.
- MUST NOT use `Outline` outside a button group.
- MUST NOT put words or amounts in a circle. A circle holds one icon, up to two initials, or a number from 1 to 9. Use a rounded `Button` for the rest.
- A square `IconButton` holds one icon or up to two characters, such as "01", as the Figma file shows. The website has no rule for text in a square. The library cuts `text` after 2 characters in both shapes.
- MUST keep the whole label visible. Test with long translations.
- SHOULD stop stretching a button on screens wider than 600. Let it keep its size and align it to the start of the content.

## Content

- Use 1 to 3 words in English, on one line. Move anything longer out of the button.
- Use sentence case, never all capitals.
- Say what happens: a verb, plus an object when there is room. Keep "a", "an" and "the" if they fit.
- Name what people want to achieve now, even if more steps follow.
- One action per button. Two actions mean the flow needs another step.
- The title and the buttons together MUST tell the whole story, without the text between them.
- No symbols (+), no variables such as numbers, no periods, commas or exclamation points, no "I", "me" or "us". The one exception is "I agree" for official consent.

| Situation | Write | Not |
|---|---|---|
| A specific action | Book ride, Rent bike, Confirm price, Send receipt, Verify card | Book ride now, Get started |
| After an error | Try again | Retry |
| Next step of a flow | Next | Continue |
| Acknowledge | OK, Got it | Okay, Got it!, Yes |
| Official consent | I agree | Yes |
| Finish a task | Save, Got it; Confirm, if the title names the task | |
| Secondary, next to the thing it changes | Edit, Change | Edit phone number, Change pickup |
| Decline for now | Not now | Maybe later, Later |
| Decline for good | No thanks | Decline |
| Leave | Skip, Go back | |

- Related actions (several ways to do one thing): add a noun to each verb, "Take new photo" and "Choose from library". Use no new words that the screen has not introduced. The main one is primary, the others secondary.
- Opposite actions: use verbs with opposite meaning, "Cancel ride" and "Keep ride". The main action is primary, even when it cancels something, and the way back is tertiary. MUST NOT use "Yes" and "No". MUST NOT use "Cancel" for the way out when the task itself is canceling. The primary label uses no word that is missing from the title.

## Specs

| | `Large` | `Medium` | `Small` | `XSmall` |
|---|---|---|---|---|
| Height | 56 | 48 | 36 | 28 |
| Side padding | 20 | 16 | 12 | 8 |
| Smallest width | 80 | 72 | 60 | 52 |
| Artwork | 24 | 20 | 16 | 12 |
| Text style | `labelLarge` 18/24 | `labelMedium` 16/20 | `labelSmall` 14/16 | `labelXSmall` 12/16 |
| Icon-only size | 56 x 56 | 48 x 48 | 36 x 36 | 28 x 28 |
| `IconButton` text | `labelLarge` 18/24 | `labelMedium` 16/20 | `labelSmall` 14/16 | `labelXSmall` 12/16 |

The text of an `IconButton` is centered. Its styles come from the "Label only" squares and circles of the Figma file.

| Part | Value |
|---|---|
| Space between label and artwork | 8, on both sides and in every size |
| Space above and below the label | 6, the library's own: Base gives none. It sets the height of a label on two lines |
| Corner radius | 8 (`Rectangular`), full (`Rounded`) |
| Touch target | 48 x 48 at least, also around `Small` and `XSmall` |
| Shadow with `backgroundSafe` | 0 4 16, black 12%, in the light theme only. Optional |

| Kind | Fill | Label and icons |
|---|---|---|
| `Primary` | `backgroundInversePrimary` | `contentInversePrimary` |
| `Secondary` | `backgroundSecondary` | `contentPrimary` |
| `Tertiary` | none | `contentPrimary` |
| `DangerPrimary` | `backgroundNegative` | `contentOnColor` |
| `DangerSecondary` | `backgroundSecondary` | `contentNegative` (#DE1135 in light) |
| `DangerTertiary` | none | `contentNegative` |
| `Outline` | none, border 1 in `borderOpaque` | `contentPrimary` |
| `OnBrand` | `brandBackgroundTertiary` (white) | `brandContentOnTertiary` (black) |

The tokens change with the theme by themselves. Never pass fixed colors.

Base makes the secondary danger button a secondary button with its text in `contentError`, the library's `contentNegative`; the picture shows the same red as the fill of `DangerPrimary`. The page names no color for the tertiary one: the library uses the same.

A `backgroundSafe` button always has a fill: black for primary, light gray for secondary, white (`backgroundPrimary`) for tertiary. The gray in the library is `backgroundSecondary`; the picture of the page shows a darker one, #E8E8E8.

## States

| State | Look |
|---|---|
| Pressed | a 20% white layer on primary, an 8% black layer on the others. In the dark theme primary is light and gets the 8% black, and the others get 20% white (`pressedOverlayAlpha`). `OnBrand` stays white in both themes, so it keeps the 8% black. Android shows it as the system's ripple and iOS as a highlight of the whole button, as in [States](../patterns/states.md). On iOS the layer tints the fill only: it goes under the label and icons, which keep their color. On Android the system's ripple draws over the label too, the library's own: the ripple library cannot draw under the content |
| Active (`selected = true`), primary | 2 black at the edge, then 2 white, then the fill. The size does not change |
| Active, secondary | same as an enabled primary button |
| Active, tertiary and outline | border 2 in `borderSelected`, no fill |
| Active, on brand | 2 white at the edge, then a ring of 2 in black |
| Focused with a keyboard | outline 3 in `borderAccent` |
| Disabled, all kinds | fill `backgroundStateDisabled`, label `contentStateDisabled`, no border |
| Loading (`loading = true`) | also for `IconButton` with `text` or an icon, in every shape. A spinner in place of the label and artwork, as big as the artwork (20 with a stroke of 2.5 in `Medium`). The width stays. The moving arc is `backgroundAccent`. Base gives 24 with a stroke of 3 for `Large`, as big as its icon. The stroke of 1/8 of the size in the other sizes and one turn in 700 are the library's own |

Web only: hover puts a 10% white layer on primary and a 4% black layer on the others; click targets are at least 28 x 28.

## Behavior

- The label stays on one line and ends in "..." when it does not fit, both in fill and in hug width. Treat this as a fallback: shorten the label instead.
- A hug button grows with its label until it reaches the edge of its container. With a very short label, such as "OK" or "$1", it keeps the smallest width of its size, with the label in the middle.
- Two lines are only for people who enlarge the text of their phone. The default of `maxLines` does this: 1, and 2 when the text is larger than 130%. The 130% and the limit of 2 are the library's own: Base asks to wrap with large text but gives neither. The button grows in height. MUST NOT pass a larger number to fit a long label.
- `IconButton` grows with the text too: Base asks to resize important icons. Its example is for iOS only: a round button keeps 56 up to AX1 and reaches about 84 at AX5, see [Text resizing](../accessibility/text-resizing.md). Base gives no Android font scales, so the curve is the library's own: from 130% on, to one and a half times its size at 200%. Leave room for it.
- While loading, taps are ignored and the press layer does not show. The button stays focusable, as Base 2.0 asks, and is not
  read as dimmed. Set `loading` in `onClick` and clear it when the work is done.

## Accessibility

- The label is the spoken name, then "Button". Do not write "button" in the label.
- `IconButton` MUST get a `contentDescription` that names the action: "Close", not "X icon". With `text`, say who or what it stands for; the initials are not read.
- `loading = true` keeps the label as the name and adds "Loading" as the state: "Pay, Loading, Button", the order of Base 2.0. Translate the word once for the app: `BaseTheme(strings = BaseStrings(loading = ...))`. `selected = true` is read as "Selected".
- Icons in `leading` and `trailing` get `contentDescription = null`, since the label already says it.
- Keep small buttons far enough apart that their touch targets of 48 do not overlap: 12 between rows of `Small`.

## Planned for v2.0

Base 2.0 splits this component. None of it is in the library, so do not imitate the look today. Source: https://base.uber.com/6d2425e9f/p/03fd89

- **Action button** replaces `Button` inside a page. It is always a pill, or a circle for an icon. It is flat, without a shadow.
- Hierarchy (primary, secondary, tertiary) and color (neutral, accent, danger) become two separate choices. Secondary is the default and has an outline. Accent is for strong moments such as "Go online", never for destructive actions. Outline and OnBrand go away.
- Six sizes, measured from the picture: 60, 54, 48 (default), 42, 36, 28.
- No active look: a separate Selection button takes over. Buttons that float become the [Floating action button](floating-action-button.md).
- At full width the trailing icon stays next to the label instead of moving to the edge.
- **Mini button** (https://base.uber.com/6d2425e9f/p/206d9f) has a page without content so far.

The page also gives advice that already holds for `Button`:

- Never put a button or a tappable icon inside a button.
- Keep the label while loading; do not change it to "Saving...". Screen readers get "Loading" as the state.
- Do not use an icon-only button as the only way to submit a form.
- Do not phrase a label as a question: "Log out", not "Log out?".
- A button whose look is smaller than 44 x 44 (iOS) or 48 x 48 (Android) needs a larger touch target around it.
