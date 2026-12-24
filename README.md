# PickInFolder

[日本語](README.ja.md)

An Xposed/LSPosed (Vector) module that replaces the Android photo picker
with the system file browser in any app you choose, so you can pick
images by browsing folders instead of scrolling through every photo on
the device.

## Background

The Android photo picker shows recent photos from all folders in a
single list. If you keep your images organized in folders, finding the
right one means scrolling through everything else.

The app decides which picker to open, and Android has no obvious setting
to change it. On some devices even the older method (`GET_CONTENT`),
which used to open the file browser, now opens the photo picker for
images. PickInFolder redirects both.

## What it hooks

For every app in its scope, PickInFolder rewrites these requests as the
app sends them:

| Request from the app | With the module |
|---|---|
| `PICK_IMAGES` (photo picker) | `OPEN_DOCUMENT` (file browser) |
| `GET_CONTENT` for images or videos | `OPEN_DOCUMENT` (file browser) |
| Chooser wrapping one of the above | File browser |
| Same chooser with extra entries, such as a camera | Chooser is kept, its picker entry opens the file browser |
| `GET_CONTENT` for other files, such as PDF | Not changed |

It also adjusts what happens around the selection:

- The browser opens in the folder you last picked from, remembered
  separately for each app.
- The file browser cannot enforce the photo picker's item limit. If you
  pick more than the app allows, only the first ones are passed on, and
  a message tells you so.

Photo lists that an app draws itself are not changed.

## Requirements

- Android 11 or later.
- A rooted device with an Xposed-compatible framework: LSPosed, or a
  fork such as Vector.
- Module support for legacy-style Xposed modules (`xposed_init`,
  `IXposedHookLoadPackage`). LSPosed/Vector support this directly.

Tested on Android 15 (HyperOS, LSPosed 2.2.3) and Android 16 (custom
ROM, Vector 2.2).

## Installation

1. Download the APK from
   [Releases](https://github.com/JunMuraKami/PickInFolder/releases), or
   build it yourself (see **Building** below).
2. Install it: `adb install PickInFolder-1.2.0.apk`.
3. Open your LSPosed/Vector manager app, find **PickInFolder** in the
   module list, and enable it.
4. In the module's scope screen, add the app(s) you want to change. The
   module ships with **no apps in scope by default** — nothing is hooked
   until you add a target here. Adding the system framework has no
   effect.
5. Force-stop the target app so the hook takes effect on its next
   launch.

No rebuild is needed to add or remove target apps — scope is managed
entirely from the manager app's UI.

> **If an app still opens the photo picker** after you force-stop it,
> reboot once and try again. If nothing changes, the app is probably
> using its own photo list, which this module does not replace.

## Building

Requirements:
- JDK 17
- Gradle 8.7
- Android SDK with `platforms/android-34`

```powershell
# Debug build
gradle :module:assembleDebug

# Release build, signed with your own key
gradle :module:assembleRelease "-PsigningFile=<path to keystore.properties>"
```

`keystore.properties` contains `storeFile`, `storePassword` and
`keyAlias`. The key itself must use the same password as the store.

## Project layout

```
module/src/main/java/org/pickinfolder/Hook.java   module logic
module/src/main/assets/xposed_init                entry point class name for the framework
module/src/main/res/values/, values-ja/           module description (English, Japanese)
testapp/                                          test app that opens each kind of picker and logs the result
xposed-stubs/                                     Xposed API stubs (compile-time only)
```

## Disclaimer

This module changes how a hooked app asks you to pick files. Use it only
on your own device, for apps you are authorized to modify the behavior
of. Some apps, such as banking apps and games, detect modification;
hooking them may stop them from working or violate their terms of
service.

## License

MIT — see [LICENSE](LICENSE).
