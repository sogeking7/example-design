# Base UI for Compose Multiplatform

The [Base](https://base.uber.com) design system as a UI library for Kotlin Multiplatform apps on Android and iOS (and desktop JVM).

Colors, type, spacing and motion come from [Base Web](https://github.com/uber/baseweb) 18.2.0. Icons are [Material Symbols](https://fonts.google.com/icons). Sizes and behavior on phones come from the public pages of base.uber.com. The components do not depend on Compose Material; on Android only, the small `material-ripple` library connects the press layer to the ripple of the system.

This is not an official Uber library.

## Guides

[`docs/`](docs/AGENTS.md) holds a guide for every component, foundation and pattern: when to use it, rules, sizes, texts and accessibility, with code that compiles. [`docs/coverage.md`](docs/coverage.md) shows where each public page of base.uber.com went.

The guides are written for people and for AI agents. To let an agent build screens in your app, copy `docs/` into the app's repository, for example to `docs/base-ui/`, and add this line to its `AGENTS.md` or `CLAUDE.md`:

```
Before you write or change UI, read docs/base-ui/AGENTS.md and the guides of the components you use.
```

## Requirements

| | |
|---|---|
| Kotlin | 2.4.10 |
| Compose Multiplatform | 1.11.1 |
| Android | minSdk 24, compileSdk 36 |
| iOS | `iosArm64`, `iosSimulatorArm64` |

## Install

Publish the library to your local Maven repository:

```bash
./gradlew :base-ui:publishToMavenLocal
```

Add it to your shared module:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}

// shared/build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.baseui:base-ui:1.0.0")
        }
    }
}
```

To use the source instead, add `includeBuild("path/to/kmp")` to `settings.gradle.kts` and keep the same dependency line.

The group, artifact and version are set in `gradle.properties`. Change `GROUP` to a name you own before you publish to a public repository.

## Use

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_back
import io.baseui.components.*
import io.baseui.theme.BaseTheme

@Composable
fun App() = BaseTheme {
    var email by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }

    Column {
        NavigationHeader("Account", navigation = { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", onClick = {}) })
        TextField(email, { email = it }, label = "Email", hint = "We never share it")
        ListItem("Payment", description = "Visa ••••4242", trailing = { ListItemChevron() }, onClick = { open = true })
        Button("Save", onClick = {})
    }
    Sheet(visible = open, onDismissRequest = { open = false }, title = "Payment") {
        ListItem("Cash", onClick = { open = false })
    }
}
```

### Theme

`BaseTheme` follows the system's light or dark setting. Read tokens from it anywhere below:

```kotlin
Text("Total", color = BaseTheme.colors.contentSecondary, style = BaseTheme.typography.labelMedium)
```

Change single tokens with `copy`:

```kotlin
BaseTheme(colors = BaseLightColors.copy(contentAccent = Color(0xFF0E8345))) { App() }
```

Menus, popovers, dialogs, sheets and drawers get lighter surfaces in dark mode. Use `BaseElevatedTheme` to do the same for your own floating surfaces.

### Words

The library brings a few words of its own, such as "Close" and what screen readers say about a slider. Translate them once:

```kotlin
BaseTheme(strings = BaseStrings(close = "Закрыть", loading = "Загрузка")) { App() }
```

### Fonts

The Uber Move fonts are proprietary, so the library ships no font and uses the system font of the phone: San Francisco on iOS, and on Android Roboto or the font that the phone's maker or its owner has set. The mono styles use the monospace font of the system. If you have a license, or want another font, pass it in:

```kotlin
BaseTheme(typography = baseTypography(headingFontFamily = myHeadings, textFontFamily = myText)) { App() }
```

### Icons

