/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package com.nw.patcher.patcher.runtime

import android.content.Context
import com.nw.patcher.R
import com.nw.patcher.patcher.split.SplitPreparationEvent

internal fun SplitPreparationEvent.toLocalizedString(context: Context): String = when (this) {
    is SplitPreparationEvent.Extracting -> context.getString(R.string.patcher_split_step_extracting)
    is SplitPreparationEvent.Merging -> context.getString(R.string.patcher_split_step_merging, apkName)
    is SplitPreparationEvent.Writing -> context.getString(R.string.patcher_split_step_writing)
    is SplitPreparationEvent.Finalizing -> context.getString(R.string.patcher_split_step_finalizing)
}
