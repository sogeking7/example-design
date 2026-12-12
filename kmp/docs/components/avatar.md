# Avatar

A round picture that stands for a person or a business. Code: `Avatar` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/572f13

## Use it for

- The entry point to an account or profile, for example in the [navigation header](navigation-header.md).
- People and businesses in chats, calls, [lists](list-item.md) and [tables](table.md).
- Showing who did something.

## Use something else

| Need | Use |
|---|---|
| An icon that stands for a thing or an action | [Icon](icon.md) or [IconButton](button.md) |
| Choosing one person from several | [ListItem](list-item.md) with the avatar at the start and a radio or checkbox at the end |
| A success, error or warning mark | [StatusBadge](status-badge.md) |

## Code

```kotlin
// Initials, until a photo exists.
Avatar(name = "Maya Ortiz")

// In a row: the text says the name, so the avatar stays silent.
ListItem(
    text = "Maya",
    description = "4.9 rating",
    leading = { Avatar("Maya Ortiz", size = AvatarSize.Small, color = BaseHue.Purple, contentDescription = null) },
)

// As a button, named by its action.
Avatar(
    name = "Maya Ortiz",
    size = AvatarSize.Small,
    contentDescription = "Account settings",
    onClick = { /* open the account */ },
)

// A business without a logo.
Avatar(name = "Corner Bakery", icon = MaterialSymbols.RoundedFilled.Storefront)
```

Load photos with the image library of the app and pass the result as `image: Painter`. While it is `null`, the initials or the
`icon` show. A drawing from your resources goes into `image` too.

```kotlin no-check
Avatar(name = "Maya Ortiz", image = photoPainter)
```

- The initials come from `name`: first and last word. Pass `initials` when they should be others.
- `enabled` follows the [list item](list-item.md) or tile around the avatar. Pass it only for an avatar on its own.

Different colors for many people, in the order Base gives:

```kotlin
val order = listOf(
    BaseHue.Blue, BaseHue.Red, BaseHue.Yellow, BaseHue.Purple,
    BaseHue.Green, BaseHue.Magenta, BaseHue.Gray, BaseHue.Orange,
)
val people = listOf("Maya Ortiz", "Leo Park", "Nina Holm")

Column {
    people.forEachIndexed { index, person ->
        ListItem(
            text = person.substringBefore(' '),
            leading = { Avatar(person, color = order[index % order.size], contentDescription = null) },
        )
    }
}
```

## Anatomy

- A circle: required.
- Inside: a photo, or a fallback on a solid color until a photo exists. The photo replaces color and fallback.
- A badge on the edge: optional.

| Fallback | Parameter | When |
|---|---|---|
| Initials | none, they come from `name` | the first choice for people |
| Vector drawing as background | `image` | also fine for people, at every size |
| Icon | `icon` | the last choice, and only up to 64 |

A person symbol is often read as a man. Prefer initials or a drawing.

## Rules

- MUST stay a circle in one of the six sizes. Do not scale it or change its shape.
- MUST show one or two letters: the first letter of the first name, or of the first and last name. Never a whole name.
- MUST show one letter at size 24. `Avatar` cuts longer initials.
- MUST NOT have a selected state. Put the avatar in a row with a radio or checkbox.
- MUST NOT use icons as fallback at 80 and 112. Use initials or a drawing. At these sizes `Avatar` shows the initials in place
  of `icon`.
- SHOULD vary the colors when several people are on one screen, so that people can tell them apart.
- SHOULD have one badge, at most two.

## Content

- Next to the avatar, show the first name or the username the person chose, nothing else. This protects their privacy.
  Not the full name, and not a placeholder such as "User 2".
- Facts that belong to the person go beside it: rating, status level, member since.

## Specs

| Size | Diameter | Text | Letters | Icon fallback |
|---|---|---|---|---|
| `XSmall` | 24 | `labelXSmall` | 1 | 12 |
| `Small` | 36 | `labelMedium` | 2 | 16 |
| `Medium`, default (the library's own) | 48 | `headingXSmall` | 2 | 20 |
| `Large` | 64 | `headingMedium` | 2 | 26 |
| `XLarge` | 80 | `headingXLarge` | 2 | none |
| `XXLarge` | 112 | `displayMedium` | 2 | none |

Icons stop at 64: the website marks 80 and 112 "n/a" for the icon fallback, and Figma's Avatars have the generic person
(Artwork=Generic person) from XSmall to Large only. At 80 and 112 use the initials or a drawing.

| Color | Fill in light theme | Text and icon |
|---|---|---|
| Blue, default | `blue600`, 276EF1 | `contentOnColor` |
| Red | `red600`, DE1135 | `contentOnColor` |
| Yellow | `yellow300`, F6BC2F | `contentOnColorInverse` |
| Purple | `purple600`, 944DE7 | `contentOnColor` |
| Green | `green600`, 0E8345 | `contentOnColor` |
| Magenta | `magenta600`, CA26A5 | `contentOnColor` |
| Gray | `gray600`, 727272 | `contentOnColor` |
| Orange | `orange600`, C54600 | `contentOnColor` |

Avatars use the same colors as [tags](tag.md), and adapt in dark theme. The size does not change with the screen width. Circle
and letters keep their size when people set larger text. For the circle, Base asks for no scaling. For the letters it is the
library's own: Base's Text resizing page asks for text that grows.

## States

| State | Look |
|---|---|
| Loading | a round [placeholder](placeholder.md) of the same size |
| Enabled | fill and initials as above |
| Pressed, only when tappable | 8% black over the circle |
| Focused | outline 3 `borderAccent` |
| Disabled | fill `backgroundStateDisabled`, text and icon `contentStateDisabled`, photo at 40% opacity |

Web only: hover is 4% black.

## Badges on an avatar

- At the top: something new, as a count or a dot. Mostly on avatars that open an account.
- At the bottom: a status or role, such as "online". Mostly in conversations.
- On the side that faces the middle of the screen: avatars in the first half of the row have the badge on their end side,
  avatars in the second half on their start side.
- `badge` goes to the corner that `badgeAlignment` names, `Alignment.BottomEnd` by default (the library's own). For a second
  badge, wrap the avatar in a [BadgedBox](badge.md).
- The center of the badge lies on the edge of the circle, whatever their sizes. `badgeAlignment` picks the corner.

| Padding at avatar size | 48 | 64 | 80 | 112 |
|---|---|---|---|---|
| `HintBadge` | 3 | 5 | 8 | 12 |
| `NotificationBadge`, small | 0 | 1 | 4 | 8 |

- The badge is silent. Say what it means in `contentDescription` of the avatar, or in the row around it.

```kotlin
// Online, in a conversation.
Avatar(
    name = "Maya Ortiz",
    contentDescription = "Maya, online",
    badge = {
        HintBadge(color = BadgeColor.Positive, outline = BaseTheme.colors.backgroundPrimary)
    },
)

// New messages, on the way to the account.
Avatar(
    name = "Maya Ortiz",
    contentDescription = "Account, 3 new messages",
    onClick = { /* open the account */ },
    badgeAlignment = Alignment.TopEnd,
    badge = { NotificationBadge(3, size = BadgeSize.Small) },
)
```

## Behavior

- Plain, or tappable like a button or link with `onClick`: it opens a profile, or shows more about the person.

## Accessibility

- Needs a text alternative, unless text beside it says the same. `Avatar` reads `name` as an image. Pass
  `contentDescription = null` when the name stands next to it.
- An avatar that opens something is named by the action: "Account settings, Button". Pass that as `contentDescription`.
- In a row the texts are read together with the role and the hint of what opens, as one element.
