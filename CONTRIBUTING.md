# Contributing

Issues and pull requests are welcome.

## Project layout

| Module | Purpose |
|---|---|
| `recomposition-lens` | Real implementation: counting, heatmap overlay, badge, panel. Implementation classes live in the `.internal` package. |
| `recomposition-lens-noop` | Release artifact. Same public API, empty bodies. |
| `recomposition-lens-test` | `RecompositionLensRule` for recomposition budgets in UI tests. |
| `sample` | Demo app and instrumented tests for the whole stack. |

## Before opening a PR

```bash
./gradlew check                                  # unit tests, lint, API checks
./gradlew :sample:connectedDebugAndroidTest      # with a device or emulator attached
```

- **Public API.** Every public declaration lives in `io.droidnest.recompositionlens`
  and must exist in both `recomposition-lens` and `recomposition-lens-noop`. After an API change run
  `./gradlew apiDump` and commit both `api/*.api` files. `apiCheck` fails if a dump is stale or if the
  two artifacts differ.
- **Hot path.** `LensTracker.record` runs on every recomposition of every tracked composable. Keep it
  allocation-free and lock-light.
- **The overlay must not measure itself.** Never apply `recompositionLens` inside the overlay, and read
  per-frame state only in draw or layout lambdas.

## Commits

Conventional commits: `type(scope): subject`, for example `feat(panel): sort by peak rate`.
