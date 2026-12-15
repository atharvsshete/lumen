# 🖤 Signal Patches

Unofficial third-party patches for **Signal Android** (`org.thoughtcrime.securesms`), built for use with [Morphe](https://github.com/MorpheApp).

> [!IMPORTANT]
> **Disclaimer:** This is an **unofficial, independent third-party patch repository** for Signal Android. It is **not affiliated with, endorsed by, or sponsored by Signal Messenger, LLC, the Signal Technology Foundation, or the Morphe project**.
>
> - **"Signal"** and the Signal logo are trademarks of Signal Messenger, LLC.
> - **"Morphe"** is referenced solely for descriptive compatibility purposes in accordance with the included [NOTICE](NOTICE).
> - This repository **does not distribute Signal APKs or binaries**; it only contains patch source code and compiled `.mpp` patch bundles.
> - **Do not report issues with patched APKs to Signal Support.** Report patch issues in this repository's issue tracker instead.
> - Patching an APK re-signs it with a different signature. Always create an encrypted Signal local backup before uninstalling the official app to install a patched build.

## ✨ Included Patches

Currently focused on a clean **Pure Black (`#000000`) OLED dark mode**, with a modular package layout (`signal/layout/theme`, `signal/shared`) ready for additional Signal patches in the future.

### Pure Black dark mode

Replaces Signal Android's default dark gray (`#1B1C1F`) surfaces with a true OLED Pure Black palette across **both XML resources and Jetpack Compose (`SignalTheme`)**:

| Surface Role | Signal Default | Pure Black Default |
|---|---|---|
| Background / Surface (`signal_dark_colorBackground`, `signal_dark_colorSurface`, Compose `background`/`surface`) | `#1B1C1F` | `#000000` |
| Elevated Surface 1 (`signal_dark_colorSurface1`, Compose `surfaceContainerLow`) | `#23242A` | `#080808` |
| Elevated Container 2 (`signal_dark_colorSurface2`, Compose `colorSurface2`) | `#272A31` | `#0C0C0E` |
| Surface 3 (`signal_dark_colorSurface3`, Compose `colorSurface3`) | `#2C2F37` | `#101013` |
| Cards / Dialogs / Surface Variant (`signal_dark_colorSurface4`, `signal_dark_colorSurfaceVariant`, Compose `surfaceContainerHighest`/`surfaceVariant`) | `#2E3039` / `#303133` | `#121214` |
| Surface 5 (`signal_dark_colorSurface5`, Compose `colorSurface5`) | `#31343E` | `#161619` |

All primary surface colors are exposed as configurable patch options in Morphe Manager.

## 📲 How to Use

Click the button below, or manually add this repository URL as a patch source in **Morphe Manager**:

`https://github.com/atharvsshete/signal-patches`

<a href="https://morphe.software/add-source?github=atharvsshete/signal-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches List

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/atharvsshete/signal-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Signal**](PATCHES.md#signal-orgthoughtcrimesecuresms) | 1 | — | [`org.thoughtcrime.securesms`](https://play.google.com/store/apps/details?id=org.thoughtcrime.securesms) |
<!-- PATCHES_END -->

## 🛠️ Building Locally

Requires **JDK 21**.

```bash
./gradlew :patches:buildAndroid
```

The compiled `.mpp` patch bundle is written to:

```text
patches/build/libs/patches-<version>.mpp
```

You can also regenerate `patches-list.json` locally with:

```bash
./gradlew :patches:generatePatchesList
```

## 📜 License & Attribution

- This repository is licensed under the **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)**.
- Built on the official [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) and [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher) (GPL-3.0 with Section 7c terms). See [NOTICE](NOTICE) for full GPLv3 Section 7c attribution and naming terms.
- Signal Android ([signalapp/Signal-Android](https://github.com/signalapp/Signal-Android)) is licensed under AGPL-3.0 by Signal Messenger, LLC.