All icons, also those inside the components, are [Material Symbols](https://fonts.google.com/icons). The library brings them in with the Rounded and Rounded Filled styles, from [Composables](https://composables.com/icons). Search for an icon there and write its name with a capital: `shopping_cart` is `Shopping_cart`.

```kotlin
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Shopping_cart

Icon(MaterialSymbols.Rounded.Shopping_cart, contentDescription = "Cart")
```

Every icon is also in `MaterialSymbols.RoundedFilled`, which Base uses for selected items. `Icon` flips the common arrows and chevrons in right-to-left layouts; for other directional icons add `Modifier.mirrorInRtl()`. Turn on code shrinking (R8) in Android release builds to leave out the icons you do not use.

For the other styles, add `com.composables:icons-material-symbols-outlined-cmp:2.2.1` or `…-sharp-cmp:2.2.1`.

### Motion

Components move as the motion pages of Base describe. `BaseTheme.transitions` has the transitions between screens:

| Transition | Use it between |
|---|---|
| `contextChange()` | unrelated screens, such as the areas of a bottom navigation |
| `drillForward()`, `drillBack()` | a parent and its child, such as a list and its details |
| `slideForward()`, `slideBack()` | siblings, such as the steps of a flow |
| `loaded()` | a placeholder and the loaded content |

```kotlin
val transitions = BaseTheme.transitions
AnimatedContent(
    targetState = open,
    transitionSpec = { if (targetState) transitions.drillForward() else transitions.drillBack() },
) { details -> if (details) Details() else Overview() }
```

When the person turns on reduced motion in the system settings, large movements become a short fade. Check `BaseTheme.reducedMotion` in your own animations.

`SlidingButton` gives haptic feedback on touch, success and failure. On Android, the phone's touch feedback setting must be on.

## Components

| Group | Components |
|---|---|
| Actions | Button, IconButton, ButtonGroup, ButtonDock, TimedButton, SlidingButton, Link |
| Inputs | TextField, TextArea, SearchField, PasswordField, PinCode, PhoneNumberField, PaymentCardField, Select, MultiSelect, Checkbox, TriStateCheckbox, Radio, RadioGroup, Switch, Slider, RangeSlider, SegmentedControl, Stepper, StarRating, Tile, Calendar, RangeCalendar, DatePicker, TimePicker, DateTimePicker, DurationPicker, Pinwheel, FileUpload, FileUploadItem, FileUploadMedia, FormControl |
| Content | Text, Heading, Icon, ListItem, SectionHeading, Accordion, AccordionGroup, Avatar, Card, MessageCard, Table, Tag, Divider, DraggableList, Placeholder, EmptyState |
| Feedback | Badge family, StatusBadge, Banner, SystemBanner, Snackbar, Toast, Spinner, ProgressCircle, ProgressPill, ProgressBar, ProgressSteps |
| Navigation | NavigationHeader, FloatingHeader, BottomNavigation, SideNavigation, Tabs, Breadcrumbs, PageControl, Pagination, CompactPagination, TreeView, Menu |
| Surfaces | Sheet, FullScreenModal, Dialog, Drawer, Popover, Tooltip |
| Foundations | BaseColors, BasePrimitives, BaseTypography, BaseSizing, BaseRadius, BaseElevation, BaseMotion, BaseTransitions, BaseBreakpoints, BaseChartColors, BaseStrings |

Every component has KDoc that says when to use it.

### Not included

- **Top navigation and the full data grid:** Base documents them for the web only. Use `NavigationHeader` and `Table`.
- **Checkbox motion:** Base says that it is not specified yet, so the fade comes from Base Web.
- **Haptics page:** it is locked. Only the haptics on the public page of the sliding button are built in.
- **Charts:** the public page has guidance and colors, but no sizes to build from. The colors are in `BaseChartColors`.
- **Map components:** their pages are locked.
- **Specs that the site keeps to itself:** where a page is locked or gives no numbers, sizes and states come from Uber's Figma file [Base Gallery](https://www.figma.com/design/Rq1YQLK6At8NPHMQTnwzTF). Every component was compared with it, see [coverage](docs/coverage.md).

## Catalog app

The catalog shows every component in light and dark. Each page shows the variants of Uber's Figma file, named as in the file. The few that it cannot show are listed in [coverage](docs/coverage.md#variants-in-the-catalog).

- **Android:** `./gradlew :catalog:androidApp:installDebug`
- **Android files to share:** `./gradlew :catalog:androidApp:assembleDebug :catalog:androidApp:assembleRelease` writes both to `catalog/androidApp/build/outputs/apk`. Release is shrunk with R8, and signed with the debug key of the computer that builds it. For a store, give it a key of its own.
- **iOS:** open `catalog/iosApp/iosApp.xcodeproj` in Xcode and run it.
- **Pictures:** `./gradlew :catalog:shared:screenshots` writes every page to `catalog/shared/build/screenshots`.

## Test

Logic and components, on the desktop and on an iOS simulator:

```bash
./gradlew :base-ui:jvmTest :base-ui:iosSimulatorArm64Test
```

The touch suites run the catalog on a simulator or emulator. They tap, hold, drag, flick, pinch, type, rotate and go back, press every control of every page, take pictures (right to left, large text, dark), and check names and sizes for screen readers.

iOS:

```bash
xcodebuild test -project catalog/iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17 Pro' ARCHS=arm64
```

Android, on the device that you name, so that a connected phone stays untouched:

```bash
ANDROID_SERIAL=emulator-5554 ./gradlew :catalog:androidApp:connectedDebugAndroidTest
```

The samples in the guides:

```bash
python3 tools/check_docs.py
```

Speed on iOS: the tests do not measure it, and the simulator hides lag that an iPhone shows. Profile a Release build and
read the trace with `tools/profile_ios.py`, as [Performance on iOS](docs/ios-performance.md) describes:

```bash
python3 tools/profile_ios.py record --device 'iPhone 17' --seconds 15
```

## License

MIT. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for what comes from Base Web.
