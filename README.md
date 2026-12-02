# ViewportVR

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_512.png" width="128" height="128" alt="ViewportVR" align="right" />

ViewportVR is a TV and VR focused build of [Dioxamine](https://github.com/rhythmcache/Dioxamine). Mirror and control a VR headset such as a Meta Quest, or any Android device, from your Android TV, phone or tablet, with a D-pad and remote friendly interface. It keeps everything Dioxamine can do: run ADB, Scrcpy, and Fastboot directly from Android, connect another device via [USB OTG](https://en.wikipedia.org/wiki/USB_On-The-Go) or [Wireless ADB (Wi-Fi)](https://rhythmcache.github.io/Dioxamine/book/user-guide/connecting-devices.html), mirror screens with full touch control, flash partitions, sideload, unlock bootloaders, manage files and apps, or run custom plugins. No PC or root required.

> **Credits:** ViewportVR is based on **[Dioxamine](https://github.com/rhythmcache/Dioxamine) by [rhythmcache](https://github.com/rhythmcache)**. The ADB, Scrcpy, Fastboot, file and package management, and plugin features all come from Dioxamine. ViewportVR adds the TV, VR and headset features on top. If you find it useful, please [support the original developer](#support).

## The two apps

| App | Install on | What it does |
|---|---|---|
| **ViewportVR** (`ViewportVR-TV-v<version>.apk`) | Your Android TV, phone or tablet | Connects to the headset over ADB, mirrors and controls it, and manages it |
| **ViewportVR Beacon** (`ViewportVR-Beacon-v<version>.apk`) | The VR headset | Keeps Wireless debugging switched on at boot and whenever Wi-Fi or the screen comes back, so ViewportVR can always reconnect |

You normally don't need to download Beacon yourself. ViewportVR carries a copy of it: connect to the headset, open **ADB tools → Install ViewportVR Beacon**, and it installs, grants its permission and opens it in one tap. It also tells you when the headset's copy is out of date. Both APKs are attached to each [release](https://github.com/TerminateNow/DioxamineVR/releases).

## What ViewportVR adds

- **TV & D-pad:** left side rail navigation, focus rings, press-to-edit text fields, D-pad friendly controls throughout, and hide/show sections
- **Scrcpy for the big screen:** fullscreen playback, a remote-friendly player overlay with device volume and stream stats, presets (including Meta Quest 3), auto-start mirroring on connect, audio buffer, angle and crop options
- **Meta Quest settings:** proximity sensor and Guardian toggles, re-applied automatically after every connect
- **Reconnecting by itself:** favorite IP with auto-connect on launch, auto-reconnect to known Wireless debugging devices on their new port, and an option to enable Wireless debugging on boot

<table align="center">
  <tr>
    <th align="center">ADB Tools</th>
    <th align="center">Process Telemetry</th>
    <th align="center">Screen Mirroring</th>
    <th align="center">Fastboot Flasher</th>
    <th align="center">App Settings</th>
  </tr>
  <tr>
    <td align="center"><img src="assets/screenshots/adb_management.jpg" width="180" alt="ADB Management" /></td>
    <td align="center"><img src="assets/screenshots/process_manager.jpg" width="180" alt="Process Telemetry" /></td>
    <td align="center"><img src="assets/screenshots/scrcpy_mirroring.jpg" width="180" alt="Screen Mirroring" /></td>
    <td align="center"><img src="assets/screenshots/fastboot_flashing.jpg" width="180" alt="Fastboot Flashing" /></td>
    <td align="center"><img src="assets/screenshots/settings.jpg" width="180" alt="App Settings" /></td>
  </tr>
</table>

<p align="center"><a href="SCREENSHOTS.md">View full screenshot gallery (all 12 features)</a></p>

From Dioxamine, it focuses on:

- **PC-free control** — full ADB, Fastboot, and Scrcpy client running phone-to-phone
- **Flashing & recovery** — flash images, live-boot recoveries/kernels, and unlock bootloaders over USB OTG
- **Non-intrusiveness** — no root or client app needed on the connected device
- **Extensibility** — build and install custom tools with the HTML/JS plugin engine

## Features

These come from Dioxamine; the links go to the Dioxamine documentation.

### Scrcpy screen mirroring and audio

> Device compatibility notice: Scrcpy video streaming depends on the capabilities of both the host and slave device. Screen mirroring was tested successfully on the developer's device but may not work on every Android device. Devices without compatible hardware video decoding, or unsupported decoder configurations, may fail to start streaming or produce decoding errors. If mirroring fails, try changing the codec, resolution, FPS, or other streaming settings.

- [Real-time display mirroring](https://rhythmcache.github.io/Dioxamine/book/user-guide/scrcpy-mirroring/screen-mirroring.html) with full multi-touch and hardware key control
- Virtual Screen Mirroring (Android 12+)
- [Audio forwarding](https://rhythmcache.github.io/Dioxamine/book/user-guide/scrcpy-mirroring/settings-tuning.html) (Android 11+)
- [Camera streaming](https://rhythmcache.github.io/Dioxamine/book/user-guide/scrcpy-mirroring/camera-streaming.html) (Android 12+ — front and rear cameras, flashlight/torch toggle, high-FPS modes)
- [Mirroring with target screen off](https://rhythmcache.github.io/Dioxamine/book/user-guide/scrcpy-mirroring/screen-mirroring.html) to save battery and reduce heat
- [Touchpad & PC keyboard mode](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/touchpad-keyboard.html) via UHID simulation
- Configurable codecs (H.264, H.265/HEVC, AV1, VP8/VP9), bitrate, resolution, and FPS

### Fastboot flasher and bootloader tools (USB OTG)

- [Flash partition images](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/flashing-images.html) (`boot`, `recovery`, `vendor_boot`, `system`, etc.)
- [Live boot images](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/boot-image.html) (`fastboot boot <image>`) to test custom kernels or recoveries without flashing
- [Unlock & lock bootloader](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/lock-bootloader.html) state directly from your phone
- [Variable inspector](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/variables.html) (`getvar all`, check current slot A/B)
- [Interactive Fastboot shell](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/fastboot-shell.html) for raw commands

### ADB management and diagnostics

- [Process manager](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/process-manager.html) — live CPU & RAM telemetry, process inspector, search filter, Force Stop, and PID termination
- [Miscellaneous tools](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/miscellaneous.html) — DPI & resolution changer, screen orientation, stay awake, demo mode, touch visualization, window animation scale, battery emulation, deep link launcher
- [File manager](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/file-manager.html) — browse target filesystem, upload, download, and manage storage
- [Package manager](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/package-manager.html) — install split APKs, debloat/disable system apps, extract and pull APKs
- [Reboot menu](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/reboot-menu.html) — one-tap reboot to System, Recovery, Bootloader, FastbootD, EDL, or Power Off
- [Sideload & rescue](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/sideload-rescue.html) — flash OTA packages (`.zip`) via `adb sideload` or restore bricked devices
- [Screenshot capture](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/screenshots.html) — high-res screenshots pulled directly from the target frame buffer
- [Interactive ADB shell](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/terminal-shell.html)

### Custom plugin engine

- Run custom modular tools built with HTML5, CSS, and JavaScript inside a sandboxed WebView
- Direct JavaScript Bridge API for ADB shell commands, Fastboot (flash, boot, reboot, variables), file push/pull, port forwarding, native HTTP client, and Material 3 theming
- Fine-grained, user-gated permission system .. plugins declare exactly what they need (`adb.shell`, `fastboot`, etc.) and users approve per-permission, with always-allow/always-deny/session options
- Install third-party `.zip` plugins or build your own in minutes using just HTML/CSS/JS — no Android or Kotlin knowledge required
- Browse and install community plugins directly from the in-app plugin registry, with automatic update checks
- See the [Terminal Plugin](https://github.com/rhythmcache/Terminal) as a working example, or the [Plugin Development Guide](https://rhythmcache.github.io/Dioxamine/book/plugins/overview.html) to get started

**Want your plugin listed in the app?** Submit it to the [plugin registry](https://github.com/Dioxamine-plugins-repo/plugin-submission) . once approved, it shows up for every user under Browse, with automatic update support.


## Prerequisites

- **Host device:** Android 7.0+ (API 24+)
- **Target device:** Android 5.0+ (API 21+)
  - Audio forwarding requires Android 11+ (API 30+)
  - Camera streaming requires Android 12+ (API 31+)
  - Wireless ADB QR pairing requires Android 11+ (API 30+)

Make sure [USB debugging](https://developer.android.com/studio/debug/dev-options#enable) is enabled on the target device.

On Xiaomi/HyperOS/MIUI devices, also enable **USB debugging (Security Settings)** in Developer Options to allow touch control and input injection.

## Documentation

ViewportVR uses the original project's documentation. Full guides and API specs live in the [Dioxamine Book](https://rhythmcache.github.io/Dioxamine/book/), and almost everything there applies to ViewportVR as well.

**User guide**
- [Connecting devices (USB OTG, Wireless ADB, QR pairing)](https://rhythmcache.github.io/Dioxamine/book/user-guide/connecting-devices.html)
- [OEM setup & troubleshooting](https://rhythmcache.github.io/Dioxamine/book/user-guide/oem-setup.html)
- [ADB built-in tools](https://rhythmcache.github.io/Dioxamine/book/user-guide/adb-tools/overview.html)
- [Scrcpy screen mirroring & audio](https://rhythmcache.github.io/Dioxamine/book/user-guide/scrcpy-mirroring/screen-mirroring.html)
- [Fastboot tools](https://rhythmcache.github.io/Dioxamine/book/user-guide/fastboot/getting-started.html)

**Plugin development**
- [Plugin overview & architecture](https://rhythmcache.github.io/Dioxamine/book/plugins/overview.html)
- [Quickstart guide](https://rhythmcache.github.io/Dioxamine/book/plugins/quickstart.html)
- [Manifest specification (`plugin.json`)](https://rhythmcache.github.io/Dioxamine/book/plugins/manifest.html)
- [JavaScript Bridge API reference](https://rhythmcache.github.io/Dioxamine/book/plugins/api-reference.html)

## Build instructions

Clone the repository recursively (to include the embedded `scrcpy` submodule):

```bash
git clone --depth 1 --recurse-submodules https://github.com/TerminateNow/DioxamineVR.git
cd DioxamineVR
export JAVA_HOME=/path/to/java
export ANDROID_NDK_ROOT=/path/to/android/ndk
./gradlew assembleDebug
```

This builds ViewportVR (`app/build/outputs/apk/debug`) and ViewportVR Beacon (`wireless-helper/build/outputs/apk/debug`). Beacon is also bundled inside ViewportVR.

Requirements:
- JDK 17+
- Android SDK (API 37)
- Android NDK (`ANDROID_NDK_HOME` set)

## Contributing

Contributions are welcome. If you'd like to contribute code, report bugs, or help translate ViewportVR into your language, open an issue or pull request. Changes that aren't specific to TV or VR are often a better fit for [Dioxamine](https://github.com/rhythmcache/Dioxamine) itself, so everyone benefits.

### Translations

We want ViewportVR to be accessible in as many languages as possible. The translations below were contributed to Dioxamine.

- [x] English (`en`) — default
- [x] Simplified Chinese (`zh-CN`) — [@riyousa](https://github.com/riyousa)
- [x] Hindi (`hi`) — [@rhythmcache](https://github.com/rhythmcache)
- [x] Russian (`ru`) — [@LorianL98](https://github.com/LorianL98)
- [x] German (`de`) — [@ctrl-mietze](https://github.com/ctrl-mietze)
- [x] Persian (`fa`) — [@MrMR-711](https://github.com/MrMR-711)

![Translation Coverage](badges/coverage.svg)

<!-- Contributors: add your language checkmark below when submitting a translation -->

### How to add a language translation

**1. Fork & clone**

```bash
git clone https://github.com/<your-username>/DioxamineVR.git
cd DioxamineVR
git checkout -b translate-<language>
```

**2. Create the translation file**

1. Create a new folder under `app/src/main/res/`:
   ```bash
   app/src/main/res/values-<locale>/
   ```
   (e.g. `values-es` for Spanish, `values-ru` for Russian, `values-zh-rCN` for Simplified Chinese, `values-pt-rBR` for Brazilian Portuguese)
2. Copy the base strings from [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml) into `app/src/main/res/values-<locale>/strings.xml`.
3. Translate the strings inside `<string name="...">Your Translation</string>`.

   Keep placeholders like `%s`, `%d`, `%1$s`, HTML tags, and XML entities (`&amp;`, `\'`) unchanged.

   AI/LLM translations are fine as a starting point, but review and refine the output manually — LLMs often produce overly formal or literal phrasing. Adapt it so it reads naturally for native speakers.

**3. Register your language in code**

1. In [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml), add a string resource for your language's native name (endonym), marked `translatable="false"`:
   ```xml
   <string name="settings_language_spanish" translatable="false">Español</string>
   ```
2. In [`app/src/main/kotlin/io/github/rhythmcache/dioxamine/settings/SupportedLanguages.kt`](app/src/main/kotlin/io/github/rhythmcache/dioxamine/settings/SupportedLanguages.kt), add an entry to `supportedLanguages`:
   ```kotlin
   LanguageOption(R.string.settings_language_spanish, "es"),
   ```

**4. Add a checkmark and open a PR**

1. Under **Translations** above, add your language:
   ```markdown
   - [x] Spanish (`es`) - [@your-github-username](https://github.com/your-github-username)
   ```
2. Commit, push, and open a pull request:
   ```bash
   git add .
   git commit -m "i18n: add Spanish translation"
   git push origin translate-spanish
   ```

## Backends used by this project

- [rhythmcache/adb-kt](https://github.com/rhythmcache/adb-kt)
- [rhythmcache/fastboot-kt](https://github.com/rhythmcache/fastboot-kt)
- [Genymobile/scrcpy](https://github.com/Genymobile/scrcpy)

## Community

- ViewportVR issues & suggestions: [GitHub Issues](https://github.com/TerminateNow/DioxamineVR/issues)
- Dioxamine (the original app): [GitHub Issues](https://github.com/rhythmcache/Dioxamine/issues) · Telegram channel [t.me/tr1ple_fault](https://t.me/tr1ple_fault)

## Support

ViewportVR exists thanks to [rhythmcache](https://github.com/rhythmcache), the developer of [Dioxamine](https://github.com/rhythmcache/Dioxamine). If you like ViewportVR, please consider supporting the original developer:

- [Buy rhythmcache a coffee](https://www.buymeacoffee.com/triple_fault)
- [Sponsor rhythmcache on GitHub](https://github.com/sponsors/rhythmcache)

## License

ViewportVR is a modified version of Dioxamine and is distributed under the same license. See [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).

    Copyright (C) 2026 rhythmcache

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
