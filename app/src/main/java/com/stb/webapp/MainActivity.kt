override fun onCreateWindow(
    view: WebView?,
    isDialog: Boolean,
    isUserGesture: Boolean,
    resultMsg: android.os.Message?
): Boolean {
    val tempWebView = WebView(this@MainActivity)
    tempWebView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: android.webkit.WebResourceRequest?
        ): Boolean {
            val url = request?.url?.toString()
            if (url != null) {
                // Pindahkan URL iklan ke webView utama agar ringan
                webView.loadUrl(url)
            }
            tempWebView.destroy()
            return true
        }

        // Fallback khusus untuk STB HG680P (Android 6.0 / API 23)
        @Deprecated("Deprecated in Java")
        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
            if (url != null) {
                webView.loadUrl(url)
            }
            tempWebView.destroy()
            return true
        }
    }

    val transport = resultMsg?.obj as? WebView.WebViewTransport
    transport?.webView = tempWebView
    resultMsg?.sendToTarget()
    return true
}
