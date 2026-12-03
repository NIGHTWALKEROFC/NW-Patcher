/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 *
 * Original hard forked code:
 * https://github.com/Jman-Github/Universal-ReVanced-Manager/blob/597b3173a004f5a9aae54326046dd7fd4c5b7777/app/src/main/java/app/revanced/manager/di/RepositoryModule.kt
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package com.nw.patcher.di

import com.nw.patcher.data.platform.Filesystem
import com.nw.patcher.data.platform.NetworkInfo
import com.nw.patcher.domain.bundles.RemoteBundleServices
import com.nw.patcher.domain.repository.*
import com.nw.patcher.domain.worker.WorkerRepository
import com.nw.patcher.network.api.ReleaseAPI
import com.nw.patcher.network.service.ConnectionWatcher
import com.nw.patcher.util.AppDataResolver
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.createdAtStart
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::ReleaseAPI)
    singleOf(::Filesystem) {
        createdAtStart()
    }
    singleOf(::NetworkInfo) {
        bind<ConnectionWatcher>()
    }
    singleOf(::ManagerUpdateRepository)
    singleOf(::PatchSelectionRepository)
    singleOf(::SourceMuteRepository)
    singleOf(::PatchOptionsRepository)
    singleOf(::SelectionSetRepository)
    singleOf(::BlocklistRepository)
    singleOf(::PeopleRepository)
    singleOf(::RemoteBundleServices)
    singleOf(::PatchBundleRepository)
    singleOf(::WorkerRepository)
    singleOf(::InstalledAppRepository)
    singleOf(::OriginalApkRepository)
    singleOf(::StorageStatsRepository)
    singleOf(::AppDataResolver)
}
