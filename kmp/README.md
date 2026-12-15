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

Your project must use these:

| | |
|---|---|
| Kotlin | 2.4.10 |
| Compose Multiplatform | 1.11.1 or newer |
| Gradle | 9.4.1, or another version that Android Gradle Plugin 9.2.1 supports. The library builds with the Gradle of your project. |
| Android | minSdk 24 or higher, compileSdk 36 or higher |
| iOS | `iosArm64` and `iosSimulatorArm64` only. The library has no `iosX64`, so a project that declares it cannot resolve the library. |

The library was tested in a project with the same Kotlin version. Other Kotlin versions can fail.

## Install

The library is not on a public Maven repository. Add this repository to your project as a git submodule, and Gradle builds the library from its source together with your project. Each project then keeps the version that it checked out.

### 1. Add the submodule

In the root of your project:

```bash
git submodule add https://github.com/sogeking7/example-design.git external/base-ui
git -C external/base-ui checkout v1.5.0
git add .gitmodules external/base-ui
git commit -m "Add Base UI 1.5.0"
```

The repository is public. Use the HTTPS address: then everyone who clones your project gets the library, also CI, without an SSH key or a sign-in.

### 2. Include the library's build

In `settings.gradle.kts` of your project:

```kotlin
includeBuild("external/base-ui/kmp") {
    dependencySubstitution {
        substitute(module("io.baseui:base-ui")).using(project(":base-ui"))
    }
}
```

Do not remove `dependencySubstitution`. Gradle connects a dependency to an included build by the group of the Gradle project. The Gradle project of the library has the group `base-kmp`, not `io.baseui`. Without this block, `io.baseui:base-ui` cannot be resolved.

### 3. Add the dependency

In `build.gradle.kts` of your shared module:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.baseui:base-ui:1.5.0")
        }
    }
}
```

The submodule chooses the version, not this line. Keep the two the same, so that the line tells the truth.

### 4. Give the library the Android SDK

The library also builds its Android part, so it must find the Android SDK. Set `ANDROID_HOME`, or put a `local.properties` file with `sdk.dir=/path/to/Android/sdk` in `external/base-ui/kmp`. That file is not in git.

Then sync Gradle, and wrap your UI in `BaseTheme`, as [Use](#use) shows.

### Clone a project that uses the library

```bash
git clone --recursive git@github.com:you/your-app.git
```

In a clone that does not have the library yet:

```bash
git submodule update --init
```

A CI server needs no key for the library, because this repository is public. In GitHub Actions, use `actions/checkout` with `submodules: recursive`.

### Update to a new version

In the project that uses the library:

```bash
git -C external/base-ui fetch --tags
git -C external/base-ui checkout v1.5.0
git add external/base-ui
git commit -m "Update Base UI to 1.5.0"
```

Change the version in the dependency line to the same number.

### Change the library from your project

Changes to the files in `external/base-ui/kmp` are in the next build of your project. Nothing has to be published.

After `checkout v1.5.0` the submodule is not on a branch. Before you change files, go to a branch, and push from there:

```bash
git -C external/base-ui switch main
```

Then commit the new submodule commit in your project too.

### Release a new version

In this repository:

1. Change `VERSION_NAME` in `gradle.properties`. In `catalog/androidApp/build.gradle.kts`, change `versionName` to the same number and add 1 to `versionCode`.
2. Commit, then tag and push: `git tag -a v1.5.0 -m "v1.5.0"` and `git push origin main v1.5.0`.

### Without a submodule

On one computer only, you can publish the library to the local Maven repository and use it from there. Every other computer, and CI, must do the same.

In the `kmp` folder of a clone of this repository:

```bash
./gradlew :base-ui:publishToMavenLocal
```

```kotlin
// settings.gradle.kts of your project
dependencyResolutionManagement {
    repositories {
        mavenLocal { content { includeGroup("io.baseui") } }
        google()
        mavenCentral()
    }
}
```

Use the same dependency line as in step 3. `includeGroup` makes sure that only the library comes from the local Maven repository.

The group, artifact and version of the published library are set in `gradle.properties`.

## Use

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Arrow_back
import io.baseui.components.*
import io.baseui.theme.BaseTheme

@Composable
fun App() = BaseTheme {
    var email by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }

    Column {
        NavigationHeader("Account", navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", onClick = {}) })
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

The Uber Move fonts are proprietary, so the library uses Inter, which it bundles: text looks the same on every phone, on Android and iOS. Your app has nothing to set up. For the phone's own font pass `FontFamily.SansSerif`. The mono styles use the monospace font of the system. If you have a license, or want another font, pass it in:

```kotlin
BaseTheme(typography = baseTypography(headingFontFamily = myHeadings, textFontFamily = myText)) { App() }
```

### Icons

All icons, also those inside the components, are [Material Symbols](https://fonts.google.com/icons). `BaseIcons` holds the ones the library uses, outlined and filled, with lines of 2 and square ends as Uber's own icons (weight 400). Write the name with a capital: `shopping_cart` is `Shopping_cart`. Every other icon is in `MaterialSymbols.Outlined`, from [Composables](https://composables.com/icons), in the same weight. See [Icons](docs/foundations/icons.md).

```kotlin
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Shopping_cart

Icon(BaseIcons.Outlined.Shopping_cart, contentDescription = "Cart")
```

Every icon is also in `BaseIcons.Filled`, which Base uses for selected items. `Icon` flips the common arrows and chevrons in right-to-left layouts; for other directional icons add `Modifier.mirrorInRtl()`. Turn on code shrinking (R8) in Android release builds to leave out the icons you do not use.

`MaterialSymbols.Rounded` comes along too, for apps that already use it. Do not mix the two styles.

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
| Foundations | BaseColors, BasePrimitives, BaseTypography, BaseSizing, BaseRadius, BaseElevation, BaseMotion, BaseTransitions, BaseBreakpoints, BaseChartColors, BaseMapColors, BaseStrings |

Every component has KDoc that says when to use it.

### Not included

- **Top navigation and the full data grid:** Base documents them for the web only. Use `NavigationHeader` and `Table`.
- **Checkbox motion:** Base says that it is not specified yet, so the fade comes from Base Web.
- **Haptics page:** it is locked. Only the haptics on the public page of the sliding button are built in.
- **Charts:** the public page has guidance and colors, but no sizes to build from. The colors are in `BaseChartColors`.
- **Map components:** their pages are locked. The colors of the map itself are in `BaseMapColors`.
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
