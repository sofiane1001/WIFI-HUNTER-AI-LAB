# WIFI HUNTER AI LAB

Android application for authorized Wi-Fi laboratory inventory and security education.

## Scope
- Scan and display nearby Wi-Fi networks using Android's public Wi-Fi APIs.
- Show SSID, BSSID, signal level, frequency and advertised security capabilities.
- Identify likely router vendors from BSSID OUI when a local mapping is available.
- Perform password-quality checks locally on text entered by the user. No network authentication attempts, password guessing against access points, deauthentication, or exploitation.
- Export a plain-text laboratory report.

## Requirements
- Android Studio / Android Gradle Plugin 8.9.1
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or later

## Build
Open the project in Android Studio and run the `app` configuration, or use the GitHub Actions workflow to build a debug APK.

Wi-Fi scan results are controlled by Android OS permissions, location settings, device policy, and scan throttling. Grant the requested location permission and enable Location on the device.

## Responsible use
Use only on devices and networks for which you have permission. This application is an inventory and learning tool, not a Wi-Fi intrusion utility.
