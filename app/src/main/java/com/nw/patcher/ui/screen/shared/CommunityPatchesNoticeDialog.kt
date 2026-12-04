/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 *
 * Modified for NW Patcher.
 */

package com.nw.patcher.ui.screen.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.nw.patcher.R
import com.nw.patcher.domain.manager.PreferencesManager
import com.nw.patcher.util.AppCoroutineScope
import com.nw.patcher.ui.PatchSourcesBrowserActivity
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * Opens the community patches website, or calls [onNoticeNeeded] for the caller to show
 * [CommunityPatchesNoticeDialog] while the user has not yet agreed to it.
 */
@Composable
fun rememberOpenCommunityPatches(onNoticeNeeded: () -> Unit): () -> Unit {
    val prefs: PreferencesManager = koinInject()
    val acknowledged by prefs.communityNoticeAcknowledged.getAsState()
    val context = LocalContext.current
    val currentOnNoticeNeeded by rememberUpdatedState(onNoticeNeeded)
    return { if (acknowledged) PatchSourcesBrowserActivity.open(context) else currentOnNoticeNeeded() }
}

/**
 * Opens the community patches website, saying first that nothing it lists is reviewed by Morphe.
 * Agreeing to it once is enough, see [rememberOpenCommunityPatches].
 */
@Composable
fun DialogHostScope.CommunityPatchesNoticeDialog(onDismiss: () -> Unit) {
    val prefs: PreferencesManager = koinInject()
    val appScope: AppCoroutineScope = koinInject()
    val context = LocalContext.current
    ConfirmDialog(
        title = stringResource(R.string.sources_dialog_community_notice_title),
        message = stringResource(R.string.sources_dialog_community_notice_message),
        primaryText = stringResource(R.string.open),
        isPrimaryDestructive = false,
        onDismiss = onDismiss,
        onConfirm = {
            // Written where the dialog leaving at once cannot cut it off
            appScope.launch { prefs.communityNoticeAcknowledged.update(true) }
            onDismiss()
            PatchSourcesBrowserActivity.open(context)
        }
    )
}
