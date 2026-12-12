# Badge

A small mark on another element that says "something here needs you". Code: `NotificationBadge`, `HintBadge`, `BadgedBox` in
`io.baseui.components`. Base status: transitional, v1.5.

Source: https://base.uber.com/6d2425e9f/p/554ab6

## Use it for

| Badge | Looks like | Use it for |
|---|---|---|
| Notification badge | round, with a number or a filled icon | a number people act on: unread messages, items in the cart, open approvals, active filters |
| Hint badge | a dot of 8 | something is new or changed and the number does not matter: new activity, a person is online |

The two MUST NOT stand in for each other. If people care how many, use the notification badge.

## Use something else

| Need | Use |
|---|---|
| A word that marks a status, category or offer | [Tag](tag.md) |
| A large mark for success, error or warning | [StatusBadge](status-badge.md) |
| A message that explains what happened | [Banner](banner.md) |

| | Badge | Tag |
|---|---|---|
| Purpose | to notify | to highlight or sort |
| Shape | dot, circle, pill | rectangle |
| Content | numbers, icons | text, numbers, icons |
| Tappable | no | can be |

## Code

```kotlin
val unread = 5

BadgedBox(badge = { NotificationBadge(unread, size = BadgeSize.Small) }, inset = 8.dp) {
    IconButton(
        icon = MaterialSymbols.Rounded.Chat,
        contentDescription = if (unread > 0) "Messages, $unread unread" else "Messages",
        onClick = { },
    )
}

// Failed payment: an icon in place of a number.
ListItem(
    text = "Payment",
    description = "Card declined",
    trailing = { NotificationBadge(MaterialSymbols.RoundedFilled.Exclamation, color = BadgeColor.Negative) },
    onClick = { },
)
```

A dot with an outline, on both platforms:

```kotlin
BadgedBox(badge = { HintBadge(outline = BaseTheme.colors.backgroundPrimary) }) {
    Icon(MaterialSymbols.Rounded.Notifications, contentDescription = "Notifications, new activity")
}
```

- `BadgedBox` centers the badge on the top end corner. `inset` moves it inwards: half the badge height puts it inside the
  corner, which looks right on round buttons. Both are the library's own: Base gives no place on the parent.
- These place the badge for you: [Avatar](avatar.md) (`badge`), [Tabs](tabs.md) (`Tab(badge = ...)`),
  [BottomNavigation](bottom-navigation.md) (`badgeCount`), [ListItem](list-item.md) (`trailing`).

## Rules

Where
- MUST sit on a parent people can tap: a tab, an icon button, an avatar, a list item. Never alone.
- MUST leave taps to the parent. The badge has no tap action, and the parent has a touch target of at least 44; use 48.
- MUST be hidden on a disabled parent.

When
- MUST be hidden when the count is 0 or unknown. `NotificationBadge` shows nothing for 0 and below.
- MUST be hidden while a status is still loading or unknown.
- MUST have a rule for going away, decided before the feature ships: a visit, a tap or a time limit. The badge does not
  do it by itself.
- MUST change with the data at once: messages count down as they are read, the cart follows the items, filters follow the
  number of active filters.

Look
- MUST use one of the five colors, by meaning. Color is never decoration, and custom colors are not allowed.
- MUST NOT be stretched, resized or given a fixed width.
- MUST use filled icons of one simple shape, such as a check mark or heart. No outlined icons, no custom content.
- MUST NOT change the icon size or the text style.

## Content

- A number of at most two digits. Above 99 the badge reads "99+". `max` sets another limit: `max = 9` gives "9+".
- Two or more digits turn the circle into a pill.
- When the number grows very fast, stop at "99+" or use a hint badge.
- The text never wraps.
- A hint badge has no content at all.

## Specs

| | Small | Medium |
|---|---|---|
| Height, and width of one digit | 16 | 20 |
| Icon | 10 | 12 |
| Space on both sides of a number | 4, the library's own | 4, the library's own |
| Text | `labelXSmall` | `labelXSmall` |
| Use in | tabs, icon buttons, dense places | list items, larger parents |

Hint badge: 8 x 8, one size, with an outline of 2 around it in the color of the background. On iOS the outline is there by
default, on Android not. Pass `outline` when the dot lies on a photo or an icon, or when the background is not
`backgroundPrimary`. `Color.Transparent` takes it away.

| `BadgeColor` | Meaning | Notification badge: fill, content | Hint badge |
|---|---|---|---|
| `Accent`, default | new activity, no hurry. Right for most cases | `backgroundAccent`, `contentOnColor` | `contentAccent` |
| `Positive` | done or good: paid, confirmed, online | `backgroundPositive`, `contentOnColor` | `contentPositive` |
| `Warning` | act before it fails or runs out | `backgroundWarning`, `contentOnColorInverse` | `contentWarning` |
| `Negative` | failed, must be solved | `backgroundNegative`, `contentOnColor` | `contentNegative` |
| `OnBrand` | on brand-colored surfaces and primary buttons | `backgroundAlwaysLight`, `backgroundAccent` | `backgroundAlwaysLight` with a ring of 2 in `contentAccent` outside the 8, 12 across, as in Base's picture |

Light and dark theme use the same tokens. Phones and wide screens use the same sizes.

## States

There is only one: shown. No pressed, loading or disabled state.

## Accessibility

- The badge is not an element of its own, and the library keeps it silent. The label of the parent MUST carry the meaning, not
  only the number. `Tab` and `BottomNavigationItem` take it as `badgeDescription`.

| Parent | Reads |
|---|---|
| Icon button with a count | "Messages, 5 unread, Button" |
| Icon button with a dot | "Messages, new activity, Button" |
| Tab | "Orders, 2 notifications, 1 of 2", with "Selected" when it is open |

- MUST NOT rely on color: the label says what is wrong or new.
- A new count SHOULD be announced without moving the focus.
- Text needs a contrast of 4.5:1 on the badge. The badge needs 3:1 against what is around it. The five colors meet the
  first one; check the second one on photos and colored surfaces.
- If a badge must stand alone, give it a spoken label that says what it counts.
