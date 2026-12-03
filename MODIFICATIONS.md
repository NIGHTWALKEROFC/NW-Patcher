# Modifications

NW Patcher is a modified version of Morphe Manager and Morphe Patches
(https://github.com/MorpheApp). It is not the original and not endorsed by its authors.

Manager (`app/`, `patcher-core/`):
- Package/app id renamed to `com.nw.patcher`; app renamed to NW Patcher.
- Morphe logo and wordmark artwork replaced with original NW artwork.
- The default patch source is the bundle shipped inside the APK; no patch or update downloads.
- Firebase/FCM, update checks, the contributors/supporters lists and translations removed.
- About screen links replaced; UPI donate button added.
- A patch run requires a chosen app logo.
- Signing reads the Codemagic keystore variables.

Patches (`patches-src/`):
- Bundle metadata renamed to NW Patches.
- All Morphe-branded artwork (launcher icons, header, settings icons, startup animation) replaced
  with original NW artwork.
- Visible names and descriptions changed from Morphe to NW.
- The About page of patched apps shows fixed NW links and makes no network request.
- Licence notices and credits (Licenses screen, NOTICE files, source headers) are kept.
