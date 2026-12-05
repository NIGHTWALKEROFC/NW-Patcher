/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package com.nw.patcher.util

import com.nw.patcher.BuildConfig
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** Log tag of the manager, which a file with logs of its own extends as "Morphe <area>". */
const val LOG_TAG = "NW Patcher"

/** Log tag of a patching run, apart from the rest of the manager. */
const val PATCHER_LOG_TAG = "NW Patching"

// Code hosts a source or a release can live on

const val GITHUB_HOST = "github.com"
const val GITHUB_RAW_HOST = "raw.githubusercontent.com"
const val GITHUB_API_HOST = "api.github.com"
const val GITLAB_HOST = "gitlab.com"
const val CODEBERG_HOST = "codeberg.org"

/** What a source link looks like, shown in a field waiting for one. */
const val REMOTE_URL_PLACEHOLDER = "$GITHUB_HOST/owner/repo"

// Branches a source follows for the stable and prerelease channels
const val BRANCH_STABLE = "main"
const val BRANCH_DEV = "dev"

/** Bundle file a repository-only link resolves to. */
const val DEFAULT_BUNDLE_FILE = "patches-bundle.json"

// Project links

// NW Patcher is a personal build: nothing here points at a server that answers. Requests to the
// ".invalid" host (reserved by RFC 2606) fail at once and the app carries on offline.
const val MORPHE_GITHUB_ORG = "NIGHTWALKEROFC"
const val MORPHE_GITHUB_URL = "https://$GITHUB_HOST/$MORPHE_GITHUB_ORG"
const val MANAGER_REPO_URL = "$MORPHE_GITHUB_URL/NW-Patcher"
const val SOURCE_REPO_URL = "$MORPHE_GITHUB_URL/NW-Patcher"

const val SOURCE_NAME = "NW Patches"

/** Key the releases of [SOURCE_REPO_URL] are signed with, see PatchBundleSignature. */
const val SOURCE_SIGNING_KEY = "g8Ys9leTu2yeixojeR35HrNkK6eOSLpA6nNIizRutqI="

private const val MANAGER_RAW_URL = "https://nw-patcher.invalid"

/** Raw GitHub URL for the stable manager release JSON (main branch). */
const val MANAGER_RELEASE_JSON_URL = "$MANAGER_RAW_URL/main/app-release.json"

/** Raw GitHub URL for the pre-release manager release JSON (dev branch). */
const val MANAGER_PRERELEASE_JSON_URL = "$MANAGER_RAW_URL/dev/app-release.json"

/**
 * Controls whether manager updates are fetched directly from JSON files in the repository instead
 * of using the GitHub API.
 */
const val USE_MANAGER_DIRECT_JSON = true

/**
 * Controls whether patches are fetched directly from JSON files in the repository instead of using
 * the Morphe API.
 */
const val USE_PATCHES_DIRECT_JSON = true

// Unused endpoints (see note above)

const val MORPHE_WEBSITE_HOST = "nw-patcher.invalid"
const val MORPHE_WEBSITE_URL = "https://$MORPHE_WEBSITE_HOST"
const val MORPHE_API_URL = "https://api.$MORPHE_WEBSITE_HOST"
const val COMMUNITY_PATCHES_URL = "https://morphe-patches.software"

/** Sent on every request to [MORPHE_API_URL]. */
const val MORPHE_USER_AGENT = "NW-Patcher/${BuildConfig.VERSION_CODE}"

/**
 * Redirects /<package name> to the Play Store icon of the app, for apps with no icon on the
 * device. Found icons say to keep the redirect for 30 days and missing apps for a day.
 */
const val PLAY_STORE_ICON_URL = "https://publicmetadata.co.uk"

/** Website page behind add-source links: ?<host>=owner/repo(&name=...), the host by its [CodeHost.key]. */
const val ADD_SOURCE_PATH = "/add-source"

/** Websites whose add-source links open in this app (patch source sites the user follows). */
val ADD_SOURCE_HOSTS = setOf("morphe.software", "www.morphe.software", "morphe-patches.software")

const val BLOCKED_SOURCES_URL = "$MORPHE_API_URL/v2/blocked-sources"

