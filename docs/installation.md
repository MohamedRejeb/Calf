# Installation

[![Maven Central](https://img.shields.io/maven-central/v/com.mohamedrejeb.calf/calf-ui)](https://search.maven.org/search?q=g:%22com.mohamedrejeb.calf%22%20AND%20a:%calf-ui%22)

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

Add the following dependencies to your module `build.gradle.kts` file:

```kotlin
// For Adaptive UI components
api("com.mohamedrejeb.calf:calf-ui:{{ calf_version }}")

// For Adaptive Navigation (Navigation 3 with native iOS stacks and tabs)
implementation("com.mohamedrejeb.calf:calf-navigation:{{ calf_version }}")

// For WebView
implementation("com.mohamedrejeb.calf:calf-webview:{{ calf_version }}")

// For FilePicker
implementation("com.mohamedrejeb.calf:calf-file-picker:{{ calf_version }}")

// For Foldables and iPhone Duo (fold state, panes; the Navigation 3 list-detail strategy)
implementation("com.mohamedrejeb.calf:calf-foldable:{{ calf_version }}")
implementation("com.mohamedrejeb.calf:calf-foldable-navigation3:{{ calf_version }}")

// For the camera, the share sheet and files
implementation("com.mohamedrejeb.calf:calf-camera-picker:{{ calf_version }}")
implementation("com.mohamedrejeb.calf:calf-share:{{ calf_version }}")
implementation("com.mohamedrejeb.calf:calf-io:{{ calf_version }}")

// For Cupertino icons on every platform
implementation("com.mohamedrejeb.calf:calf-cupertino-icons:{{ calf_version }}")

// For Permissions (pick only the modules you need — see Permissions docs)
implementation("com.mohamedrejeb.calf:calf-permissions-core:{{ calf_version }}")
implementation("com.mohamedrejeb.calf:calf-permissions-camera:{{ calf_version }}")
// Or use the umbrella module for all permissions:
// implementation("com.mohamedrejeb.calf:calf-permissions:{{ calf_version }}")
```

If you are using `calf-ui` artifact, make sure to export it to binaries:

### Regular Framework
```kotlin
...
kotlin {
    ...
    targets
        .filterIsInstance<KotlinNativeTarget>()
        .filter { it.konanTarget.family == Family.IOS }
        .forEach {
            it.binaries.framework {
                ...
                export("com.mohamedrejeb.calf:calf-ui:{{ calf_version }}")
            }
        }
    ...
}
...
```

### CocoaPods
```kotlin
...
kotlin {
    ...
    cocoapods {
        ...
        framework {
            ...
            export("com.mohamedrejeb.calf:calf-ui:{{ calf_version }}")
        }
    }
    ...
}
...
```

> **Important:** Exporting `calf-ui` to binaries is required to make it work on iOS.

## Snapshots

Add the snapshots repository to your list of repositories in `build.gradle.kts`:

```kotlin
allprojects {
    repositories {
        maven("https://s01.oss.sonatype.org/content/repositories/snapshots")
    }
}
```

Or to your dependency resolution management in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven("https://s01.oss.sonatype.org/content/repositories/snapshots")
    }
}
```

Use the snapshot version:

```kotlin
api("com.mohamedrejeb.calf:calf-ui:{{ calf_version }}-SNAPSHOT")
```

>Note: Snapshots are deployed for each new commit on `main` that passes CI. They can potentially contain breaking changes or may be unstable. Use at your own risk.
