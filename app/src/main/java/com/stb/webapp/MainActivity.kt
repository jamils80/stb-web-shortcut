package com.stb.webapp

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var popupWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menjaga layar TV tetap menyala saat menonton
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        webView = WebView(this)
        setContentView(webView)
        android.webkit.CookieManager.getInstance().setAcceptCookie(true)
        android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.setSupportMultipleWindows(true)
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        
        // Memastikan link tetap terbuka di dalam aplikasi
        webView.webViewClient = WebViewClient()

        // Mendukung mode video fullscreen pada STB
        webView.webChromeClient = object : WebChromeClient() {
override fun onCreateWindow(
    view: WebView?,
    isDialog: Boolean,
    isUserGesture: Boolean,
    resultMsg: android.os.Message?
): Boolean {
    // Jika masih ada popup sebelumnya, bersihkan dulu
    popupWebView?.let {
        (window.decorView as FrameLayout).removeView(it)
        it.destroy()
    }

    val newWebView = WebView(this@MainActivity)
    val popupSettings = newWebView.settings
    popupSettings.javaScriptEnabled = true
    popupSettings.domStorageEnabled = true
    popupSettings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
    popupSettings.userAgentString = webView.settings.userAgentString

    android.webkit.CookieManager.getInstance().setAcceptCookie(true)
    android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(newWebView, true)

    // Biarkan halaman iklan terbuka normal di dalam lapisan popup ini
    newWebView.webViewClient = WebViewClient()

    popupWebView = newWebView
    val decor = window.decorView as FrameLayout
    decor.addView(newWebView, FrameLayout.LayoutParams(-1, -1))

    val transport = resultMsg?.obj as? WebView.WebViewTransport
    transport?.webView = newWebView
    resultMsg?.sendToTarget()
    return true
}
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                val decor = window.decorView as FrameLayout
                decor.addView(customView, FrameLayout.LayoutParams(-1, -1))
            }

            override fun onHideCustomView() {
                val decor = window.decorView as FrameLayout
                decor.removeView(customView)
                customView = null
                customViewCallback?.onCustomViewHidden()
            }
        }

        // GANTI URL DI BAWAH INI DENGAN ALAMAT SITUS LEGAL/RESMI ANDA
        webView.loadUrl("https://tv13.lk21official.cc/")
    }

    @Deprecated("Deprecated in Java")
override fun onBackPressed() {
    if (popupWebView != null) {
        // Tutup jendela iklan dan kembali ke tampilan film
        val decor = window.decorView as FrameLayout
        decor.removeView(popupWebView)
        popupWebView?.destroy()
        popupWebView = null
    } else if (customView != null) {
        webView.webChromeClient?.onHideCustomView()
    } else if (webView.canGoBack()) {
        webView.goBack()
    } else {
        super.onBackPressed()
    }
}
}
