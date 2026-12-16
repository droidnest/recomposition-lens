# Recomposition Lens

**See your Compose recompositions on-device, in real time, without a cable or Layout Inspector.**

[![CI](https://github.com/droidnest/recomposition-lens/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/droidnest/recomposition-lens/actions/workflows/ci.yml)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026-4285F4.svg?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
![minSdk](https://img.shields.io/badge/minSdk-23-brightgreen)
[![License](https://img.shields.io/badge/license-Apache%202.0-green.svg)](LICENSE)

> **Status:** pre-1.0, not on Maven Central yet: the first release, `0.1.0`, is pending. The public API may change until `1.0.0`.

Recomposition Lens draws a live **heatmap** over your UI: each tracked composable is outlined in a color that shifts from green to red as it recomposes more often. Tap the floating badge to open a panel listing the hottest composables, their counts, and their recompositions per second.

It's built for the moment when a screen "feels janky" and you want an answer in seconds, on a real device, in a debug build your QA team already has.

<p align="center"><img src="docs/assets/demo.gif" width="300" alt="Recomposition Lens heatmap demo"/></p>

---

## Table of contents

- [Features](#features)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Tracking composables](#tracking-composables)
- [The overlay](#the-overlay)
- [Reading the heatmap](#reading-the-heatmap)
- [Configuration](#configuration)
- [Programmatic access & tests](#programmatic-access--tests)
- [Release builds (no-op)](#release-builds-no-op)
- [How it works](#how-it-works)
- [Limitations](#limitations)
- [Common fixes for hot composables](#common-fixes-for-hot-composables)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

---

## Features

- 🔥 **Live heatmap.** Composables are outlined and colored by recomposition frequency.
- 🔢 **Per-composable counters.** Total count and a rolling rate (recompositions/sec).
- 📋 **Leaderboard panel.** The hottest composables at a glance, sortable and resettable.
- 🎯 **Opt-in tracking.** One modifier per composable you care about, with no global slowdown.
- 🧪 **Test API.** Assert recomposition budgets in UI tests to catch regressions in CI.
- 🚫 **Zero cost in release.** A `no-op` artifact with identical API and empty implementations.
- 📱 **Works on any device.** No ADB, no Android Studio, no profiler attached.

---

## Installation

Until `0.1.0` is on Maven Central, publish the library to your local Maven repository with `./gradlew publishToMavenLocal`, add `mavenLocal()` to your repositories and use version `0.1.0-SNAPSHOT`. Once it is released:

```toml
# gradle/libs.versions.toml
[versions]
recompositionLens = "0.1.0"

[libraries]
recomposition-lens      = { module = "io.github.droidnest:recomposition-lens",       version.ref = "recompositionLens" }
recomposition-lens-noop = { module = "io.github.droidnest:recomposition-lens-noop",  version.ref = "recompositionLens" }
recomposition-lens-test = { module = "io.github.droidnest:recomposition-lens-test",  version.ref = "recompositionLens" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    debugImplementation(libs.recomposition.lens)
    releaseImplementation(libs.recomposition.lens.noop)
    androidTestImplementation(libs.recomposition.lens.test)
}
```

Same pattern as LeakCanary: real implementation in debug, empty stubs in release.

---

## Quick start

### 1. Wrap your root

```kotlin
import io.droidnest.recompositionlens.RecompositionLens
import io.droidnest.recompositionlens.recompositionLens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RecompositionLens {
                AppTheme { AppNavHost() }
            }
        }
    }
}
```

### 2. Tag the composables you want to watch

```kotlin
@Composable
fun AccountCard(account: Account, modifier: Modifier = Modifier) {
    Card(modifier = modifier.recompositionLens("AccountCard")) {
        Text(account.label)
        Text(account.balance.formatted)
    }
}
```

### 3. Run the debug build

A small floating badge appears. Tap it to toggle the heatmap; long-press to open the leaderboard.

---

## Tracking composables

### Modifier (recommended)

```kotlin
Modifier.recompositionLens(
    tag: String,                    // shown in the panel and on the overlay
    group: String? = null,          // optional: group by screen or feature
    key: Any? = null,               // optional: count lazy list items separately
)
```

The modifier records **its enclosing composable's** recompositions and the layout bounds used to draw the outline.

### Wrapper composable

For composables that don't take a `Modifier`, or to track a whole section:

```kotlin
TrackRecompositions(tag = "TransactionsList") {
    LazyColumn { /* ... */ }
}
```

It counts each time the section itself is recomposed with new inputs. Recompositions that stay inside its children (a lazy list scrolling, for example) are not counted: tag those children directly.

### Lazy lists

Item-level tracking uses the item key, so each row is counted separately:

```kotlin
items(transactions, key = { it.id }) { tx ->
    TransactionRow(
        tx = tx,
        modifier = Modifier.recompositionLens("TransactionRow", key = tx.id),
    )
}
```

In the panel, rows are aggregated under `TransactionRow` with an expandable per-key breakdown.

---

## The overlay

| Gesture | Action |
|---|---|
| Tap badge | Toggle heatmap on/off |
| Long-press badge | Open leaderboard panel |
| Drag badge | Move it out of the way |
| Double-tap badge | Reset all counters |

The **leaderboard panel** shows, for each tag:

| Column | Meaning |
|---|---|
| **Count** | Recompositions since the last reset |
| **Rate** | Recompositions per second over the last 2 s window |
| **Peak** | Highest rate observed |
| **Group** | Screen or feature, if provided |

Counters can be reset from the panel, automatically on navigation (`resetOnNavigation = true`), or programmatically.

---

## Reading the heatmap

| Color | Rate (default thresholds) | Interpretation |
|---|---|---|
| 🟢 Green | < 2 / s | Normal. Recomposes on real state changes. |
| 🟡 Yellow | 2–10 / s | Worth a look if the screen is idle. |
| 🔴 Red | > 10 / s | Likely unnecessary work: unstable params, state read too high, or an animation driving composition. |

Outlines fade after **1 s** without recomposition, so a static screen should go quiet. **A red outline on an idle screen is the signal you're looking for.**

---

## Configuration

```kotlin
RecompositionLens(
    config = LensConfig(
        enabled = true,
        showOverlayOnStart = false,
        thresholds = HeatThresholds(warmPerSecond = 2f, hotPerSecond = 10f),
        fadeOutMillis = 1_000,
        rateWindowMillis = 2_000,
        resetOnNavigation = true,
        badgePosition = BadgePosition.BottomEnd,
        logToLogcat = false,         // logs "Lens: AccountCard x42" lines
    ),
) {
    App()
}
```

You can also toggle it at runtime, for example from a debug drawer:

```kotlin
LensController.setOverlayVisible(true)
LensController.setPanelVisible(true)
LensController.reset()
```

Navigation is detected without a navigation dependency: each destination (a Navigation Compose back stack entry, a Fragment) has its own `LifecycleOwner`, and resuming a different one than last time counts as a navigation.

---

## Programmatic access & tests

`recomposition-lens-test` lets you put a **recomposition budget** on a screen and fail the test if it's exceeded. It's a cheap guard against performance regressions in CI.

```kotlin
@get:Rule
val composeRule = createComposeRule()

@get:Rule
val lens = RecompositionLensRule()

@Test
fun typingAmount_doesNotRecomposeAccountHeader() {
    composeRule.setContent { TransferScreen(fakeStore()) }

    lens.reset()
    composeRule.onNodeWithTag("amount").performTextInput("1250")

    lens.assertRecompositions("AccountHeader", atMost = 0)
    lens.assertRecompositions("AmountField", atMost = 4)
}
```

| API | Description |
|---|---|
| `lens.reset()` | Clears all counters |
| `lens.countOf(tag)` | Current count for a tag |
| `lens.assertRecompositions(tag, atMost)` | Fails with a readable message if exceeded |
| `lens.snapshot()` | All counters as a `Map<String, LensStats>` |

Counters are also available from app code via `LensController.snapshot()`, useful for attaching to bug reports.

---

## Release builds (no-op)

`recomposition-lens-noop` exposes the **same public API** with empty implementations:

- `RecompositionLens { }` just calls its content.
- `Modifier.recompositionLens(...)` returns `this`.
- `LensController` methods do nothing.

No overlay, no counters, no allocations. R8 strips the rest. You never need `if (BuildConfig.DEBUG)` checks in your UI code.

---

## How it works

1. **Counting.** `Modifier.recompositionLens` is backed by a node that increments a counter each time the enclosing composable recomposes and hands the new value to the tracker. Counting is a single atomic increment.
2. **Bounds.** The node's layout coordinates are reported to the tracker, which keeps the latest bounds per tag/key in root coordinates.
3. **Rate.** The tracker keeps timestamps in a fixed-size ring buffer per tag to compute a rolling rate without allocations on the hot path.
4. **Drawing.** `RecompositionLens { }` places a single overlay layer above your content. It draws all outlines in one `drawWithContent` pass and is **excluded from tracking**, so the lens never measures itself.
5. **Frame-throttled updates.** The overlay reads tracker state at most once per frame through `withFrameNanos`, so drawing the heatmap doesn't amplify the recompositions it's measuring.

```
your composable ──▶ LensNode ──▶ Tracker (counts, rates, bounds)
                                      │
                                      ▼  (≤ 1 read / frame)
                         Overlay layer ──▶ heatmap + badge + panel
```

---

## Limitations

Being honest about what this tool can and can't see:

- **Opt-in only.** It sees only composables you tag. Untagged composables aren't counted. Automatic tracking of every composable needs a compiler plugin (see [Roadmap](#roadmap)).
- **Recompositions, not skips.** It counts how often a composable recomposes, not how often it was *skipped*. For skip counts and stability reports, use Layout Inspector and the Compose compiler metrics alongside this tool.
- **Debug builds only.** Debug builds aren't representative of release performance in absolute terms. Use the lens to find *relative* hotspots, and Macrobenchmark to measure real frame times.
- **Approximate attribution.** A modifier attributes recompositions to the composable that applies it. If you tag a deeply shared component, every caller contributes to the same tag unless you pass a distinct `tag` or `key`.

---

## Common fixes for hot composables

When something lights up red, these are the usual suspects:

| Symptom | Likely cause | Fix |
|---|---|---|
| Whole screen red while typing | Text state hoisted to screen level and read at the top | Read state as low as possible; pass lambdas (`{ state.amount }`) instead of values |
| List rows red on scroll | Unstable item class (`List`, `var`, or a class from a non-Compose module) | Use immutable collections, annotate with `@Immutable`/`@Stable`, or enable strong skipping |
| Red during animation | Animated value read in composition | Read it in `Modifier.graphicsLayer {}` / `drawBehind {}` / `offset {}` lambdas instead |
| Child red when parent changes | Lambda recreated every recomposition | Use method references or `remember`ed lambdas |
| Constant red at idle | A `Flow` emitting equal values, or `derivedStateOf` missing | Add `distinctUntilChanged()`, wrap derived values in `derivedStateOf` |

---

## Roadmap

- [x] `0.1`: modifier, wrapper, heatmap overlay, badge, no-op artifact
- [x] `0.2`: leaderboard panel, per-key breakdown for lazy lists
- [x] `0.3`: `recomposition-lens-test` with budget assertions
- [ ] `0.4`: export a session report (JSON / shareable text) for bug reports
- [ ] `0.5`: Compose Multiplatform support (Desktop, iOS)
- [ ] `0.6`: optional Kotlin compiler plugin for automatic tracking of all composables
- [ ] `1.0`: API freeze

---

## Contributing

Issues and pull requests are welcome.

1. Fork the repo and create a branch: `feat/short-description`.
2. Run `./gradlew check` (unit tests, lint, API dump check) and `./gradlew :sample:connectedDebugAndroidTest` with a device attached.
3. Keep the hot path allocation-free. PRs touching `LensNode` or `LensTracker` should include before/after numbers (a `:benchmark` module is planned).
4. Any public API change must also be mirrored in the `noop` artifact. Run `./gradlew apiDump` and commit both `api/*.api` files: `apiCheck` fails if they differ from each other or from the code.

---

## License

```
Copyright 2026 Nidhal Belhaj Salem

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
