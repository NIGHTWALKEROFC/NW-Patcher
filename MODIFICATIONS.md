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
- Licence notices and credits (Licenses screen, NOTICE files, source headers) are kept.
