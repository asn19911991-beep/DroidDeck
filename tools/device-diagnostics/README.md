# DroidDeck Device Check

This is a separate, lightweight Android diagnostic APK. It does not modify or replace the DroidDeck app.

## What it reports

- Android model and API level
- Runtime-supported, 32-bit, and 64-bit ABIs
- Android package-manager Vulkan feature declarations
- EGL initialization and the active OpenGL vendor, renderer, version, and extension string (queried using a temporary ES 2.0 context)
- Low-RAM flag and current memory availability
- App data volume free/total storage

The Vulkan values are Android feature declarations, not a complete Vulkan driver conformance test. The OpenGL runtime probe reports the renderer exposed by the installed Android graphics driver; it does not certify Vulkan support or DroidDeck compatibility.

## Build

From this directory, with JDK 17, Android SDK, and Gradle 8.10.2 or newer:

```sh
gradle --no-daemon assembleDebug
```

The debug APK is written to:

`app/build/outputs/apk/debug/app-debug.apk`

The repository workflow `.github/workflows/device-diagnostics.yml` builds and uploads this APK as the `DroidDeck-Device-Check-APK` artifact when manually dispatched or when relevant files change in a pull request.

## Important limitation

This APK only collects device information. It does not make DroidDeck ARMv7-compatible and cannot make this phone run Steam games. Use its report to verify the phone's actual ABI and graphics driver before deciding whether any further compatibility work is technically viable.
