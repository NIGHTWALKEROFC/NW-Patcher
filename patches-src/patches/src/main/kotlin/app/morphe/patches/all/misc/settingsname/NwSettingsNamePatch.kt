/*
 * NW Patcher: new file, written for NW Patcher (a modified version of Morphe Patches, GPLv3).
 * See the included LICENSE, NOTICE-PATCHES and MODIFICATIONS.md files.
 */

package app.morphe.patches.all.misc.settingsname

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.string
import java.util.logging.Logger

/**
 * Settings entries added by community (external) patch bundles are named "Morphe - <patch name>".
 * Any name that starts with this is replaced.
 */
private const val EXTERNAL_NAME_PREFIX = "Morphe - "

/**
 * The single name shown for every such entry, whatever the external patch is called.
 */
private const val NW_SETTINGS_NAME = "NW Settings - NW Patches"

private val logger = Logger.getLogger("NwSettingsNamePatch")

/**
 * Runs after every other patch of the run (its work is done in the finalize block),
 * so it also sees the names that patches from other bundles added.
 * Each step is best effort: a step that fails is logged and never fails the patching run.
 */
val nwSettingsNamePatch = patch(
    name = "NW settings name",
    description = "Shows the settings entry added by external patches as " +
            "\"$NW_SETTINGS_NAME\" instead of \"Morphe - <patch name>\".",
    // Universal patches (no compatible app list) must be declared with default false, or the
    // patch bundle fails to load. Tick this patch when patching an app.
    default = false,
) {
    finalize {
        // 1. Names written in code.
        runCatching {
            replaceStrings(string(EXTERNAL_NAME_PREFIX, StringComparisonType.STARTS_WITH)) { _, _, _ ->
                NW_SETTINGS_NAME
            }
        }.onFailure { logger.warning("Could not rename names in code: ${it.message}") }

        // 2. Names in string resources.
        runCatching {
            listDecodableFiles("res/values*/strings.xml").forEach { path ->
                runCatching {
                    resourceXmlOrNull(path)?.use { strings ->
                        strings.elements("string").forEach { element ->
                            if (element.text.startsWith(EXTERNAL_NAME_PREFIX)) {
                                element.text = NW_SETTINGS_NAME
                            }
                        }
                    }
                }.onFailure { logger.warning("Could not rename names in $path: ${it.message}") }
            }
        }.onFailure { logger.warning("Could not rename names in string resources: ${it.message}") }

        // 3. Names written directly in preference screens.
        runCatching {
            listDecodableFiles("res/xml/*.xml").forEach { path ->
                runCatching {
                    resourceXmlOrNull(path)?.use { xml ->
                        xml.elements().forEach { element ->
                            element.attributeNames
                                .filter { it.endsWith("title") }
                                .forEach { name ->
                                    val value = element.attribute(name) ?: return@forEach
                                    if (value.startsWith(EXTERNAL_NAME_PREFIX)) {
                                        element.setAttribute(name, NW_SETTINGS_NAME)
                                    }
                                }
                        }
                    }
                }.onFailure { logger.warning("Could not rename names in $path: ${it.message}") }
            }
        }.onFailure { logger.warning("Could not rename names in preference screens: ${it.message}") }
    }
}
