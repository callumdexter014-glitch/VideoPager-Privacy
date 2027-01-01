# VIDEO PAGER PRIVACY

A small, native Android app for recording your personal video-call availability preference. It includes a black-and-green interface, a shield/video-camera logo, English/Turkish/French/Portuguese localization, automatic device-language selection, and on-device preference storage.

## WhatsApp integration and limitations

This app does **not** control WhatsApp. Android does not provide ordinary apps with a supported way to intercept or change a personal WhatsApp user's call availability. The switch is only a local reminder; it cannot block, permit, or intercept WhatsApp calls. Meta's [WhatsApp Business Calling API](https://developers.facebook.com/docs/whatsapp/cloud-api/calling/) is for eligible business integrations and does not expose consumer call-availability control to this app.

No WhatsApp account, contacts, or call data is accessed. The app requests no special permissions and stores its two preferences only on the device.

## Build an APK in GitHub Actions

Push this project to a GitHub repository, then open **Actions → Build Android APK**. The workflow builds `app-debug.apk` and uploads it as the `video-pager-privacy-debug-apk` artifact. Download the artifact on your phone, extract the APK, and install it; Android may ask you to allow installs from that download source.

The build uses Java 17, Gradle 8.9, Android Gradle Plugin 8.7.3, and Android SDK 35. To build locally on a computer with Gradle and the Android SDK installed, run:

```sh
gradle :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
