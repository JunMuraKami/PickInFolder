# PickInFolder

**English** | [日本語](README.ja.md)

An LSPosed module that replaces the Android photo picker with a folder browser in the apps you select.

## Background

The Android photo picker shows recent photos from all folders in a single list. If you keep your images organized in folders, finding the right one means scrolling through everything else.

The app decides which picker to open, and Android has no obvious setting to change it. On some devices even the older method (`GET_CONTENT`), which used to open the file browser, now opens the photo picker for images.

PickInFolder redirects both to the system file browser, so you can go straight to the folder you want.

## Requirements

- Android 11 or later
- Root with LSPosed, or a compatible framework such as Vector

Tested on Android 15 (HyperOS, LSPosed 2.2.3) and Android 16 (custom ROM, Vector 2.2).

## Usage

1. Install the APK from [Releases](https://github.com/JunMuraKami/PickInFolder/releases) and enable **PickInFolder** in LSPosed.
2. Tick the apps you want to change. Ticking the system framework has no effect.
3. Force stop those apps and open them again.

## What it does

- `PICK_IMAGES`, and `GET_CONTENT` for images and videos, open the system file browser (`OPEN_DOCUMENT`) instead.
- The browser opens in the folder you last picked from, remembered separately for each app.
- If you pick more items than the app allows, only the first ones are passed on, and a message tells you so.

## Limitations

- Photo lists that an app draws itself are not changed.
- Avoid enabling it for apps that detect modification, such as banking apps and games.

## Build

Requires JDK 17, Gradle 8.7 and the Android SDK (platform 34).

```
gradle :module:assembleDebug
```

`testapp` is a small app that opens each kind of picker and logs the result.
`xposed-stubs` contains compile-only declarations of the Xposed API and is not packaged in the APK.

## License

[MIT](LICENSE)
