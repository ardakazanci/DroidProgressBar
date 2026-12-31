# Droid Progress Bar for Android Studio and JetBrains IDEs

<p align="center">
  <a href="https://plugins.jetbrains.com/plugin/33446-droid-progress-bar?noRedirect=true">
    <img src="https://img.shields.io/badge/JetBrains_Marketplace-Install-000000?logo=jetbrains" alt="Install from JetBrains Marketplace">
  </a>
  <a href="https://plugins.jetbrains.com/plugin/33446-droid-progress-bar/versions">
    <img src="https://img.shields.io/jetbrains/plugin/v/33446?label=version" alt="Latest version">
  </a>
  <a href="https://plugins.jetbrains.com/plugin/33446-droid-progress-bar">
    <img src="https://img.shields.io/jetbrains/plugin/d/33446" alt="Downloads">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/ardakazanci/DroidProgressBar?color=blue" alt="MIT license">
  </a>
  <a href="https://github.com/sponsors/ardakazanci">
    <img src="https://img.shields.io/badge/Sponsor-EA4AAA?logo=githubsponsors&logoColor=white" alt="Sponsor on GitHub">
  </a>
  <a href="https://buymeacoffee.com/ardakazanci">
    <img src="https://img.shields.io/badge/Buy_Me_a_Coffee-Support-FFDD00?logo=buymeacoffee&logoColor=000000" alt="Support on Buy Me a Coffee">
  </a>
</p>

Droid Progress Bar replaces supported horizontal progress indicators in Android Studio and other IntelliJ-based IDEs with an animated Droid character.

It retains the IDE's existing progress values, text, cancellation controls, and light/dark theme compatibility.

[![An Android robot waves next to the plugin name, above a build progress bar that it walks along](docs/marketplace/droid-progress-bar-preview.png)](https://plugins.jetbrains.com/plugin/33446-droid-progress-bar?noRedirect=true)

## Installation

In your IDE, open **Settings | Plugins | Marketplace**, search for **Droid Progress Bar** and choose **Install**. You can also start from the [JetBrains Marketplace page](https://plugins.jetbrains.com/plugin/33446-droid-progress-bar).

## Features

- Animated determinate and indeterminate progress indicators
- Four characters to choose from, plus Smart Droid, which picks the right move for the task
- Sharp vector drawing at every display scale
- A thin track and fill in your theme's colors that show how far a task has come
- Green, red, and yellow fills that keep test results visible in the test runner
- A setting to turn the Droid off without a restart
- Transparent background in light and dark IDE themes
- Existing progress text and cancellation behavior remain intact

![Known and unknown progress in dark and light themes](docs/marketplace/progress.png)

![Passed, failed, and warning colors in the test runner](docs/marketplace/test-results.png)

## Pick your Droid

Open **Settings | Appearance & Behavior | Droid Progress Bar** and choose a character. The live preview shows it before you apply the change.

To bring back the IDE's own progress bars, clear **Show the Droid on progress bars** on the same page. The change takes effect without a restart.

![Choosing a Droid character in the settings page](docs/marketplace/droid-characters.gif)

| Character | What it does |
|---|---|
| Smart Droid (default) | Walks with the progress and waves when the end is not known yet |
| Walker | Waddles along, swinging its arms |
| Greeter | Waves, winks, and hops |
| Dancer | Sways and throws its arms up |
| Bouncer | Just the head, bouncing |

## Compatibility

- IntelliJ Platform 2024.2 or newer
- Android Studio and IntelliJ-based desktop IDEs that provide `com.intellij.modules.platform`
- JDK 21 for development

The plugin covers `JProgressBar`-based indicators. Vertical, right-to-left, and very thin bars (under 16 px) keep the IDE's own style. Inline spinner icons are not replaced.

## Development

```shell
./gradlew check
./gradlew runIde
./gradlew verifyPlugin
./gradlew buildPlugin
```

The installable ZIP is generated under `build/distributions/`.

## Install from source

1. Run `./gradlew buildPlugin`.
2. Open **Settings | Plugins** in the target IDE.
3. Choose **Install Plugin from Disk** and select the generated ZIP.
4. Restart the IDE when prompted.

## License

The plugin source code is distributed under the [MIT License](LICENSE). See [Third-party notices](THIRD_PARTY_NOTICES.md) for Android robot artwork attribution.

Copyright (c) 2026 Arda Kazancı. The source code is available under the [MIT License](LICENSE). Android robot-derived artwork is covered separately in [Third-party notices](THIRD_PARTY_NOTICES.md).

Android is a trademark of Google LLC.
