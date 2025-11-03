# Happy Graduation Baby - Jetpack Compose Edition

Native Android recreation of the Happy Graduation Baby experience using Kotlin, Jetpack Compose, and Material 3.

## Features
- Splash sequence with fade-in/out animation that routes to the slideshow
- Photo carousel with Accompanist Pager, custom scaling, and celebratory theming
- Congrats celebration screen featuring animated confetti and navigation to retry or try the AR filter
- Filter bridge screen that launches TikTok via intent and surfaces retry/error handling

## Building
The project targets Android Gradle Plugin 8.2.2, Kotlin 1.9.22, and Compose BOM 2024.02.02.

To build locally:
1. Generate the Gradle wrapper if needed (`gradle wrapper --gradle-version 8.5`).
2. Run `./gradlew assembleDebug`.

> Fonts from the original Flutter project are mapped to system serif/sans families. Replace them with the official Crimson Pro and Figtree font files under `app/src/main/res/font` for a pixel-perfect match.
