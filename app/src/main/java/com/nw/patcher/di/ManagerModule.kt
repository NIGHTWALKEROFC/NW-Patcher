/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 *
 * Original hard forked code:
 * https://github.com/Jman-Github/Universal-ReVanced-Manager/blob/597b3173a004f5a9aae54326046dd7fd4c5b7777/app/src/main/java/app/revanced/manager/di/ManagerModule.kt
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package com.nw.patcher.di

import com.nw.patcher.domain.apk.ApkSignatureCache
import com.nw.patcher.domain.apk.DownloadedApkFinder
import com.nw.patcher.domain.apk.LocalApkSources
import com.nw.patcher.domain.backup.AutoBackup
import com.nw.patcher.domain.backup.SettingsExporter
import com.nw.patcher.domain.batch.BatchPatchCoordinator
import com.nw.patcher.domain.batch.BatchPlanResolver
import com.nw.patcher.domain.bundles.AppVersionCatalog
import com.nw.patcher.domain.installer.BatchUninstaller
import com.nw.patcher.domain.installer.InstallerManager
import com.nw.patcher.domain.installer.RootInstaller
import com.nw.patcher.domain.installer.SessionInstaller
import com.nw.patcher.domain.links.AppLinksManager
import com.nw.patcher.domain.manager.*
import com.nw.patcher.domain.selection.RunPlanner
import com.nw.patcher.domain.selection.SavedPatchConfiguration
import com.nw.patcher.notification.UpdateNotifications
import com.nw.patcher.patcher.runtime.PatcherProcesses
import com.nw.patcher.patcher.runtime.jvm.JvmInstallation
import com.nw.patcher.service.ForegroundHoldService
import com.nw.patcher.service.ForegroundWork
import com.nw.patcher.ui.screen.games.MiniGameState
import com.nw.patcher.ui.screen.shared.ContentTranslation
import com.nw.patcher.ui.screen.shared.UserMessages
import com.nw.patcher.util.AppCoroutineScope
import com.nw.patcher.util.ContentTranslator
import com.nw.patcher.util.PM
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val managerModule = module {
    singleOf(::KeystoreManager)
    singleOf(::SettingsExporter)
    singleOf(::AutoBackup)
    singleOf(::ApkSignatureCache)
    singleOf(::PM)
    singleOf(::RootInstaller)
    singleOf(::SessionInstaller)
    singleOf(::InstallerManager)
    singleOf(::BatchUninstaller)
    singleOf(::PatchOptionsPreferencesManager)
    singleOf(::AppIconManager)
    singleOf(::UpdateNotifications)
    singleOf(::DownloadUrlResolver)
    singleOf(::AppVersionCatalog)
    singleOf(::LocalApkSources)
    singleOf(::DownloadedApkFinder)
    singleOf(::SavedPatchConfiguration)
    singleOf(::RunPlanner)
    singleOf(::HomeAppButtonPreferences)
    singleOf(::AppCoroutineScope)
    singleOf(::BatchPlanResolver)
    singleOf(::BatchPatchCoordinator)
    singleOf(::ContentTranslator)
    singleOf(::ContentTranslation)
    singleOf(::AppLinksManager)
    singleOf(::UserMessages)
    singleOf(::JvmInstallation)
    singleOf(::PatcherProcesses)
    singleOf(::MiniGameState)
    single { ForegroundWork(ForegroundHoldService.Host(androidContext())) }
}
