# Tree view

A list with levels that open and close, for nested data. Code: `TreeView`, `TreeNode` in `io.baseui.components`. Base status:
partially stable.

Source: https://base.uber.com/6d2425e9f/p/730380

Base publishes only when to use it: no sizes, states or screen reader text. The values under Specs are those of the library.

## Use it for

- Complex, nested data: folders and files, categories with subcategories, entries of a menu with several levels.
- Large amounts of nested data that people open step by step.

## Use something else

| Need | Use |
|---|---|
| One level of sections that open | [Accordion](accordion.md): its chevron is at the end and points down |
| Show the path to the current page only | [Breadcrumbs](breadcrumbs.md) |
| Navigation next to the content on tablets | [SideNavigation](side-navigation.md) |
| Walk down the levels screen by screen, usual on phones | [list items](list-item.md) with chevrons |
| Flat list | [list items](list-item.md) |

Tree view or accordion? The control that opens a row sits at the start in a tree view and at the end in an accordion. If your
design needs it at the start, use a tree view.

## Code

```kotlin
import androidx.compose.runtime.saveable.rememberSaveable

val menu = listOf(
    TreeNode(
        id = "drinks",
        label = "Drinks",
        children = listOf(
            TreeNode("coffee", "Coffee"),
            TreeNode("tea", "Tea", children = listOf(TreeNode("green", "Green tea"), TreeNode("black", "Black tea"))),
        ),
    ),
    TreeNode("snacks", "Snacks"),
)
var open by rememberSaveable { mutableStateOf(setOf("drinks")) }

TreeView(
    nodes = menu,
    expanded = open,
    onToggle = { node -> open = if (node.id in open) open - node.id else open + node.id },
    onSelect = { node -> /* open the category */ },
    indentGuides = true,
)
```

- Each `id` MUST be unique in the whole tree.
- `onToggle` is called for rows with children, `onSelect` for rows without. A row with children cannot be selected.
- `indentGuides` draws a line along the children of an open row. It is off by default.
- The tree does not scroll by itself and lays out every open row. Put it into a scrolling column.

## Specs

Values of the library.

| Part | Value |
|---|---|
| Row | at least 48 high, padding 8 left and right, 4 top and bottom |
| Chevron | 16, `contentPrimary`, 8 before the text. Rows without children keep this space empty |
| Text | `paragraphMedium`, `contentPrimary`. Long names wrap |
| Indent | 16 per level. Many levels leave little room for the text on a phone |
| `indentGuides` | line of 1 along the children, `borderOpaque` |
| Motion | the chevron turns 90 degrees in 340 ms, curve 0.23, 1, 0.32, 1, as Telegram's collapse arrow; the children grow in |

Not in the library: icons, checkboxes or other content in rows, and a selected state.

## Behavior

A tap on a row with children opens or closes it. A tap on another row selects it. Right to left: indent and chevrons are
mirrored.

## Accessibility

Each row is a button. Rows with children also say "Expanded" or "Collapsed", and offer the matching action. On iOS the words
come from `BaseStrings`: translate them once in `BaseTheme(strings = ...)`.
