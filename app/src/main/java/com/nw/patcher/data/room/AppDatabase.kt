/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 *
 * Original hard forked code:
 * https://github.com/Jman-Github/Universal-ReVanced-Manager/blob/597b3173a004f5a9aae54326046dd7fd4c5b7777/app/src/main/java/app/revanced/manager/data/room/AppDatabase.kt
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package com.nw.patcher.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nw.patcher.data.room.apk.ApkSignature
import com.nw.patcher.data.room.apk.ApkSignatureDao
import com.nw.patcher.data.room.apps.installed.InstalledApp
import com.nw.patcher.data.room.apps.installed.InstalledAppDao
import com.nw.patcher.data.room.apps.original.OriginalApk
import com.nw.patcher.data.room.apps.original.OriginalApkDao
import com.nw.patcher.data.room.bundles.PatchBundleDao
import com.nw.patcher.data.room.bundles.PatchBundleEntity
import com.nw.patcher.data.room.options.Option
import com.nw.patcher.data.room.options.OptionDao
import com.nw.patcher.data.room.selection.AppSourceMute
import com.nw.patcher.data.room.selection.SeenPatch
import com.nw.patcher.data.room.selection.SelectedPatch
import com.nw.patcher.data.room.selection.SelectionDao
import com.nw.patcher.data.room.selection.SelectionSet
import com.nw.patcher.data.room.selection.SelectionSetDao
import com.nw.patcher.data.room.selection.SelectionSetOption
import com.nw.patcher.data.room.selection.SelectionSetPatch
import com.nw.patcher.data.room.selection.SourceAppList
import com.nw.patcher.data.room.selection.SourceMuteDao
import kotlin.random.Random

@Database(
    entities = [
        PatchBundleEntity::class,
        SelectedPatch::class,
        SeenPatch::class,
        AppSourceMute::class,
        SourceAppList::class,
        SelectionSet::class,
        SelectionSetPatch::class,
        SelectionSetOption::class,
        InstalledApp::class,
        Option::class,
        OriginalApk::class,
        ApkSignature::class
    ],
    version = 20
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patchBundleDao(): PatchBundleDao
    abstract fun selectionDao(): SelectionDao
    abstract fun sourceMuteDao(): SourceMuteDao
    abstract fun selectionSetDao(): SelectionSetDao
    abstract fun installedAppDao(): InstalledAppDao
    abstract fun optionDao(): OptionDao
    abstract fun originalApkDao(): OriginalApkDao
    abstract fun apkSignatureDao(): ApkSignatureDao

    companion object {
        fun generateUid() = Random.nextInt()
    }
}
