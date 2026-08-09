# Droid Progress Bar

<p align="center">
  <img src="src/main/resources/META-INF/pluginIcon.svg" width="96" alt="Droid Progress Bar icon">
</p>

<p align="center">
  <img src="src/main/resources/loader/droid-loader.gif" width="160" alt="Animated Droid progress loader">
</p>

<p align="center">
  <a href="https://plugins.jetbrains.com/plugin/33446-droid-progress-bar?noRedirect=true">
    <img src="https://img.shields.io/badge/JetBrains_Marketplace-Install-000000?logo=jetbrains" alt="Install from JetBrains Marketplace">
  </a>
  <a href="https://buymeacoffee.com/ardakazanci">
    <img src="https://img.shields.io/badge/Buy_Me_a_Coffee-Support-FFDD00?logo=buymeacoffee&logoColor=000000" alt="Support on Buy Me a Coffee">
  </a>
</p>

Droid Progress Bar replaces supported horizontal progress indicators in Android Studio and other IntelliJ-based IDEs with an animated Droid character.

It retains the IDE's existing progress values, text, cancellation controls, and light/dark theme compatibility.

[![Droid Progress Bar preview](docs/marketplace/droid-progress-bar-preview.png)](https://plugins.jetbrains.com/plugin/33446-droid-progress-bar?noRedirect=true)

Copyright (c) 2026 Arda Kazancı. The source code is available under the [MIT License](LICENSE). Android robot-derived artwork is covered separately in [Third-party notices](THIRD_PARTY_NOTICES.md).

## Features

- Animated determinate and indeterminate progress indicators
- Stationary animation during indeterminate tasks
- Transparent background in light and dark IDE themes
- Existing progress text and cancellation behavior remain intact

## Compatibility

- IntelliJ Platform 2024.2 or newer
- Android Studio and IntelliJ-based desktop IDEs that provide `com.intellij.modules.platform`
- JDK 21 for development

The first release covers `JProgressBar`-based indicators. Inline spinner icons are not replaced.

## Development

```shell
./gradlew check
./gradlew runIde
./gradlew verifyPlugin
./gradlew buildPlugin
```

The installable ZIP is generated under `build/distributions/`.

## Local installation

1. Run `./gradlew buildPlugin`.
2. Open **Settings | Plugins** in the target IDE.
3. Choose **Install Plugin from Disk** and select the generated ZIP.
4. Restart the IDE when prompted.

## License

The plugin source code is distributed under the [MIT License](LICENSE). See [Third-party notices](THIRD_PARTY_NOTICES.md) for Android robot artwork attribution.

Android is a trademark of Google LLC.
