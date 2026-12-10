# Working on MusicGardClient

This guide covers the whole repository. Run commands from the project root with `./gradlew`. The Gradle root project name is still `Auxio`.

## Code layout

- `app/src/main/java/org/oxycblt/auxio/`: UI, settings, and playback. For playback behavior start in `playback/`; for a single screen start in the package for that feature, such as `home/` or `search/`. UI resources live in `app/src/main/res/`.
- `musikr/src/main/java/org/oxycblt/musikr/`: file reading, tag interpretation, library building, and caching. Tests live under `musikr/src/test/java/` mirroring the same package structure.
- `media/` is a standalone Gradle build for Media3 and a Git submodule. `musikr/src/main/cpp/` holds native code and the TagLib build script; `taglib/` itself is also a submodule.

## Setup

1. After cloning, run `git submodule update --init --recursive`. Use the revisions recorded in the repository.
2. Use JetBrains JDK 21 for Gradle. SDK and NDK versions are pinned in the root `build.gradle`; at the time of writing, target SDK is 37 and NDK is `28.2.13676358`. Native builds need Ninja and CMake; when CMake is not on `PATH`, the TagLib script falls back to the `3.22.1` copy in the SDK.
3. Set the real SDK path via `sdk.dir` in the root `local.properties`. For Android Studio sync, write the same value into `media/local.properties` as well; otherwise the FFmpeg module can fail with "SDK location not found" even when the NDK is installed. Both files are local-only.
4. Fetch Gradle plugins and dependencies from `https://maven.myket.ir/`. Do not add per-module repositories; the project uses `FAIL_ON_PROJECT_REPOS`. Connections to the Myket host must be direct. If another host needs a proxy, configure it locally and never write the proxy address or credentials into the repository. In this environment the Myket SDK archive list is at `../sdk-archives.csv`.

## Build and test

For routine tasks, run Android Lint for the affected modules. Sync Gradle only when needed. Do not run a full build or assemble an APK unless requested.

| Goal | Command from the root |
| --- | --- |
| Build the debug APK | `./gradlew :app:assembleDebug` |
| Run the library unit tests | `./gradlew :musikr:testDebugUnitTest` |
| Run a single test related to your change | `./gradlew :musikr:testDebugUnitTest --tests 'org.oxycblt.musikr.tag.interpret.NamingTest'` |
| Check formatting | `./gradlew spotlessCheck` |
| Run Android Lint | `./gradlew :app:lintDebug :musikr:lintDebug` |
| Full build and checks | `./gradlew build` |

When tests are needed, run the one related to your change first. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. If a requested build runs low on memory, try `./gradlew build --max-workers=1`.

## Change conventions

- Per `.github/CONTRIBUTING.md`, write new Android code in Kotlin; the documented exception is a UI component vendored from another project. Dependencies must be compatible with distribution on F-Droid.
- Kotlin formatting uses ktfmt and C++ formatting uses `eclipse-cdt.xml`. Spotless also matches headers against `NOTICE`. After `./gradlew spotlessApply`, review the diff so unrelated formatting changes do not sneak in.
- To intentionally change a submodule, first publish its commit to a reachable remote, then record the submodule pointer in the main project. Do not commit generated directories such as `musikr/src/main/cpp/taglib/pkg/`, build outputs, or local SDK settings.
