# WIFI HUNTER AI LAB

Android application for authorized Wi-Fi inventory and security education.

## Current version: 0.1.0

### Implemented
- Nearby Wi-Fi scan request and display of available scan results.
- SSID, BSSID, signal level, frequency and advertised security capabilities.
- Initial illustrative OUI lookup table. Vendor identification is not authoritative and requires a maintained IEEE OUI database.
- Local password-strength assessment with masked input.
- Offline-only simulated router exercise using a synthetic profile bundled in the app.
- Unit tests for password assessment, OUI lookup and the offline simulator.

### Not implemented yet
- PDF/CSV reporting.
- Full vendor OUI database.
- Enterprise asset inventory and multi-site management.
- Authenticated configuration audit integrations.
- Production APK release and device validation.

## Requirements
- Android Studio
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or later

## Build
The GitHub Actions workflow is configured to run unit tests and create a debug APK artifact. A successful run has not yet been confirmed.

Open the project in Android Studio and sync the Gradle project. On-device Wi-Fi scan results depend on Android permissions, Location settings, device policy and scan throttling. Grant precise location permission and enable Location when prompted.

## Responsible use
Use only on networks and devices for which you have explicit authorization. This application does not attempt authentication, perform password guessing against real access points, deauthenticate clients, or exploit networks. Password experiments are confined to local analysis and a synthetic offline simulator.
