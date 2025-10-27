# List Manager Android App

This repository contains a simple Android application built with Jetpack Compose that lets you create multiple lists and manage the items inside each one.

## Features
- Create as many lists as you need with a floating action button.
- Rename lists inline by editing the title field.
- Add, update, and delete individual items within each list.
- Remove entire lists when they are no longer needed.

All data is kept in memory so you can quickly explore the UI and interaction patterns without needing a backend or database.

## Getting Started
1. Open the project in Android Studio (Giraffe or newer recommended).
2. The Gradle wrapper JAR is generated on demand when you run the build. If it is missing, the `gradlew` scripts automatically
   download it based on the distribution URL defined in `gradle/wrapper/gradle-wrapper.properties`.
3. Run the `app` configuration on an emulator or connected device running Android 7.0 (API 24) or higher.

## Build with Docker
You can build the debug APK without installing the Android SDK locally by using the provided `Dockerfile`:

```bash
docker build -t list-manager-app .
docker run --rm list-manager-app ls /opt/app
```

The built APK is available inside the container at `/opt/app/app-debug.apk`. Copy it out of the container or mount a
volume to retrieve it as needed.

## Continuous Integration
The repository includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`) that automatically builds the
debug APK on every push, pull request, or manual workflow dispatch. Each run uploads the generated APK as a build
artifact so you can download it directly from the workflow results.

## Project Structure
- `app/src/main/java/com/example/listmanager/` – Kotlin sources, including `MainActivity` and the composables that power the UI.
- `app/src/main/res/` – Android resources such as the manifest, themes, icons, and strings.
- Root Gradle files – Configuration for the Android Gradle Plugin, Kotlin, and Compose.

Feel free to extend the screens, hook the state up to a database, or add navigation to tailor the app to your needs.
