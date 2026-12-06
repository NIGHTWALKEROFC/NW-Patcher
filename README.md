<p align="center"><img src="branding/nw-patcher-logo-1024.png" width="160" alt="NW Patcher"></p>

# NW Patcher

Personal Android patcher with its patches bundled inside the app (no patch downloads).

```
nw-patcher/
  app/              Android app (package com.nw.patcher)
  patcher-core/     patching host used by the app
  patches-src/      the patches + extensions, built into patches.mpp and bundled into the app
  branding/         NW Patcher logo (PNG)
  codemagic.yaml    CI build
  NOTICE            GPLv3 section 7 terms of the original projects (shown inside the app)
  NOTICE-PATCHES    same, for the patches
  MODIFICATIONS.md  what was changed from the originals
```

## Build on Codemagic
1. Push this repo to GitHub, add it as an app in Codemagic, choose **codemagic.yaml**.
2. Environment variables, group `nw_secrets`: `GITHUB_ACTOR` (your GitHub user name) and
   `GITHUB_TOKEN` (classic token with `read:packages`, marked Secure). The build needs it to
   download the patcher library from GitHub Packages.
3. Code signing: the Android keystore named `nightwalker_keystore` is used as it is.
4. Start the build. The APK is in the build artifacts.

The workflow builds `patches-src` into `patches.mpp`, copies it to
`app/src/main/assets/patches.mpp`, then builds the app. On first launch the app installs that
file as its default patch source.

## Where to change things
| What | File |
|---|---|
| The 4 links, UPI id | `app/src/main/java/com/nw/patcher/util/Constants.kt` (bottom) |
| Link names | `app/src/main/res/values/strings.xml` (`about_link_*`) |
| App name | `app/src/main/res/values/strings.xml` (`app_name`) |
| Launcher icon | `app/src/main/res/drawable/ic_launcher_foreground*.xml` |
| Package name (`com.nw.patcher`) | `app/build.gradle.kts` (`namespace`, `applicationId`) |
| Links shown inside patched apps | `patches-src/extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java` |

## NW update checker
Tick the patch **NW update checker** when patching an app, then enter the raw link of your pastebin
(`https://pastebin.com/raw/XXXXXXXX`) in its options. Use a different paste for every app. The dialog and
toast start from the launcher activity of the app; to use another activity, enter its full class name in
the option **Activity class**.

## Licence
GPLv3 with the additional section 7 terms in `NOTICE` and `NOTICE-PATCHES`. This is a modified
version of the Morphe Manager and Morphe Patches.
