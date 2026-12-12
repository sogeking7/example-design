# Choosing a component

Find the task, take the component. Each table covers one kind of task. The guide of the component has the details.

Source: https://base.uber.com/6d2425e9f/p/556814, and the "Use something else" parts of the single component pages.

Rules for all tables:

- MUST use the component of the library when one fits. Build your own only when no row fits, see
  [Building with Base](building-with-base.md).
- MUST NOT pick a component for its look. Pick it for what it does: a link goes somewhere, a button does something.

## Move around the app

| Task | Use | Not |
|---|---|---|
| Tell where I am, go back, one or two actions of the screen | [`NavigationHeader`](../components/navigation-header.md) | `SectionHeading`, your own bar |
| The same above a map or photo | [`FloatingHeader`](../components/navigation-header.md) | `NavigationHeader`, bare icons |
| Switch between the 3 to 5 main areas of the app | [`BottomNavigation`](../components/bottom-navigation.md) | `Tabs` |
| Switch between related groups of content on one screen | [`Tabs`](../components/tabs.md) | `BottomNavigation` |
| See the same content in another form, or filter it. Up to 5 options | [`SegmentedControl`](../components/segmented-control.md) | `Tabs` |
| Many sections, next to the content on a wide screen | [`SideNavigation`](../components/side-navigation.md) | `BottomNavigation` |
| Open the details of one thing | [`ListItem`](../components/list-item.md) with `onClick` | `Button`, a chevron |
| Open a list or a menu with more options | [`ListItem`](../components/list-item.md) with `onClick` and `ListItemChevron` | `Button` |
| Go somewhere from inside a text, open a document, mail or call | [`Link`](../components/link.md) | `Button` |
| Show the path in a deep hierarchy and jump up | [`Breadcrumbs`](../components/breadcrumbs.md) | `ProgressSteps` |
| Open and close levels of nested data | [`TreeView`](../components/tree-view.md) | `Accordion` |
| Slides, one full element at a time, up to 5 | [`PageControl`](../components/page-control.md) with a pager | `Pagination` |
| Pages of a long result: up to 9 | [`Pagination`](../components/pagination.md) | `PageControl` |
| Pages of a long result: 10 and more | [`CompactPagination`](../components/pagination.md) | `Pagination` |

Tabs or bottom navigation? Areas that have nothing to do with each other go into the bottom bar. Parts of one subject are tabs.

Tabs or segmented control? If the content lives only under that option, use tabs. If the same item can appear under several
options, use a segmented control.

## Do something

| Task | Use |
|---|---|
| The main action of the screen. Only one per screen | [`Button`](../components/button.md), `ButtonKind.Primary` |
| Other actions | [`Button`](../components/button.md), `ButtonKind.Secondary` |
| Cancel, skip, dismiss | [`Button`](../components/button.md), `ButtonKind.Tertiary` |
| Delete something for good. Not for logging out | [`Button`](../components/button.md) with a danger kind |
| Keep the actions of a screen in reach while the content scrolls | [`ButtonDock`](../components/button-dock.md) around the buttons |
| An action with an icon only, when the icon is well known | [`IconButton`](../components/button.md) |
| Confirm the last step when a tap by accident would cost money or cannot be undone | [`SlidingButton`](../components/sliding-button.md) |
| An optional action that runs by itself after a time, at least 15 seconds | [`TimedButton`](../components/timed-button.md) |
| A list of actions or places behind one button | [`Menu`](../components/menu.md), on phones also [`Sheet`](../components/sheet.md) |
| A few related actions in little space | [`ButtonGroup`](../components/button-group.md) |
| Start one of two or more things that need a picture or details | [`Tile`](../components/tile.md). For a single one: [`Card`](../components/card.md) |
| An action that floats above scrolling content or a map | see [Floating action button](../components/floating-action-button.md) |

## Choose and set values

| Task | Use |
|---|---|
| Turn one setting on or off, at once | [`Switch`](../components/switch.md) |
| Agree to something, confirmed by a button | [`Checkbox`](../components/checkbox.md) |
| Pick any number of options | [`Checkbox`](../components/checkbox.md) in list items |
| Pick all or none of them | [`TriStateCheckbox`](../components/checkbox.md) |
| Pick exactly one of 2 to 5 | [`Radio`](../components/radio.md) |
| Pick exactly one of more | [`Select`](../components/select.md) |
| Pick several in a form field | [`MultiSelect`](../components/select.md) |
| Quick filters | [`ButtonGroup`](../components/button-group.md) or selectable [`Tag`](../components/tag.md) |
| Pick by picture, price or details | [`Tile`](../components/tile.md) |
| A value on a scale, where feeling matters more than the exact number | [`Slider`](../components/slider.md) |
| A range between two values | [`RangeSlider`](../components/slider.md) |
| A small whole number, such as guests or items | [`Stepper`](../components/stepper.md) |
| A whole number in a form, typed or stepped | [`StepperField`](../components/stepper-field.md) |
| Rate something | [`StarRating`](../components/star-rating.md) |
| Put things in order | [`DraggableList`](../components/draggable-list.md) |

More: [Selection](selection.md).

## Type and pick data

| Task | Use |
|---|---|
| One line of text | [`TextField`](../components/text-field.md) with `label` and `hint` |
| Several lines | [`TextArea`](../components/text-field.md) |
| Search | [`SearchField`](../components/text-field.md) |
| Password | [`PasswordField`](../components/text-field.md) |
| Code of 4 to 8 characters | [`PinCode`](../components/pin-code.md) |
| Phone number, card number | [`PhoneNumberField`, `PaymentCardField`](../components/phone-and-card-fields.md) |
| Parts of one answer side by side, such as title and name | [`FieldGroup`](../components/field-group.md) |
| A date or a range of dates | [`DatePicker`, `Calendar`, `RangeCalendar`](../components/calendar-and-date-picker.md) |
| A time, or a date and time in the near future | [`TimePicker`, `DateTimePicker`](../components/time-picker.md) |
| A duration | [`DurationPicker`](../components/time-picker.md) |
| Photos and files | [`FileUpload`](../components/file-upload.md), with a `FileUploadItem` or `FileUploadMedia` for each file |
| A label, hint or error for a group of controls, such as radios | [`FormControl`](../components/text-field.md) |

