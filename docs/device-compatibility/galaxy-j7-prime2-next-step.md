# Galaxy J7 Prime 2 — practical next-step decision

## Verified client device

The real device report confirms Android 9 (API 28), 32-bit `armeabi-v7a` userspace, no reported 64-bit ABI, ARM Mali-T830 GPU, and OpenGL ES 3.2. The current DroidDeck application/runtime is not a viable direct on-device game execution target for this device because the project relies on ARM64 native/runtime components.

## Separate the two execution models

### 1. Run games on the phone

This would require a complete ARMv7 port of the Android app, all JNI dependencies, Linux guest/preload binaries, and the x86 translation/runtime stack, plus graphics compatibility testing. The current repository does not provide that stack for ARMv7. Do not create an APK by changing only Gradle ABI filters or by relabeling ARM64 libraries.

**Status: not a realistic supported path for this phone.**

### 2. Stream games from a separate host

A streaming client can decode video and send controller/touch input while the game runs on a separate computer/server. This avoids running the game engine and translation stack on the phone.

- Steam Link's official Android support page says Android 5.0+ and explicitly requires a computer running Steam. It is a client, not a free cloud gaming host.
- Moonlight Android is an open-source client for GameStream/Sunshine. Its setup documentation likewise requires a PC/server host and a suitable network connection.
- Therefore, neither client by itself supplies a free cloud computer, installs a user's PC games in the cloud, or guarantees access to every store library.

**Status: technically plausible as a streaming client on Android 9, but only when a compatible host that the user is authorized to use is available.** Actual video decoding smoothness and input latency still need testing on the SM-G611F.

## Cloud-host requirement

A cloud-streaming design needs a real host with:
1. A supported operating system and GPU/encoder capable of running the selected games.
2. A persistent or user-startable session with sufficient compute resources.
3. A supported way to install and launch games from the user's own accounts and licenses.
4. Network reachability and a streaming protocol compatible with the Android client.
5. Clear pricing and usage limits.

A free tier or a free account does not imply unlimited, always-on gaming compute. No cloud provider is assumed or promised by this repository.

## Next engineering gate

Before adding a streaming interface to this fork, identify the actual host source. If there is no host, adding a client UI would not make games playable and would repeat the previous empty-library problem. If a host exists, prototype the stream connection and test H.264 decoding, touch/gamepad input, audio, reconnect, and latency on the real phone.

## Current conclusion

Do not continue a fake ARMv7 DroidDeck game APK. Keep the compatibility findings, and only build a streaming front end after a real authorized host is available.