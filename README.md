<p align="center"><img src="docs/images/Hero.webp" alt="Calf: Compose code, real iOS UI, Material 3 everywhere else. A Compose screen on an iPhone comes apart into its native parts: UINavigationBar, UICalendarView and UITabBar" /></p>

# Calf - Compose Adaptive Look & Feel

Write your UI once in Compose Multiplatform. Calf gives it the native look and feel on every platform: Material 3 on Android, Desktop and Web, Cupertino and Liquid Glass on iOS, real UIKit navigation, and the system APIs an app needs (file picker, camera, share sheet, permissions, WebView).

[![Kotlin](https://img.shields.io/badge/kotlin-2.5.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Compose](https://img.shields.io/badge/compose-1.13.0-blue.svg?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform)
[![MohamedRejeb](https://raw.githubusercontent.com/MohamedRejeb/MohamedRejeb/main/badges/mohamedrejeb.svg)](https://github.com/MohamedRejeb)
[![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-green.svg)](https://opensource.org/licenses/Apache-2.0)
[![Maven Central](https://img.shields.io/maven-central/v/com.mohamedrejeb.calf/calf-ui)](https://search.maven.org/search?q=g:%22com.mohamedrejeb.calf%22%20AND%20a:%calf-ui%22)

<p align="center">
  <img src="docs/images/Showcase-material.png" width="230" alt="The sample's Showcase screen on Android, Material 3" />
  <img src="docs/images/Showcase-ios.png" width="230" alt="The same screen on iOS 18, Cupertino" />
  <img src="docs/images/Showcase-ios-liquid-glass.png" width="230" alt="The same screen on iOS 26, Liquid Glass" />
</p>
<p align="center"><sub>One screen, no platform code: Material 3 on Android · Cupertino on iOS 18 · Liquid Glass on iOS 26</sub></p>

<!-- MEDIA: iPhone Duo closed → open: the sample's home becomes list + detail, the bars move into the vertical strip -->

Calf stands for **C**ompose **A**daptive **L**ook & **F**eel. Read the [documentation](https://mohamedrejeb.github.io/Calf/).

## Why Calf

- **Adaptive components.** Buttons, switches, sliders, pickers, dialogs, sheets, menus, toolbars, top bars and tab bars. One API: Material 3 on Android, Desktop and Web, native UIKit (Cupertino, and Liquid Glass on iOS 26) on iOS.
- **Native navigation.** `calf-navigation` wraps Navigation 3 with a real `UINavigationController`, `UITabBarController` and `UISplitViewController` on iOS: system push and pop, edge swipe-back, large titles, split view. Material 3 adaptive scaffolds everywhere else. Prefer plain Navigation 3? The bar host keeps the iOS bars in place across your own transitions.
- **Foldables and iPhone Duo.** `calf-foldable` reads the posture, the fold and the camera area on Android foldables and on iPhone Duo, and lays out panes around the fold. The navigation containers put their bars in the Duo's vertical strip and align the split view to the fold.
- **Platform APIs.** File picker, image picker with Coil, camera, file saving, share sheet, WebView and runtime permissions, each one a small Compose API over the system implementation.
- **1300+ Cupertino icons** rendered on every platform.

## Quick start

```kotlin
// build.gradle.kts (commonMain)
implementation("com.mohamedrejeb.calf:calf-ui:1.0.0")
```

```kotlin
var enabled by remember { mutableStateOf(true) }

AdaptiveSwitch(checked = enabled, onCheckedChange = { enabled = it })
AdaptiveButton(onClick = { save() }) { Text("Save") }
```

That is a Material 3 switch and button on Android, Desktop and Web, a Cupertino switch and button on iOS, and a Liquid Glass switch and button on iOS 26. See [Installation](https://mohamedrejeb.github.io/Calf/installation/) for the full list of artifacts and the Kotlin / Compose compatibility table.

## Components

Every component is documented with its parameters and platform notes. Each cell links to its page.

| | | | |
|:---:|:---:|:---:|:---:|
| <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-button/"><img src="docs/images/gif/AdaptiveButton-ios-liquid-glass.gif" width="160" alt="Button" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-button/">Button</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-switch/"><img src="docs/images/gif/AdaptiveSwitch-ios-liquid-glass.gif" width="160" alt="Switch" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-switch/">Switch</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-slider/"><img src="docs/images/gif/AdaptiveSlider-ios-liquid-glass.gif" width="160" alt="Slider" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-slider/">Slider</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-toolbar/"><img src="docs/images/gif/AdaptiveToolbar-ios-liquid-glass.gif" width="160" alt="Toolbar" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-toolbar/">Toolbar</a> |
| <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-alert-dialog/"><img src="docs/images/gif/AdaptiveAlertDialog-ios-liquid-glass.gif" width="160" alt="Alert Dialog" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-alert-dialog/">Alert Dialog</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-bottom-sheet/"><img src="docs/images/gif/AdaptiveBottomSheet-ios-liquid-glass.gif" width="160" alt="Bottom Sheet" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-bottom-sheet/">Bottom Sheet</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-drop-down/"><img src="docs/images/gif/AdaptiveDropdownMenu-ios-liquid-glass.gif" width="160" alt="Drop Down Menu" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-drop-down/">Drop Down Menu</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-clickable/"><img src="docs/images/gif/AdaptiveClickable-ios-liquid-glass.gif" width="160" alt="Clickable" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-clickable/">Clickable</a> |
| <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-date-picker/"><img src="docs/images/gif/AdaptiveDatePicker-ios-liquid-glass.gif" width="160" alt="Date Picker" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-date-picker/">Date Picker</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-time-picker/"><img src="docs/images/AdaptiveTimePicker-ios-liquid-glass.png" width="160" alt="Time Picker" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-time-picker/">Time Picker</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-circular-progress-indicator/"><img src="docs/images/AdaptiveCircularProgressIndicator-ios-liquid-glass.png" width="160" alt="Progress Indicator" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-circular-progress-indicator/">Progress Indicator</a> | <a href="https://mohamedrejeb.github.io/Calf/sf-symbols/"><img src="docs/images/CupertinoIcons-ios-liquid-glass.png" width="160" alt="Cupertino Icons" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/sf-symbols/">Cupertino Icons</a> |
| <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-top-bar/"><img src="docs/images/gif/AdaptiveTopAppBar-ios-liquid-glass.gif" width="160" alt="Top Bar" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-top-bar/">Top Bar</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-navigation-bar/"><img src="docs/images/gif/AdaptiveNavigationBar-ios-liquid-glass.gif" width="160" alt="Navigation Bar" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-navigation-bar/">Navigation Bar</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/"><img src="docs/images/AdaptiveScaffold-ios-liquid-glass.png" width="160" alt="Scaffold" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/">Scaffold</a> | <a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-icon-button/"><img src="docs/images/AdaptiveButton-ios-liquid-glass.png" width="160" alt="Icon Button" /></a><br/><a href="https://mohamedrejeb.github.io/Calf/ui/adaptive-icon-button/">Icon Button</a> |

## Navigation

`calf-navigation` is Navigation 3 with native containers. The Compose back stack stays the single source of truth; on iOS each entry is pushed on a `UINavigationController`, tabs are a `UITabBarController` and list-detail is a `UISplitViewController`, so you get the system push and pop, the edge swipe-back, large titles that collapse, and two columns on iPad and on an open iPhone Duo.

| Material 3 | iOS 18 | iOS 26 |
|:---:|:---:|:---:|
| <img src="docs/images/gif/AdaptiveNavigation-material.gif" width="230" alt="Adaptive Navigation on Android" /> | <img src="docs/images/gif/AdaptiveNavigation-ios.gif" width="230" alt="Adaptive Navigation on iOS 18" /> | <img src="docs/images/gif/AdaptiveNavigation-ios-liquid-glass.gif" width="230" alt="Adaptive Navigation on iOS 26" /> |

```kotlin
val backStack = rememberAdaptiveNavBackStack(Home)

AdaptiveNavDisplay(backStack) { key ->
    when (key) {
        is Home -> adaptiveNavEntry(key, title = { Text("Home") }, iosTitle = "Home", largeTitle = true) { padding ->
            HomeScreen(padding, onItemClick = { backStack.add(Detail(it)) })
        }
        is Detail -> adaptiveNavEntry(key, title = { Text("Item") }, iosTitle = "Item", iosBackTitle = "Home") { padding ->
            DetailScreen(key.itemId, padding)
        }
    }
}
```

Keeping plain Navigation 3 for shared elements and custom transitions? The [bar host](https://mohamedrejeb.github.io/Calf/ui/#installing-the-bar-host-ios) keeps your iOS top bar, toolbar and tab bar in place while your screens animate, and `calf-foldable-navigation3` adds a fold-aware two-pane scene strategy. [Which path do I pick?](https://mohamedrejeb.github.io/Calf/navigation/#which-path-do-i-pick)

## Foldables and iPhone Duo

`calf-foldable` exposes the posture (closed, half open, flat), how far the device is open, the fold's position and the area the camera reserves, on Android foldables and on iPhone Duo, with `FoldPanes` to lay content out around the fold: side by side like a book, or above and below like a laptop. The sample's Foldable screen draws every value live.

| Android foldable | iPhone |
|:---:|:---:|
| <img src="docs/images/Foldable-material.png" width="230" alt="The Foldable screen on Android" /> | <img src="docs/images/Foldable-ios-liquid-glass.png" width="230" alt="The Foldable screen on iPhone" /> |

| Book | Open |
| --- | --- |
| ![The sample's Foldable screen on a half-open iPhone Duo: the player on one side of the fold, its tracks on the other, and a cover that bends with the hinge](docs/images/Foldable-duo-book.png) | ![The sample's Foldable screen on an open iPhone Duo: the player and its tracks side by side](docs/images/Foldable-duo-open.png) |

Read [Foldable](https://mohamedrejeb.github.io/Calf/foldable/) for the API and the list-detail strategies.

## Platform APIs

Small Compose APIs over the system implementation. No Flutter-style plugin channel, no platform code in your app.

| File picker | Image picker | Share | File saver |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/AdaptiveFilePicker-ios-liquid-glass-system.png" width="160" alt="The system file picker on iOS" /> | <img src="docs/images/AdaptiveImagePicker-ios-liquid-glass-system.png" width="160" alt="The system photo picker on iOS" /> | <img src="docs/images/Share-ios-liquid-glass-sheet.png" width="160" alt="The share sheet on iOS" /> | <img src="docs/images/FileSaver-ios-liquid-glass-system.png" width="160" alt="The save dialog on iOS" /> |
| [`calf-file-picker`](https://mohamedrejeb.github.io/Calf/filepicker/) | [`calf-file-picker-coil`](https://mohamedrejeb.github.io/Calf/filepicker/) | [`calf-share`](https://mohamedrejeb.github.io/Calf/share/) | [`calf-file-picker`](https://mohamedrejeb.github.io/Calf/filepicker/#file-saver) |

| Permissions | WebView |
|:---:|:---:|
| <img src="docs/images/Permissions-ios-liquid-glass-prompt.png" width="160" alt="The camera permission prompt on iOS" /> | <img src="docs/images/WebView-ios-liquid-glass.png" width="160" alt="WebView on iOS" /> |
| [`calf-permissions`](https://mohamedrejeb.github.io/Calf/permissions/) | [`calf-webview`](https://mohamedrejeb.github.io/Calf/webview/) |

`calf-camera-picker` opens the system camera the same way (Android and iOS; a no-op on Desktop and Web).

```kotlin
val picker = rememberFilePickerLauncher(type = FilePickerFileType.Image) { files ->
    files.firstOrNull()?.let { show(it) }
}
AdaptiveButton(onClick = { picker.launch() }) { Text("Pick a photo") }
```

## Artifacts

| Artifact | Description | Platforms |
|---|---|---|
| **calf-ui** | Adaptive UI components, scaffold and bars, the iOS bar host | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-navigation** | Navigation 3 with native stacks, tabs and split view on iOS | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-foldable** | Fold state, posture, camera area and panes (Android foldables, iPhone Duo) | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-foldable-navigation3** | Fold-aware list-detail scene strategy for plain Navigation 3 | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-file-picker** | System file and image picker | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-file-picker-coil** | Coil fetcher for picked files | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-camera-picker** | Take a photo with the system camera (no-op on Desktop and Web) | Android, iOS |
| **calf-io** | `KmpFile`: read, write and save files across platforms | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-share** | Share text, links and files through the system share sheet | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-webview** | WebView component | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-permissions** | Runtime permissions, one module per permission (`calf-permissions-camera`, `-gallery`, `-location`, `-background-location`, `-bluetooth`, `-contacts`, `-calendar`, `-notifications`, `-wifi`, `-microphone`) | Android, iOS |
| **calf-cupertino-icons** | 1300+ SF Symbols style icons | Android, iOS, Desktop, Web (JS, Wasm) |
| **calf-core** | Shared types used by the other modules | Android, iOS, Desktop, Web (JS, Wasm) |

All artifacts are published under `com.mohamedrejeb.calf` with the same version: [![Maven Central](https://img.shields.io/maven-central/v/com.mohamedrejeb.calf/calf-ui)](https://search.maven.org/search?q=g:%22com.mohamedrejeb.calf%22).

## Compatibility

| Kotlin version | Compose version | Calf version |
|----------------|-----------------|--------------|
| 2.5.0         | 1.13.0          | 1.0.0       |
| 2.4.20         | 1.12.0          | 0.14.0       |
| 2.4.10         | 1.11.1          | 0.13.0       |
| 2.3.20         | 1.10.3          | 0.12.0       |
| 2.3.20         | 1.10.3          | 0.11.0       |
| 2.3.20         | 1.10.3          | 0.10.0       |
| 2.2.21         | 1.9.2           | 0.9.0        |
| 2.1.21         | 1.8.0           | 0.8.0        |
| 2.1.10         | 1.7.3           | 0.7.1        |
| 2.1.0          | 1.7.3           | 0.7.0        |
| 2.0.21         | 1.7.0           | 0.6.1        |
| 2.0.10         | 1.6.11          | 0.5.5        |
| 1.9.22         | 1.6.0           | 0.4.1        |
| 1.9.21         | 1.5.11          | 0.3.1        |
| 1.9.20         | 1.5.10          | 0.2.0        |
| 1.9.0          | 1.5.0           | 0.1.1        |

> **Android:** Calf 1.0.0+ is built on Compose Multiplatform 1.13, which raises Android to `minSdk = 24` and needs `compileSdk` 37.1 (`compileSdk { version = release(37) { minorApiLevel = 1 } }`). Calf 0.14.x is built on Compose Multiplatform 1.12: `compileSdk = 37`, `minSdk = 23`.

> **iOS:** Calf sets no deployment target of its own; your Kotlin framework's `osVersionMin` applies (Kotlin 2.4's default is iOS 15, which is also the lowest target Xcode 27 accepts). iOS 26 components fall back to their Cupertino look on earlier versions, and the iPhone Duo values are read only on iOS 27.1 and later, with a "no fold" answer elsewhere.

## Documentation

- [Installation](https://mohamedrejeb.github.io/Calf/installation/)
- [Adaptive UI](https://mohamedrejeb.github.io/Calf/ui/) and one page per component
- [Adaptive Navigation](https://mohamedrejeb.github.io/Calf/navigation/)
- [Foldable](https://mohamedrejeb.github.io/Calf/foldable/)
- [File Picker](https://mohamedrejeb.github.io/Calf/filepicker/)
- [Content Sharing](https://mohamedrejeb.github.io/Calf/share/)
- [WebView](https://mohamedrejeb.github.io/Calf/webview/)
- [Permissions](https://mohamedrejeb.github.io/Calf/permissions/)
- [SF Symbols & Cupertino Icons](https://mohamedrejeb.github.io/Calf/sf-symbols/)

The sample app in [`sample/`](sample) runs on Android, iOS, Desktop and Web and has a screen for every feature above.

---

<div align="center"><a href="https://github.com/Safouene1/support-palestine-banner/blob/master/Markdown-pages/Support.md"><img src="https://raw.githubusercontent.com/Safouene1/support-palestine-banner/master/banner-project.svg" alt="Support Palestine" style="width: 100%;"></a></div>

## Contribution
If you've found an error in this sample, please file an issue. <br>
Feel free to help out by sending a pull request :heart:.

[Code of Conduct](https://github.com/MohamedRejeb/Calf/blob/main/CODE_OF_CONDUCT.md)

## Find this library useful? :heart:
Support it by joining __[stargazers](https://github.com/MohamedRejeb/Calf/stargazers)__ for this repository. :star: <br>
Also, __[follow me](https://github.com/MohamedRejeb)__ on GitHub for more libraries! 🤩

You can always <a href="https://www.buymeacoffee.com/MohamedRejeb" target="_blank"><img style="display: block; height: 60px;" src="docs/images/bmc-yellow-button.png"></a>

## 🙏 Credits

Special thanks to:
- [compose-cupertino](https://github.com/alexzhirkevich/compose-cupertino)
- [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)

# License
```
Copyright 2023 Mohamed Rejeb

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
