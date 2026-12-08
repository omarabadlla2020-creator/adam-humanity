
package com.adamhumanity.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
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
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage(packageName)
            startActivity(intent)
            return true
        } catch (e: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                return true
            } catch (e: Exception) {
                return true
            }
        }
    }
}

class ShareBridge(private val activity: Activity) {

    @JavascriptInterface
    fun share() {
        openShareChooser(
            "Please support Adam's campaign: https://chuffed.org/project/205046-help-adam-leave"
        )
    }

    @JavascriptInterface
    fun copyAndOpenInstagram(text: String) {
        copyAndOpen(text, "com.instagram.android",
            "https://www.instagram.com/")
    }

    @JavascriptInterface
    fun copyAndOpenTikTok(text: String) {
        copyAndOpen(text, "com.zhiliaoapp.musically",
            "https://www.tiktok.com/")
    }

    private fun copyAndOpen(
        text: String,
        packageName: String,
        url: String
    ) {
        activity.runOnUiThread {
            try {
                val clipboard = activity.getSystemService(
                    Context.CLIPBOARD_SERVICE
                ) as ClipboardManager

                clipboard.setPrimaryClip(
                    ClipData.newPlainText("Campaign caption", text)
                )

                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.setPackage(packageName)

                try {
                    activity.startActivity(intent)
                } catch (e: Exception) {
                    activity.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    )
                }

            } catch (e: Exception) {
                openShareChooser(text)
            }
        }
    }

    private fun openShareChooser(text: String) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)

        activity.startActivity(
            Intent.createChooser(intent, "Share Adam's campaign")
        )
    }
}
