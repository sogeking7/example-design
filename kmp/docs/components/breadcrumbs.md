# Breadcrumbs

A trail of links that shows where the current page sits in a hierarchy. Code: `Breadcrumbs`, `Breadcrumb` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/335df2

## Use it for

- Deep hierarchies with several levels: categories in a shop, folders, a knowledge base, content tools.
- Pages that people can open directly, for example from a search result or a link. The trail leads them up to the category.

Base ships breadcrumbs for the web only. In an app, the back action of the [navigation header](navigation-header.md) already
leads one level up, so add a trail only when people need to jump several levels.

## Use something else

| Need | Use |
|---|---|
| One or two levels | back action in the [NavigationHeader](navigation-header.md) |
| Show the steps of a flow | [ProgressSteps](progress-steps.md) |
| Show the whole tree, not only the path | [TreeView](tree-view.md) |
| Sections next to the content on tablets | [SideNavigation](side-navigation.md), also together with breadcrumbs |

## Code

```kotlin
Column {
    NavigationHeader(
        title = "Oat milk",
        navigation = { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", onClick = { /* go back */ }) },
    )
    Breadcrumbs(
        items = listOf(
            Breadcrumb("Groceries") { /* open the category */ },
            Breadcrumb("Drinks") { /* open the subcategory */ },
            Breadcrumb("Oat milk"), // current page: no onClick
        ),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
    )
}
```

## Anatomy

All parts are required: links to the parent pages, a chevron after each link, and the name of the current page at the end.

## Rules

- MUST follow the order of the hierarchy, highest level first. It is not the history of visited pages.
- MUST end with the current page, as plain text that does nothing.
- MUST remove the levels below when someone taps a parent: that parent becomes the current page, at the end of the trail.
- MUST NOT be used for hierarchies of one or two levels.
- MUST show the full trail. When it does not fit, the links that do not fit go to the next line. `Breadcrumbs` does this.

## Content

Use the exact titles of the pages. A link is as wide as its text. A single name that is wider than the screen breaks between
words.

## Specs

| Part | Value |
|---|---|
| Parent link | `labelMedium`, underlined, `contentPrimary` |
| Current page | `labelMedium`, not underlined, `contentPrimary` |
| Chevron | 16 x 16, `contentTertiary`, 8 on each side. It stays on the line of the link before it |
| Space above and below | 16. The component brings 8 of it, so add 8 |
| Space between lines | 16 |

## States

The links have the states of a [link](link.md). The current page has none.

## Behavior

- A tap on a parent opens that page.
- A level without `onClick` is plain text. That is the current page, or a parent that people cannot open.
- In right-to-left layouts the trail runs from right to left and the chevrons are mirrored.

## Accessibility

- Base gives no screen reader text for breadcrumbs. In the library each parent is read like a [link](link.md): its text, and in
  TalkBack the hint to activate it. The chevrons are silent, and the current page has the state selected.
- A link is 36 high. Its touch target is 48 and reaches 6 above and below it: do not place other targets there.
