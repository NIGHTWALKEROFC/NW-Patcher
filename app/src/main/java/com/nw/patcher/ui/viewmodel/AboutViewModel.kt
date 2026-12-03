/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 *
 * Modified for NW Patcher.
 */

package com.nw.patcher.ui.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nw.patcher.R
import com.nw.patcher.domain.repository.ManagerUpdateRepository
import com.nw.patcher.domain.repository.PeopleRepository
import com.nw.patcher.domain.manager.PreferencesManager
import com.nw.patcher.network.dto.AppUpdateCheck
import com.nw.patcher.util.NW_BLOG_URL
import com.nw.patcher.util.NW_DONATE_URL
import com.nw.patcher.util.NW_FLIX_URL
import com.nw.patcher.util.NW_INSTAGRAM_MAIN_URL
import com.nw.patcher.util.NW_INSTAGRAM_PERSONAL_URL
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.*
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** One of the project's own pages, as the About dialog links to it. */
data class AboutLink(
    @StringRes val title: Int,
    val icon: ImageVector,
    val url: String,
)

class AboutViewModel(
    private val peopleRepository: PeopleRepository,
    private val managerUpdateRepository: ManagerUpdateRepository,
    private val prefs: PreferencesManager
) : ViewModel() {
    /** What the last check for a newer manager came back with, or null before the first one. */
    val updateCheck: StateFlow<AppUpdateCheck?> = managerUpdateRepository.lastCheck

    /**
     * Checks for a newer manager, so the About dialog can say the installed one is up to date.
     * Left to the checks the user starts themselves where they turned the automatic ones off.
     */
    fun checkForUpdate() {
        // NW Patcher has no update server, so there is nothing to check
    
    }

    val people: StateFlow<PeopleRepository.People?> = peopleRepository.people

    /** Whether the lists could neither be fetched nor read back from an earlier fetch. */
    var peopleUnavailable by mutableStateOf(false)
        private set

    fun loadPeople() {
        viewModelScope.launch {
            peopleUnavailable = !peopleRepository.refresh()
        }
    }

    companion object {
        val donateLink = AboutLink(
            title = R.string.about_link_donate,
            icon = MaterialSymbols.Rounded.Favorite,
            url = NW_DONATE_URL
        )

        val links: List<AboutLink> = listOf(
            AboutLink(R.string.about_link_blog, MaterialSymbols.Rounded.Public, NW_BLOG_URL),
            AboutLink(R.string.about_link_nwflix, MaterialSymbols.Rounded.Forum, NW_FLIX_URL),
            AboutLink(R.string.about_link_instagram_personal, MaterialSymbols.Rounded.Group, NW_INSTAGRAM_PERSONAL_URL),
            AboutLink(R.string.about_link_instagram_main, MaterialSymbols.Rounded.Code, NW_INSTAGRAM_MAIN_URL),
        )
    }
}
