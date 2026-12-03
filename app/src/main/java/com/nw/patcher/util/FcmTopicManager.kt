package com.nw.patcher.util

import android.content.Context

/** NW Patcher has no push messaging. Kept as a stub so existing callers compile. */
@Suppress("UnusedReceiverParameter")
fun Context.hasGooglePlayServices(): Boolean = false

object FcmTopics {
    val all: List<String> = emptyList()
}

@Suppress("UNUSED_PARAMETER")
fun syncFcmTopics(
    notificationsEnabled: Boolean,
    useManagerPrereleases: Boolean,
    usePatchesPrereleases: Boolean = false,
) = Unit
