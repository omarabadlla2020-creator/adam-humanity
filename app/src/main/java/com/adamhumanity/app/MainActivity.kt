
package com.adamhumanity.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.JavascriptInterface

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                return openExternal(request.url)
            }

            @Suppress("DEPRECATION")
            override fun shouldOverrideUrlLoading(
                view: WebView,
                url: String
            ): Boolean {
                return openExternal(Uri.parse(url))
            }
        }

        webView.addJavascriptInterface(
            ShareBridge(this),
            "AndroidShare"
        )

        webView.loadUrl("file:///android_asset/index.html")

        setContentView(webView)
    }

    private fun openExternal(uri: Uri): Boolean {

        val host = uri.host?.lowercase() ?: return false

        val packageName = when {
            host == "instagram.com" ||
            host.endsWith(".instagram.com") ->
                "com.instagram.android"

            host == "tiktok.com" ||
            host.endsWith(".tiktok.com") ->
                "com.zhiliaoapp.musically"

            else -> null
        }

        if (packageName == null) return false

        try {
            val appIntent = Intent(Intent.ACTION_VIEW, uri)
            appIntent.setPackage(packageName)
            startActivity(appIntent)
            return true
        } catch (e: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, uri)
                startActivity(browserIntent)
                return true
            } catch (e: Exception) {
                return true
            }
        }
    }
}

class ShareBridge(private val context: Context) {

    @JavascriptInterface
    fun share() {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "Please support Adam's campaign: https://chuffed.org/project/205046-help-adam-leave"
        )

        context.startActivity(
            Intent.createChooser(intent, "Share Adam's campaign")
        )
    }
}