/** Who works on Morphe and who backs it, see [com.nw.patcher.domain.repository.PeopleRepository]. */
const val PEOPLE_URL = "$MORPHE_API_URL/v2/people"

// Timings

/**
 * Timeout applied to a single uninstall step when running as part of a batch.
 * The system uninstall UI can block indefinitely if the user leaves it open;
 * this keeps the batch making forward progress.
 */
val BATCH_UNINSTALL_TIMEOUT: Duration = 2.minutes

/**
 * Window used to collect package add, remove and replace broadcasts into a single home refresh.
 * A store updating several apps emits them in bursts, and each refresh re-inspects tracked apps.
 */
const val PACKAGE_CHANGE_DEBOUNCE_MS = 400L

// Installers

const val PLAY_STORE_INSTALLER_PACKAGE = "com.android.vending"

const val AOSP_INSTALLER_PACKAGE        = "com.google.android.packageinstaller"
const val AOSP_INSTALLER_PACKAGE_LEGACY = "com.android.packageinstaller"
const val AOSP_INSTALLER_LABEL          = "Package installer"

// Attribution left behind by anything running as the shell user, which is how Shizuku installs
const val SHELL_INSTALLER_PACKAGE = "com.android.shell"

// File types

const val APK_MIMETYPE         = "application/vnd.android.package-archive"
const val JSON_MIMETYPE        = "application/json"
const val BIN_MIMETYPE         = "application/octet-stream"
const val TEXT_MIMETYPE        = "text/plain"
const val MPP_MIMETYPE         = "application/vnd.ms-project"
const val IMAGE_MIMETYPE       = "image/*"
const val APPLICATION_MIMETYPE = "application/*"
const val WILDCARD_MIMETYPE    = "*/*"

const val KEYSTORE_MIMETYPE     = "application/x-pkcs12"
const val JKS_MIMETYPE          = "application/x-java-keystore"
// BKS keystores, no standard MIME
const val BKS_MIMETYPE          = "application/vnd.nwpatcher.keystore"

/** Keystore formats a signing key can be imported from. */
val KEYSTORE_MIME_TYPES = arrayOf(KEYSTORE_MIMETYPE, JKS_MIMETYPE, BKS_MIMETYPE)

/** Extension of a patch bundle file. */
const val MPP_EXTENSION = "mpp"

const val JSON_EXTENSION = "json"

/** File extensions recognized as APK-family archives that NW Patcher can patch. */
val APK_EXTENSIONS = setOf("apk", "apks", "xapk", "apkm")

val APK_FILE_MIME_TYPES = arrayOf(
    BIN_MIMETYPE,
    APK_MIMETYPE,
    // ApkMirror split files of "app-whatever123_apkmirror.com.apk" regularly misclassify
    // the file as an application or something incorrect. Renaming the file and
    // removing "apkmirror.com" from the file name fixes the issue, but that's not something the
    // end user will know or should have to do. Instead, show all files to ensure the user can
    // always select no matter what file naming ApkMirror uses.
    APPLICATION_MIMETYPE,
)

val MPP_FILE_MIME_TYPES = arrayOf(
    BIN_MIMETYPE,
    MPP_MIMETYPE,
    WILDCARD_MIMETYPE
)


// ---------------------------------------------------------------------------------------------
// NW links shown in About. Edit here only.
// ---------------------------------------------------------------------------------------------

const val NW_BLOG_URL = "https://nightwalker0.blogspot.com/?m=1"
const val NW_FLIX_URL = "https://nightwalkerofc.github.io/NWFlix-Website/"
const val NW_INSTAGRAM_PERSONAL_URL = "https://www.instagram.com/rinsh.aannn?dmpr=MTdzaXVodmkybjNpbw=="
const val NW_INSTAGRAM_MAIN_URL = "https://www.instagram.com/mohd.rinshann?bqrl=MWg4YW0xdDM1cGt3Ng=="

/** UPI id for the Donate button. */
const val NW_UPI_ID = "9744250740@fam"
const val NW_UPI_PAYEE_NAME = "NW Patcher"

/** Opens whichever UPI app the device has, the way any "pay" link does. */
const val NW_DONATE_URL = "upi://pay?pa=$NW_UPI_ID&pn=NW%20Patcher&cu=INR"
