package com.adamhumanity.app

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.content.Intent
import android.content.Context

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()

        webView.addJavascriptInterface(
            ShareBridge(this),
            "AndroidShare"
        )

        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
    }
}

class ShareBridge(private val context: Context) {

    @android.webkit.JavascriptInterface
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
