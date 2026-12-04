package com.nw.patcher.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nw.patcher.util.ADD_SOURCE_HOSTS
import com.nw.patcher.util.ADD_SOURCE_PATH
import com.nw.patcher.util.COMMUNITY_PATCHES_URL

/**
 * Shows the community patches website inside NW Patcher.
 *
 * Add-source links on that website open in whichever app the system picks, and an installed
 * Morphe app is picked ahead of this one. Following them here sends them straight to this app
 * instead, so the source is added to NW Patcher.
 */
class PatchSourcesBrowserActivity : ComponentActivity() {
    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                    handle(request.url)
            }
        }
        root.addView(web, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        setContentView(root)

        // The page draws edge to edge, so keep it clear of the system bars
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        onBackPressedDispatcher.addCallback(this) {
            if (web.canGoBack()) web.goBack() else finish()
        }

        if (savedInstanceState == null) web.loadUrl(COMMUNITY_PATCHES_URL) else web.restoreState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onDestroy() {
        // The page is not kept once the user leaves it
        (web.parent as? FrameLayout)?.removeView(web)
        web.destroy()
        super.onDestroy()
    }

    /** @return Whether the link was dealt with here instead of being loaded in the page. */
    private fun handle(uri: Uri): Boolean {
        val scheme = uri.scheme.orEmpty()
        val host = uri.host.orEmpty()

        val isAddSource = (scheme == "https" && host in ADD_SOURCE_HOSTS && uri.path.orEmpty().startsWith(ADD_SOURCE_PATH)) ||
            (scheme == "nwpatcher" && host == "add-source")
        if (isAddSource) {
            // Only this app can take it, so no other app gets to
            startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage(packageName))
            finish()
            return true
        }

        // The website itself stays in the page
        val isSite = scheme == "https" && (host in ADD_SOURCE_HOSTS || host == "morphe-patches.software" ||
            host.endsWith(".morphe-patches.software"))
        if (isSite) return false

        // Anything else, a GitHub page or a mail link, leaves for the app that handles it
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
        }
        return true
    }

    companion object {
        fun open(context: Context) {
            context.startActivity(Intent(context, PatchSourcesBrowserActivity::class.java))
        }
    }
}