More: [Forms](forms.md).

## Show content

| Task | Use | Not |
|---|---|---|
| Rows of the same kind that people scan: results, settings, trips | [`ListItem`](../components/list-item.md) | `Card`, `Table` |
| Rich content to browse, one subject each, with a picture | [`Card`](../components/card.md) | `ListItem` |
| Title above a part of the page | [`SectionHeading`](../components/section-heading.md) | `NavigationHeader` |
| Extra content that few people need | [`Accordion`](../components/accordion.md), several in an `AccordionGroup` | for errors or anything that most people open |
| Values in several columns that people compare | [`Table`](../components/table.md) | `ListItem` |
| A trend, a share, a comparison | [a chart](../components/charts.md) | `Table` |
| A person | [`Avatar`](../components/avatar.md) | `Icon` |
| A status, category or offer as a word | [`Tag`](../components/tag.md) | `NotificationBadge` |
| A status as a picture, for example in a dialog or empty state | [`StatusBadge`](../components/status-badge.md) | `Icon` |
| How many new things | [`NotificationBadge`](../components/badge.md) | `Tag` |
| That something is new, without a number | [`HintBadge`](../components/badge.md) | `NotificationBadge` with 0 |
| An existing rating | [`DescriptiveRating`](../components/star-rating.md) | `StarRating` |
| Separate groups of content | space first, then [`Divider`](../components/divider.md) | |

## Show that something takes time

| Task | Use |
|---|---|
| First load of a screen whose layout is known | [`Placeholder`, `TextPlaceholder`](../components/placeholder.md) in a `PlaceholderGroup` |
| Wait after a tap on a button | `loading` of the [`Button`](../components/button.md) |
| Other short wait after an action, in the middle of its container | [`Spinner`](../components/progress-circle.md) |
| Longer work with known progress | [`ProgressBar`](../components/progress-bar.md) at an edge, [`ProgressCircle`](../components/progress-circle.md) in the center |
| A countdown with a label | [`ProgressPill`](../components/progress-circle.md) |
| Position in a flow with few steps | [`ProgressBar`](../components/progress-bar.md) with segments |
| Named steps, three or more, with their state | [`ProgressSteps`](../components/progress-steps.md) |

## Tell people something

| Task | Use | Blocks |
|---|---|---|
| A problem or state of the whole app: offline, maintenance, update | [`SystemBanner`](../components/system-banner.md) | no |
| The state of this page or of one part of it | [`Banner`](../components/banner.md) | no |
| The result of what the person just did | [`Snackbar`](../components/snackbar.md), on tablets also [`Toast`](../components/toast.md) | no |
| What is wrong with a field | `hint` of the [field](../components/text-field.md) with `FieldStatus.Error` | no |
| Nothing here yet, all done, or loading failed | [`EmptyState`](../components/empty-state.md) | no |
| An offer or a campaign | [`MessageCard`](../components/message-card.md) | no |
| A short tip about one element | [`Tooltip`](../components/tooltip.md) | no |
| More explanation at one element, or a guided tour | [`Popover`](../components/popover.md) | no |
| A question or warning that must be answered now | [`Dialog`](../components/dialog.md) | yes |

MUST NOT put critical information into a snackbar, toast or tooltip: they go away. More:
[Feedback and status](feedback-and-status.md).

## Open something on top

| Task | Use |
|---|---|
| A short question with 2 or 3 answers | [`Dialog`](../components/dialog.md) |
| Details, filters or steps that belong to the screen behind | [`Sheet`](../components/sheet.md) |
| The same on a tablet, from the side | [`Drawer`](../components/drawer.md) |
| A task of its own that returns here when done: sign-up, long form, terms | [`FullScreenModal`](../components/full-screen-modal.md) |
| A short list of actions | [`Menu`](../components/menu.md) |
| Something that stays open while people use the screen behind, such as results over a map | [`Sheet`](../components/sheet.md), [`Dialog`](../components/dialog.md) or [`Drawer`](../components/drawer.md) with `modal = false` |

Sheet or dialog? Take a sheet when the person needs to see or reach the screen behind, when the content is long, or when there
are several steps. Else a dialog. More: [Modality](modality.md).

## Not in the library

| In Base | Use instead |
|---|---|
| Charts | Canvas or a chart library with `BaseChartColors` and the rules from [Charts](../components/charts.md) |
| Data table (large sets, filters, batch actions) | [Table](../components/table.md#large-sets-of-data) |
| Floating action button | [the way described in its guide](../components/floating-action-button.md) |
| Top navigation | Web only. On phones [`NavigationHeader`](../components/navigation-header.md) and [`BottomNavigation`](../components/bottom-navigation.md) |

## Code

Three choices on one screen: the header names the place, tabs switch the content, list items open the details.

```kotlin
var period by remember { mutableStateOf(0) }
val trips = listOf(listOf("Airport", "Central station"), listOf("Harbor"))

Column {
    NavigationHeader(
        title = "Activity",
        navigation = { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", onClick = { /* go back */ }) },
    )
    Tabs(listOf(Tab("Upcoming"), Tab("Past")), selected = period, onSelect = { period = it })
    trips[period].forEach { place ->
        ListItem(text = place, onClick = { /* open the trip */ })
    }
}
```
