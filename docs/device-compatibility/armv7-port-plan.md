# ARMv7 port plan — Galaxy J7 Prime 2

This is an engineering checklist, not a claim that the device can run DroidDeck or Steam games.

## Gate 0 — confirm the actual device environment

Before changing ABI settings, collect from the target phone:
- Android-reported supported ABIs (not just the CPU's capabilities).
- Vulkan instance/device availability and API version.
- GPU vendor, renderer, and driver version.
- Available RAM and free internal storage.

A 32-bit Android userspace cannot load ARM64 Android shared libraries, even if the underlying CPU has 64-bit hardware support.

## Gate 1 — Android application and native libraries

- Add an ARMv7 build variant only after every required JNI library has an ARMv7 build.
- Audit every System.loadLibrary call and every packaged .so for ABI coverage.
- Build all CMake targets for armeabi-v7a; fix architecture-specific assembly and compiler flags.
- Build or remove optional VITURE/UVC/NPU components per ABI. Optional does not mean safe to package with a missing dependency.
- Check all third-party AAR/JNI dependencies for ARMv7 support.
- Run Android unit tests and install/launch smoke tests on a real ARMv7 device.

## Gate 2 — Linux runtime and translation stack

- Replace the current AArch64-only Linux guest/preload build with a complete, reproducible ARMv7 host-side build where supported.
- Verify the required guest userspace, loader, libc, preload libraries, and helper executables have matching architectures.
- Verify the x86/x86-64 translation layer supports the proposed ARMv7 host. Do not assume that an ARM64 FEX build can run on a 32-bit process.
- Rebuild and test the complete runtime; changing Gradle ABI filters alone is not a port.

## Gate 3 — graphics and game compatibility

- Check whether the phone's Vulkan driver exposes the required Vulkan version and extensions.
- Validate the actual Mali-T830 driver path; do not bypass the manifest feature declaration simply to force installation.
- Test compositor startup, rendering, input, audio, and one harmless non-game runtime smoke test before attempting any game.
- Treat frame generation, XR, NPU, and vendor-specific acceleration as separately gated features.

## Acceptance criteria

An ARMv7 build is not considered ready until:
1. CI produces an APK whose native libraries are all ARMv7-compatible.
2. The APK installs and launches on the target phone.
3. The Linux runtime and translation layer start without missing-library or wrong-ELF errors.
4. Graphics, input, and audio pass on the actual Mali-T830 device.
5. A supported game launches and remains playable in a sustained device test.

## Current assessment

The repository currently declares arm64-v8a only, the inspected native Linux build path uses AArch64, and the phone's Mali-T830 is outside the project's recommended GPU class. The gates above are substantial porting work. No ARMv7 APK or playable-game result is claimed.
