# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- `Modifier.recompositionLens(tag, group, key)` and `TrackRecompositions { }` to track composables.
- `RecompositionLens { }` root with a live heatmap overlay, a draggable floating badge and a sortable
  leaderboard panel with a per-key breakdown for lazy lists.
- `LensConfig`, `HeatThresholds` and `BadgePosition` configuration, including automatic reset on navigation.
- `LensController` for runtime control and `snapshot()` for bug reports.
- `recomposition-lens-noop` artifact with the same public API and empty implementations.
- `recomposition-lens-test` artifact with `RecompositionLensRule` and recomposition budget assertions.
- Sample app with animation, typing and lazy list demos, plus instrumented budget tests.
