# Measuring motion and speed

How to tell whether the library is smooth, and how to keep it so. For what to avoid on iOS see
[Performance on iOS](ios-performance.md); for the motion itself see [Motion](foundations/motion.md).

The library's own: Base says nothing about measuring.

## Rules

- MUST judge with a Release build on a physical phone. A Debug build of Compose is several times slower, on Android most
  of all, and the iOS simulator hides lag that the phone shows.
- MUST compare distributions of frame time (p50, p90, p95, p99) and the frames over budget, never an average frame rate.
- MUST write down, with every result: the phone, its refresh rate, the OS version, the build, the commit and the scenario.
- MUST set a limit for each scenario from a measured baseline on the phones that matter, with a small margin for noise.
  There is no one limit for every phone: 120 Hz leaves 8.3 ms a frame, 60 Hz 16.7 ms.
- MUST keep an optimization only when it measures better and changes nothing in meaning, accessibility, reduced motion or
  gestures.

## Android: Macrobenchmark

`:catalog:benchmark` measures the catalog in its `benchmark` build type: the release code, minified, profileable and not
debuggable. Connect a phone, then:

```bash
./gradlew :catalog:benchmark:connectedBenchmarkAndroidTest
```

| Test | Scenario of the plan |
|---|---|
| `coldStartup` | cold start to the first frame |
| `orderListScroll` | 300 rows with changing status dots, flung down and up |
| `navigationPushPop` | open an order and go back, by button and by back, four times |
| `dialogOpenClose` | open, change the content, close, six times |
| `sheetDrag` | drag between detents, turn around halfway, fling away |
| `drawerReopen` | open, back, reopen while it leaves |

Results and Perfetto traces land in `catalog/benchmark/build/outputs/connected_android_test_additional_output/`. Open a
trace in Android Studio's profiler or at ui.perfetto.dev to split the time into the UI thread, the RenderThread and the
GPU.

## Android: baseline profile

The catalog's baseline profile belongs in `catalog/androidApp/src/main/baseline-prof.txt`, and `profileinstaller`
installs it also where the store does not (sideloads, `adb install`). It is not written yet: until it is, the benchmarks
below have no profile to compile with. Without it, the first open of each screen and the first
scroll run in the interpreter and the JIT, and drop frames, above all on a 60 Hz phone. Write it again when the journeys
or the library change much, on a physical phone with Android 13 or later:

```bash
./gradlew :catalog:benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=io.baseui.catalog.benchmark.BaselineProfileGenerator
```

Then copy `BaselineProfileGenerator_generate-baseline-prof.txt` from
`catalog/benchmark/build/outputs/connected_android_test_additional_output/` to
`catalog/androidApp/src/main/baseline-prof.txt`. The benchmarks above compile with `CompilationMode.Partial()`, which
uses that profile, so measure again after you change it.

## Battery: frames asked for nothing

Every frame that something asks for wakes the UI thread and the RenderThread, at 60 to 120 a second. On a screen that
otherwise rests, that is most of what it costs in battery.

- MUST change a value that changes in steps on a timer (`delay` in a `LaunchedEffect`), not with an infinite transition:
  `PinCode`'s cursor blinks twice a second and asked for every frame to do it.
- MUST share one frame loop between parts that animate together. Each standalone `Placeholder` ran its own clock: ten on a
  screen were ten frame loops. They now share the clock of `BaseTheme`, which runs only while one of them is shown.
- MUST NOT allocate while drawing a frame: the indeterminate `ProgressBar` built 33 colors and a new gradient each frame.
  Make brushes once with `remember` and move or stretch them with `withTransform`.
- `FrameLoopRuleTest` allows an infinite transition and a frame loop only in the files that need one each frame.

To feel the motion yourself, install the same release build: `./gradlew :catalog:androidApp:installRelease`, then open
"Motion lab" and "Order list" in Foundations.

## iOS: Instruments

Build the catalog in Release in Xcode (Product › Profile), on a phone, and record with:

- Animation Hitches, for frames that came late, while you run the scenarios above by hand on "Motion lab" and "Order list".
- Time Profiler, to see where the main thread spends a slow frame.

Write the phone, the iOS version and the commit next to the trace.

## What the library does for speed

- Values that change every frame of a motion are read in the layer or draw phase, not in composition: the offset of a
  sheet, the panel of a drawer, both screens of `MotionNavHost`, the highlight of tabs and segmented controls, the knob and
  colors of a switch, the chevrons of an accordion and a tree view, the dots of a page control, progress fills and
  spinners. A frame of these motions recomposes and measures nothing.
- A gesture owns one progress value, and everything it moves derives from it: the sheet's anchored drag, the drawer's
  `closing`, the navigation host's `progress`.
- Lazy lists of the library give keys where their items can change (`PhoneNumberField`'s countries). Lists of fixed
  length (pickers, pagination) keep the index. In an app, give `key` and `contentType` to every lazy list whose data
  changes, and keep a status that changes often in its own small state, drawn by a small element, as "Order list" does.
- No item animation runs on a refresh: animate placement only for an insert, a removal or a move that the person made.
- A `graphicsLayer` is not free: it can add a layer to compose on the GPU. The library uses one only where something moves
  or turns every frame.

## Limits of Compose Multiplatform

- On iOS Compose draws with Skia into a Metal layer: blur and shadows cost more than on Android. Take shadows from
  `baseShadow` only.
- The back swipe of iOS reaches the library through `navigationevent`, as the back gesture of Android 14 and later does.
  Older Android versions send only a completed back, without progress.
- Haptics on iOS go through UIKit's feedback generators, picked by Compose; the patterns differ from Android's.
