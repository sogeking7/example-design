# Performance on iOS

Why a screen can be smooth on Android and lag on an iPhone, what lagged on both, and how to find out where the time goes.
For people who build with the library and for those who change it.

## Why iOS differs

Your Kotlin code is the same on both phones. What draws it is not: on Android, Compose draws with Android's own graphics,
which keeps many things on the GPU and caches them. On iOS, Compose draws with Skia, and some parts of Compose do more work
there, or do it each frame. So a screen that is smooth on Android proves nothing about the iPhone.

The work that hurts is work done while drawing, because it repeats every frame while anything on the screen moves. A
spinner, a placeholder or a scroll redraws its surroundings 60 to 120 times a second. Anything costly in those
surroundings is paid that often, on the main thread.

## What happened once

The catalog lagged on an iPhone 12 (December 2026). It felt like Kotlin was slow. It was not:

| 14 s on the "Snackbar and toast" page, Release build | Main thread busy | Of that, blurring shadows |
|---|---|---|
| Before | 8,942 ms | 8,344 ms |
| Shadows blurred once per size | 2,394 ms | 7 ms |
| And the shadow bitmaps frozen | 1,157 ms | 16 ms |

The app's own Kotlin code, which builds and lays out the screens, took about 200 ms.

- **Cause.** Compose's `Modifier.dropShadow` caches the blurred shadow on Android only. On iOS it made a new bitmap and blurred
  it on the CPU each time the element was drawn. Every snackbar, toast, dialog and floating button has such a shadow, and
  the spinner of the "Uploading" snackbar redrew them each frame.
- **Fix.** `baseShadow` blurs a shadow once and reuses the bitmap. It also freezes the bitmap: iOS copies a bitmap that may
  still change each time it is drawn, then sends the copy to the GPU again.
- **Why nobody saw it.** The tests check what is on the screen, not how long it takes. The simulator runs on the Mac's
  processor and graphics, which are faster than a phone's, so the lag barely showed there.

## A shadow that changes size

The same day a sheet lagged on an Android phone when a field in it got focus. The keyboard pushes the sheet up. Once the
sheet reaches the top of the screen, it gets shorter on every frame while the keyboard keeps rising. The shadow was blurred
once per size, so it was blurred again, at the size of the whole sheet, on each of those frames. Frames took about 60 ms
instead of 8. Compose's own `dropShadow` does the same, on both phones.

| Main thread while the keyboard opens, Android | Blurring the sheet's shadow |
|---|---|
| Before | 26.5% |
| A small shadow, stretched | 1.7% |

- **Fix.** `baseShadow` blurs a small copy of the shape once: its corners, and one row and one column of straight edge.
  Drawing stretches that row and that column to the size of the element, so the shadow no longer depends on the size.
  `ShadowCacheTest` checks that it looks exactly like Compose's shadow, and that it is not blurred again while the size
  changes.
- **The lesson.** Something that is cached per size is not cached during an animation that changes the size: a sheet above
  the keyboard, a snackbar that grows, a list item that expands.

## Rules

- MUST NOT use Compose's `Modifier.dropShadow` or `Modifier.innerShadow`. Use `baseShadow` with a `BaseElevation`. Inside
  the library, a shadow that is no token uses `cachedDropShadow`. `ShadowRuleTest` fails when someone forgets.
- MUST judge speed with a Release build on a phone. The simulator hides lag, and a Debug build runs Kotlin without
  optimization.
- MUST place `SnackbarHost` and `ToastHost` over the content, last in a `Box` that fills the screen. In a scrolling column
  each message pushes the page down and back up.
- SHOULD keep costly work out of drawing: no blurs, new bitmaps or big paths in `drawBehind`, `drawWithContent` or a
  `DrawModifierNode` without a cache. Build them once, and not again when only the size changes: an element that grows
  or shrinks in an animation draws each frame at a new size.
- SHOULD profile again after each update of Compose Multiplatform. The iOS port changes faster than the Android one.

## Find where the time goes

Profile the same steps before and after a change, and compare the numbers.

On a simulator, with a Release build:

```bash
cd catalog/iosApp
xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release -destination 'platform=iOS Simulator,name=iPhone 17' -derivedDataPath ../../build/ios-release build
xcrun simctl install 'iPhone 17' ../../build/ios-release/Build/Products/Release-iphonesimulator/iosApp.app
xcrun simctl launch 'iPhone 17' io.baseui.catalog -page "Snackbar and toast"
cd ../..
python3 tools/profile_ios.py record --device 'iPhone 17' --seconds 15 --find DropShadowPainter Recomposer
```

Use the app while it records: tap, scroll, open and close things.

On an iPhone: in Xcode choose Product > Profile, which builds Release, pick Time Profiler, record, and save the trace.
Then read it:

```bash
python3 tools/profile_ios.py summary ~/Desktop/catalog.trace --find DropShadowPainter Recomposer
```

The summary shows the CPU time of each thread, the busiest functions, and the Kotlin code that led to each. Look first at
the main thread. When most of its time sits below one function of the library, that is the place to fix. When it is
spread over `Recomposer` and `measureAndLayout`, the screen recomposes or lays out too often.
