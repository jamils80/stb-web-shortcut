package com.stb.webapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = "https://tv14.lk21official.cc/"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage("org.mozilla.firefox")
            // Meminta Firefox membuka dalam mode Custom Tab (tampilan lebih bersih/tanpa tab switcher)
            putExtra("android.support.customtabs.extra.SESSION", null as Bundle?)
            putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true)
            putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 0)
            // Flag agar membuka jendela baru terpisah dari tab Firefox yang sedang aktif
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Fallback ke buka biasa jika mode di atas ditolak oleh Firefox 55.0.2
            val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            fallbackIntent.setPackage("org.mozilla.firefox")
            startActivity(fallbackIntent)
        }
        finish()
    }
}
