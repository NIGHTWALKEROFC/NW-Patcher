/*
 * NW Patcher: new file, written for NW Patcher (a modified version of Morphe Patches, GPLv3).
 * See the included LICENSE, NOTICE-PATCHES and MODIFICATIONS.md files.
 */

package app.morphe.patches.all.misc.updatechecker

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import java.util.logging.Logger

/** Shown until a real link is entered. */
private const val LINK_PLACEHOLDER = "https://pastebin.com/raw/ENTER_YOUR_LINK"

private const val EXTENSION_CLASS = "Lcom/updatechecker/UpdateChecker;"

/**
 * The link that is inside the precompiled UpdateChecker dex. It is replaced by the link
 * that is entered before patching.
 */
private const val ORIGINAL_LINK = "https://pastebin.com/raw/i2bUXmhz"

private const val HOOK_SMALI = "invoke-static { p0 }, $EXTENSION_CLASS->showDialog(Landroid/app/Activity;)V"

private val logger = Logger.getLogger("NwUpdateCheckerPatch")

/**
 * Adds the NW update dialog and credit toast to any app.
 * The pastebin raw link (the JSON with the update info) is asked before patching, so every app
 * can have its own link. The dialog and toast are started from onCreate of the launcher activity
 * of the app, which is read from the AndroidManifest, so no app specific class names are needed.
 */
val nwUpdateCheckerPatch = patch(
    name = "NW update checker",
    description = "Adds the NW update dialog and credit toast. The update info is read from the " +
            "pastebin raw link entered here (https://pastebin.com/raw/XXXXXXXX).",
    // Universal patches (no compatible app list) must be declared with default false, or the
    // patch bundle fails to load. Tick this patch when patching an app.
    default = false,
) {
    // A required option must have a default: the patcher throws when the value of a required
    // option without a default is read, which would stop the whole bundle from loading.
    val linkOption = stringOption(
        key = "pastebinLink",
        default = LINK_PLACEHOLDER,
        title = "Pastebin raw link",
        description = "The raw link of the paste with the update JSON, for example " +
                "https://pastebin.com/raw/XXXXXXXX. Use a different paste for each app. " +
                "Patching stops with an error while this is still the placeholder.",
        required = true,
    ) {
        val link = it?.trim().orEmpty()
        link.startsWith("https://") || link.startsWith("http://")
    }

    extendWith("extensions/all/updatechecker/updatechecker.mpe")

    execute {
        val link = linkOption.value?.trim().orEmpty()
        if (link.isEmpty() || link == LINK_PLACEHOLDER) {
            throw PatchException(
                "Enter your pastebin raw link in the options of \"NW update checker\", " +
                        "or turn that patch off for this app."
            )
        }

        // 1. Find the launcher activity in the manifest and make sure the app may use the internet.
        var launcherActivity: String? = null
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val appPackage = root.attribute("package").orEmpty()

            val hasInternet = root.children("uses-permission")
                .any { it.attribute("android:name") == "android.permission.INTERNET" }
            if (!hasInternet) {
                root.appendChild("uses-permission") {
                    setAttribute("android:name", "android.permission.INTERNET")
                }
            }

            val application = root.children("application").firstOrNull()
                ?: throw PatchException("The manifest has no application element")

            for (element in application.children) {
                val isActivity = element.tag == "activity"
                val isAlias = element.tag == "activity-alias"
                if (!isActivity && !isAlias) continue

                val isLauncher = element.children("intent-filter").any { filter ->
                    filter.children("action").any {
                        it.attribute("android:name") == "android.intent.action.MAIN"
                    } && filter.children("category").any {
                        it.attribute("android:name") == "android.intent.category.LAUNCHER"
                    }
                }
                if (!isLauncher) continue

                val name = (if (isAlias) element.attribute("android:targetActivity") else null)
                    ?: element.attribute("android:name")
                    ?: continue

                launcherActivity = when {
                    name.startsWith(".") -> appPackage + name
                    !name.contains('.') -> "$appPackage.$name"
                    else -> name
                }
                break
            }
        }

        val launcherName = launcherActivity
            ?: throw PatchException("Could not find the launcher activity of this app")
        val launcherType = "L" + launcherName.replace('.', '/') + ";"

        // 2. Put the link of this app into the extension.
        var linkSet = false
        runCatching {
            mutableClassDefBy(EXTENSION_CLASS).staticFields
                .firstOrNull { it.name == "URL" }
                ?.let {
                    it.setInitialValue(MutableStringEncodedValue(ImmutableStringEncodedValue(link)))
                    linkSet = true
                }
        }.onFailure { logger.warning("Could not set the link on the URL field: ${it.message}") }

        // In case the dex reads the link with a const-string instead of the field.
        runCatching {
            replaceStrings(string(ORIGINAL_LINK, StringComparisonType.EQUALS) to link)
        }.onFailure { logger.warning("Could not replace the link in code: ${it.message}") }

        if (!linkSet) {
            logger.warning("The URL field of the update checker was not found, the replaced string is used.")
        }

        // 3. Call the extension from onCreate of the launcher activity, after the super call.
        val activity = mutableClassDefBy(launcherType)
        val onCreate = activity.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
        }

        if (onCreate == null) {
            // The activity inherits onCreate: add one that calls super and then the extension.
            activity.addMethod(
                name = "onCreate",
                accessFlags = listOf(AccessFlags.PROTECTED),
                returnType = "V",
                parameters = listOf("Landroid/os/Bundle;"),
                smali = """
                    invoke-super { p0, p1 }, ${activity.superclass}->onCreate(Landroid/os/Bundle;)V
                    $HOOK_SMALI
                    return-void
                """.trimIndent()
            )
        } else {
            val instructions = onCreate.implementation?.instructions
                ?: throw PatchException("onCreate of $launcherName has no code")
            val superCallIndex = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_SUPER &&
                        ((it as ReferenceInstruction).reference as? MethodReference)?.name == "onCreate"
            }
            if (superCallIndex < 0) {
                throw PatchException("onCreate of $launcherName does not call super.onCreate")
            }
            onCreate.addInstruction(superCallIndex + 1, HOOK_SMALI)
        }

        logger.info("Update checker added to $launcherName")
    }
}
