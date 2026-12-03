/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package com.nw.patcher.ui.screen.patcher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nw.patcher.R
import com.nw.patcher.ui.model.PostPatchPrompts
import com.nw.patcher.ui.screen.settings.system.NotificationPermissionDialog
import com.nw.patcher.ui.screen.shared.AppDialog
import com.nw.patcher.ui.screen.shared.AppDialogButtonRow
import com.nw.patcher.ui.screen.shared.DialogHost

/**
 * Notification permission and onboarding tour dialogs raised by [PostPatchPrompts].
 *
 * @param onStartTour starts the tour, which runs on the home screen.
 * @param onDeclineTour marks the tour as declined so it is not offered again.
 * @param onLeave leaves the finished screen after either tour button, so the tour or the
 *        home screen comes next rather than the result the user already saw.
 */
@Composable
fun PostPatchPromptDialogs(
    prompts: PostPatchPrompts,
    onStartTour: () -> Unit,
    onDeclineTour: () -> Unit,
    onLeave: () -> Unit
) {
    val showNotification by prompts.notification.collectAsStateWithLifecycle()
    val showTour by prompts.tour.collectAsStateWithLifecycle()

    DialogHost(visible = showNotification) {
        NotificationPermissionDialog(
            title = stringResource(R.string.notification_post_patch_dialog_title),
            onDismissRequest = { prompts.onNotificationResult(granted = false) },
            onPermissionResult = prompts::onNotificationResult
        )
    }

    DialogHost(visible = showTour) {
        AppDialog(
            onDismissRequest = {
                prompts.consumeTour()
                onDeclineTour()
            },
            title = stringResource(R.string.tour_prompt_title),
            description = stringResource(R.string.tour_prompt_desc),
            footer = {
                AppDialogButtonRow(
                    primaryText = stringResource(R.string.tour_prompt_confirm),
                    onPrimaryClick = {
                        prompts.consumeTour()
                        onStartTour()
                        onLeave()
                    },
                    secondaryText = stringResource(R.string.skip),
                    onSecondaryClick = {
                        prompts.consumeTour()
                        onDeclineTour()
                        onLeave()
                    }
                )
            }
        )
    }
}
