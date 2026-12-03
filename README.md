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

## Logo required
A patch run does not start until an app logo is chosen for that app
(Settings, Advanced, Patch options, Custom branding, Icon). The gate is in
`app/src/main/java/com/nw/patcher/ui/viewmodel/PatchFlow.kt`.

## Licence
GPLv3 with the additional section 7 terms in `NOTICE` and `NOTICE-PATCHES`. This is a modified
version of the Morphe Manager and Morphe Patches. It is not an official Morphe release.
