# Firmo - Sign PDF

[](https://play.google.com/store/apps/details?id=com.marcosanz.firmo)
[](https://TU-WEB)
[](LICENSE)

Firmo is a minimalist, open-source app to draw your signature, place it on any PDF document and save the signed copy directly on your device.

It's built with **Compose Multiplatform** and runs on **Android, iOS and Desktop**.

<p align="center">
  <img height="600" alt="Creating a new signature" src="https://github.com/user-attachments/assets/4f0eb72c-107d-4e6e-b40c-eb46ec43eacc" />
  <img height="600" alt="Signing a document" src="https://github.com/user-attachments/assets/78f136f9-3eef-4e62-8343-484393473d4a" />
</p>

## Features

- ✍️ Draw your signature with your finger and save it for later
- 📄 Open any PDF and place your signature wherever you want
- 💾 Save or share the signed copy
- 🔒 100% offline: no accounts, no ads, no tracking. Your documents never leave your device

## How to run

- **Android:** `./gradlew :androidApp:assembleDebug` or the `androidApp` run configuration in Android Studio.
- **Desktop:** `./gradlew :desktopApp:run`
- **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run it on a simulator. To use a physical device, set your `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.
- **Common tests:** `./gradlew :shared:jvmTest`

## Privacy

Firmo doesn't collect or share any data. See the [privacy policy](https://firmo.marcosanz.workers.dev/en/privacy/).

## License

Released under the [MIT License](LICENSE).
