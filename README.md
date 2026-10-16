# Ship Movement Simulator

An Android application that models a vessel slowing down under hydrodynamic resistance. Enter the vessel parameters, observe an animated motion, explore the speed and distance chart, and export the calculation as JSON.

> This project was created as a portfolio project to demonstrate Android development with Kotlin and numerical modelling.

## Features

- Calculates travel time and distance while a vessel slows to a target velocity.
- Visualizes speed and distance on an interactive dual-axis chart.
- Animates the vessel and sea waves.
- Supports Russian and English UI.
- Exports a calculation result to a JSON file using the Android storage picker or Downloads.
- Validates input parameters before calculating.

## Engineering highlights

The calculation module uses several numerical techniques:

- fourth-order Runge-Kutta integration for velocity samples;
- least-squares polynomial approximation;
- a secant-based search for the target velocity time;
- Simpson's rule for the travelled-distance integral.

## Stack

- Kotlin
- Android SDK (min SDK 26, target SDK 35)
- AndroidX, Material Components and ConstraintLayout
- MPAndroidChart
- Gson and Storage Access Framework
- JUnit 4

## Screens to add before publishing

Add three phone screenshots to `docs/images/` and replace this section with image links:

1. Parameter entry screen with the vessel animation.
2. Calculation result with the chart visible.
3. JSON export dialog or a sample exported file.

This makes the repository much easier to evaluate at a glance.

## Run locally

1. Open the project in Android Studio.
2. Select an emulator or device running Android 8.0 (API 26) or newer.
3. Run the `app` configuration.

## Example parameters

| Parameter | Example |
| --- | ---: |
| Displacement | 1,000 t |
| Initial velocity | 20 m/s |
| Target velocity | 10 m/s |
| Resistance coefficient | 100,000 |

## Repository checklist

Before making the repository public, add screenshots, set a short GitHub description such as `Android vessel deceleration simulator built with Kotlin`, and pin the repository on your profile.

## License

Distributed under the [MIT License](LICENSE).
