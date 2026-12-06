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
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import java.util.logging.Logger

private const val LINK_PLACEHOLDER = "https://pastebin.com/raw/ENTER_YOUR_LINK"
private const val ORIGINAL_LINK = "https://pastebin.com/raw/i2bUXmhz"
private const val EXTENSION_CLASS = "Lcom/updatechecker/UpdateChecker;"
private const val HOOK_SMALI = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->showDialog(Landroid/app/Activity;)V"

private val logger = Logger.getLogger("NwUpdateCheckerPatch")

val nwUpdateCheckerPatch = patch(
    name = "NW update checker",
    description = "Adds the NW update dialog and credit toast. The update info is read from the " +
            "pastebin raw link entered in the options.",
    default = false,
) {
    val linkOption = stringOption(
        key = "pastebinLink",
        default = LINK_PLACEHOLDER,
        title = "Pastebin raw link",
        description = "Raw link of the paste with the update JSON, for example " +
                "https://pastebin.com/raw/XXXXXXXX. Use a different paste for each app.",
        required = true,
    ) {
        val link = it?.trim().orEmpty()
        link.startsWith("https://") || link.startsWith("http://")
    }

    val activityOption = stringOption(
        key = "activityClass",
        default = "",
        title = "Activity class (optional)",
        description = "Leave empty to use the launcher activity of the app. To use another activity, " +
                "enter its full class name, for example org.telegram.ui.LaunchActivity.",
        required = false,
    ) { true }

    extendWith("extensions/all/updatechecker/updatechecker.mpe")

    execute {
        val link = linkOption.value?.trim().orEmpty()
        if (link.isEmpty() || link == LINK_PLACEHOLDER) {
            throw PatchException(
                "Enter your pastebin raw link in the options of \"NW update checker\", " +
                        "or turn that patch off for this app."
            )
        }

        var activityName = activityOption.value?.trim().orEmpty()
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val appPackage = root.attribute("package").orEmpty()

            if (root.children("uses-permission")
                    .none { it.attribute("android:name") == "android.permission.INTERNET" }
            ) {
                root.appendChild("uses-permission") {
                    setAttribute("android:name", "android.permission.INTERNET")
                }
            }

            if (activityName.isNotEmpty()) return@use

            val application = root.children("application").firstOrNull()
                ?: throw PatchException("The manifest has no application element")

            for (element in application.children) {
                val isAlias = element.tag == "activity-alias"
                if (element.tag != "activity" && !isAlias) continue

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

                activityName = when {
                    name.startsWith(".") -> appPackage + name
                    !name.contains('.') -> "$appPackage.$name"
                    else -> name
                }
                break
            }
        }

        if (activityName.isEmpty()) throw PatchException("Could not find the launcher activity of this app")
        val activityType = "L" + activityName.replace('.', '/') + ";"

        var linkSet = false
        runCatching {
            mutableClassDefBy(EXTENSION_CLASS).staticFields.firstOrNull { it.name == "URL" }?.let {
                it.setInitialValue(MutableStringEncodedValue(ImmutableStringEncodedValue(link)))
                linkSet = true
            }
        }.onFailure { logger.warning("Could not set the link on the URL field: ${it.message}") }

        runCatching {
            replaceStrings(string(ORIGINAL_LINK, StringComparisonType.EQUALS) to link)
        }.onFailure { logger.warning("Could not replace the link in code: ${it.message}") }

        if (!linkSet) logger.warning("The URL field of the update checker was not found.")

        val activity = mutableClassDefBy(activityType)
        val onCreate = activity.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
        }

        if (onCreate == null) {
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
                ?: throw PatchException("onCreate of $activityName has no code")
            val returns = instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            if (returns.isEmpty()) throw PatchException("onCreate of $activityName has no return")
            for (index in returns.sortedDescending()) {
                onCreate.addInstruction(index, HOOK_SMALI)
            }
        }
    }
}
