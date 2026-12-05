/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4135
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.layout.theme

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.misc.playservice.versionCheckPatch

/**
 * Adds the animations of the Morphe Glow 1 and 2 splash screen styles: the Morphe logo comes into
 * focus out of a glow. Each has a dark and a light theme animation.
 */
internal val glowMorpheAnimationResourcePatch = patch {
    dependsOn(versionCheckPatch)

    execute {
        // NW Patcher: the Morphe glow startup animations are Morphe artwork and are not shipped,
        // so there is nothing to copy.
    }
}
