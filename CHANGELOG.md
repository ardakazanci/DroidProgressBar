<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Droid Progress Bar Changelog

## [Unreleased]

## [0.3.0] - 2026-12-30

### Added

- A setting that turns the Droid off and brings back the IDE's own progress bars without a restart.

## [0.2.1] - 2026-12-30

### Changed

- Redesigned the plugin icon with the new waving Droid on a progress line.

## [0.2.0] - 2026-12-30

### Added

- Four animated Android robots: Walker, Greeter, Dancer, and Bouncer.
- Smart Droid, the new default, which walks with determinate progress and waves during indeterminate tasks.
- A settings page with animated cards and a live preview for choosing a character.
- A thin track and fill in the theme's colors that show how far a determinate task has come.
- Passed, failed, and warning colors for the fill in the test runner.

### Changed

- Replaced the GIF loader with vector drawing that stays sharp at every display scale.

### Fixed

- Stopped the redundant Swing timer that repainted indeterminate progress bars.
- Vertical and right-to-left progress bars now keep the IDE's own style instead of the basic Swing one.
- Progress bars too thin for the Droid now use the IDE's own style.

## [0.1.0] - 2026-08-09

### Changed

- Replaced the temporary loader with a compact blinking animation based on the classic Bugdroid silhouette.
- Preserved the source aspect ratio when scaling non-square loader animations.
- Replaced the template logo with dedicated light and dark Droid progress icons.
- Added environment-based Marketplace publishing and signing configuration.
- Added MIT licensing, Android robot attribution, and Marketplace vendor metadata.

### Fixed

- Removed the opaque Basic Swing progress track that appeared black in dark IDE themes.
- Kept indeterminate loaders stationary so the GIF animation no longer slides across the track.

### Added

- Bundled an animated Android robot head for horizontal IntelliJ Platform progress bars.
- Determinate and indeterminate movement while retaining platform progress text and behavior.
- Automatic reinstallation after IDE startup, activation, and look-and-feel changes.
- IntelliJ Platform 2024.2+ compatibility baseline.
