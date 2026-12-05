# Modifications

NW Patcher is a modified version of Morphe Manager 2.10.2 and Morphe Patches 2.5.0 (patcher 2.8.2)
(https://github.com/MorpheApp). It is not the original and not endorsed by its authors.

Manager (`app/`, `patcher-core/`):
- Package/app id renamed to `com.nw.patcher`; app renamed to NW Patcher.
- Morphe logo and wordmark artwork replaced with original NW artwork.
- The default patch source is the bundle shipped inside the APK; no patch or update downloads.
- Firebase/FCM, update checks, the contributors/supporters lists and translations removed.
- About screen links replaced; UPI donate button added.
- Expert mode is on by default, so patches are chosen before a run and the logs are shown.
- Saved custom-branding values are never sent to the patch.
- Signing reads the Codemagic keystore variables.

Patches (`patches-src/`):
- Bundle metadata renamed to NW Patches.
- Patched apps get NW names by default and keep their original icon; a "Custom" icon without a custom
  icon file falls back to the original icon instead of failing the run.
- The Morphe glow startup animations (Rive files) are not shipped.
- All Morphe-branded artwork (launcher icons, header, settings icons, startup animation) replaced
  with original NW artwork.
- Visible names and descriptions changed from Morphe to NW.
- The About page of patched apps shows fixed NW links and makes no network request.
- Patched apps use the package names `app.nw.android.youtube` and `app.nw.android.apps.youtube.music`
  (instead of `app.morphe.android.*`); the "Clone app" default suffix is `.nw` instead of `.morphe`
  (Reddit: `com.reddit.frontpage.nw`).
- GmsCore support targets MicroG NW (`app.nw.android.gms`, vendor id `app.nw`) instead of
  MicroG-RE (`app.revanced.android.gms`). The MicroG dialogs say MicroG NW and link to
  https://nightwalker0.blogspot.com/2026/12/microg-nw.html ; the update check reads the
  NIGHTWALKEROFC/MicroG-NW releases.
- New patch "NW settings name": the settings entry that external (community) patches add is shown as
  "NW Settings - NW Patches" instead of "Morphe - <patch name>".
- New patch "NW update checker": adds the NW update dialog and credit toast (precompiled
  `com.updatechecker.UpdateChecker`) to any patched app, started from the launcher activity's onCreate.
  The pastebin raw link with the update JSON is asked before patching.
- PoToken helper package is `app.nw.pot.helper` (PotHelper-NW), the MicroG NW links and the identity strings
  (user agents, export file names, repository links) point to NW / NIGHTWALKEROFC instead of Morphe.
- Licence notices and credits (Licenses screen, NOTICE files, source headers) are kept.
