<!-- SPDX-FileCopyrightText: 2026 ybblab -->
<!-- SPDX-License-Identifier: Apache-2.0 -->

<div align="center">

<img src="../../design/logo-mark.svg" alt="DD-Remote" width="84" />

# DD-Remote

Use the apps on your Android phone from a computer, tablet, or another phone, or help family live with Remote Assist.<br />
No root required · Leaves your VPN slot free · No server to set up

[Download](https://github.com/ybblab/DD-Remote/releases) · [Website](https://dd-remote.ybblab.com)

[![License](https://img.shields.io/badge/license-Apache--2.0-2563EB?style=flat-square)](../../LICENSE)
![Host](https://img.shields.io/badge/host-Android_13%2B-22A06B?style=flat-square)
![Controller](https://img.shields.io/badge/controller-macOS_%C2%B7_Windows_%C2%B7_Linux_%C2%B7_Android_%C2%B7_iOS-16181D?style=flat-square)

[简体中文](../../README.md) · **English** · [日本語](README.ja.md) · [한국어](README.ko.md) · [Español](README.es.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [हिन्दी](README.hi.md) · [Bahasa Indonesia](README.id.md) · [Português (Brasil)](README.pt-BR.md) · [Русский](README.ru.md)

<br />

<img src="../../assets/images/host-home.zh.png" width="250" alt="Android Host" />&nbsp;&nbsp;&nbsp;&nbsp;<img src="../../assets/images/controller-home.zh.png" width="250" alt="Virtual desktop in the Controller" />

</div>

## Features

- **Remote access with the phone locked.** Apps run on an isolated virtual display while the physical screen stays dark and media audio stays off the phone’s speakers.
- **Remote Assist mode.** Works alongside the virtual display to help family or friends on their real screen, supporting initiation from either side and one-time accountless invitations, with a permission-free Dynamic Island, edge glow, View-only mode, instant pause, and owner-touch priority.
- **No root required.** Choose wireless debugging, network debugging, Shizuku, or root.
- **Only the apps you allow.** Apps you leave unselected are neither streamed nor available for remote input.
- **Direct connections when available.** Connect over the same Wi-Fi network or peer to peer over the internet with WebRTC, with an encrypted relay as a fallback.
- **No server to set up.** Tailscale is built in, so there’s no separate app to install. Your VPN slot stays free, and you don’t need a DD-Remote account.
- **One interface across five platforms.** The Controller uses the same interface on macOS, Windows, Linux, Android, and iOS, with custom device nicknames and a bottom-bar Home shortcut.

## How it works

<p align="center"><img src="../../assets/images/how-it-works.zh.svg" width="880" alt="Input and video paths between the Controller and Android Host" /></p>

<p align="center"><img src="../../assets/images/network-paths.zh.svg" width="880" alt="Three network paths, from same-Wi-Fi and peer-to-peer connections to an encrypted relay" /></p>

The Host runs the engine as Android’s shell user. The engine creates a virtual display, uses hardware video encoding, and injects input. Tailscale helps the devices find each other, and the video stream is encrypted between them. See the [architecture guide](../en/remote.md).

## Security

- To pair, verify the security code, enter the one-time pairing code, and provide the access password.
- Five consecutive incorrect passwords automatically remove the Controller.
- Remote Assist requires fresh on-device approval every time (zero frames beforehand), protects the DD-Remote host app during sessions, strictly isolates physical and virtual video streams, and destroys grants immediately on screen lock or device revocation.
- A persistent notification on the phone lets you disconnect with one tap. Dismissing it stops remote access.
- Remote Control, Remote Assist, and sensitive permission logs are encrypted on the phone and cannot be edited or deleted.

Report vulnerabilities privately as described in [SECURITY.md](../../SECURITY.md).

## Download and install

| Device | Package | Installation |
|---|---|---|
| Host phone · Android 13+ | Host Android APK | Grant access and choose the apps you want to use remotely |
| Android 8+ controller | Controller Android APK | Install the controller APK |
| iPhone or iPad · iOS or iPadOS 16+ | Controller iOS IPA | [Sign, install and renew](../en/ios-install.md) |
| Windows x64 | Controller EXE | Run the per-user installer |
| Mac | Controller Universal DMG | Drag the app to Applications |
| Linux | Controller x86_64 or aarch64 archive | Extract and run `./install.sh` |

Self-signed Windows and macOS packages may trigger system warnings. The Mac app is not notarized by Apple. Update both apps using packages signed by the same signer as your previous installation. See the [changelog](../en/CHANGELOG.md).

## Getting started

1. Download from [Releases](https://github.com/ybblab/DD-Remote/releases). Install `Host` on the phone (Android 13+) and `Controller` on the device you’ll use to control it. New Android APKs require a 64-bit Android system.
2. Follow the [website guide](https://dd-remote.ybblab.com/download/) to grant permissions and pair your devices. On iOS, [self-signing is required](../en/ios-install.md).
3. Tap a device in the Controller to choose **Remote control** or **Remote assist** inline and set custom nicknames, or create a one-time accountless assist invitation directly on the Host phone.
4. After the first password unlock, enable Device authentication to use Face ID, Touch ID, Windows Hello or Android system authentication automatically. Choose **Use access password** to switch back. Linux uses the access password.
5. Manage each pairing in **Settings → Device authentication**. Biometric data stays on the controller. Changing the password or revoking the pairing invalidates the authorization.

## Building from source

```sh
scripts/build-tsnet.sh                                    # Tailscale
host/android/gradlew -p host/android :app:assembleDebug   # Android Host
scripts/build-macos.sh                                    # macOS Controller
```

See the [build guide](../en/build.md) for other platforms and tests.

| Directory | Contents |
| --- | --- |
| `host/android/` | Host app, engine, virtual desktop, and embedded Tailscale |
| `controller/web/` | Control page shared by all Controllers |
| `controller/core/` | Shared Go core |
| `controller/*/` | Platform-specific window shells |
| `design/` | Brand assets and shared styles |

## Contributing

Issues and pull requests are welcome. Read the [contribution guide](../../CONTRIBUTING.md) before getting started. See the [changelog](../en/CHANGELOG.md) for version history.

## License

[Apache-2.0](../../LICENSE) · [Third-party notices](../../NOTICE)

Tailscale is a trademark of Tailscale Inc. This project is unaffiliated with Tailscale Inc.
