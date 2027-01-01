package com.stb.webapp

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: FrameLayout
    private lateinit var mainGeckoView: GeckoView
    private lateinit var mainSession: GeckoSession
    private var adGeckoView: GeckoView? = null
    private var adSession: GeckoSession? = null
    private var runtime: GeckoRuntime? = null
    private var isFullscreen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        rootLayout = FrameLayout(this)
        setContentView(rootLayout)

        // Inisialisasi mesin Firefox (GeckoRuntime)
        if (runtime == null) {
            val runtimeSettings = GeckoRuntimeSettings.Builder()
                .javaScriptEnabled(true)
                .consoleOutput(false)
                .build()
            runtime = GeckoRuntime.create(this, runtimeSettings)
        }

        mainGeckoView = GeckoView(this)
        mainGeckoView = GeckoView(this)
        mainGeckoView.setViewBackend(GeckoView.BACKEND_TEXTURE_VIEW)
        rootLayout.addView(
            mainGeckoView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        mainSession = GeckoSession()
        mainSession.settings.allowJavascript = true
        mainSession.settings.useTrackingProtection = false

        // Menangani Fullscreen Video
        mainSession.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                isFullscreen = fullScreen
                if (fullScreen) {
                    window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
                } else {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
                }
            }
        }

        // Menangani pembukaan Tab Baru / Iklan Kedua (window.open)
        mainSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onNewSession(
                session: GeckoSession,
                uri: String
            ): GeckoResult<GeckoSession>? {
                closeAdTab()

                val newAdSession = GeckoSession()
                newAdSession.settings.allowJavascript = true
                newAdSession.settings.useTrackingProtection = false
                newAdSession.open(runtime!!)

                val newAdView = GeckoView(this@MainActivity)
                newAdView.setViewBackend(GeckoView.BACKEND_TEXTURE_VIEW)
                newAdView.setSession(newAdSession)

                adSession = newAdSession
                adGeckoView = newAdView

                // Sembunyikan halaman LK21 dan tampilkan tab iklan kedua
                mainGeckoView.visibility = View.GONE
                rootLayout.addView(
                    newAdView,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )

                return GeckoResult.fromValue(newAdSession)
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny>? {
                return GeckoResult.fromValue(AllowOrDeny.ALLOW)
            }
        }

        mainSession.open(runtime!!)
        mainGeckoView.setSession(mainSession)

        // Muat situs Layar Kaca 21
        mainSession.loadUri("https://tv14.lk21official.cc/")
    }

    private fun closeAdTab() {
        adSession?.close()
        adSession = null
        adGeckoView?.let {
            it.releaseSession()
            rootLayout.removeView(it)
            adGeckoView = null
        }
        // Tampilkan kembali halaman LK21
        mainGeckoView.visibility = View.VISIBLE
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            adGeckoView != null -> {
                // Tutup iklan kedua & kembali ke LK21
                closeAdTab()
            }
            isFullscreen -> {
                mainSession.exitFullScreen()
            }
            else -> {
                mainSession.goBack()
            }
        }
    }

    override fun onDestroy() {
        closeAdTab()
        mainSession.close()
        super.onDestroy()
    }
}
