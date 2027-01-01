package com.stb.webapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = "https://tv14.lk21official.cc/"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.setPackage("org.mozilla.firefox") // Langsung buka di Firefox 55.0.2

        try {
            startActivity(intent)
        } catch (e: Exception) {
            // Fallback jika nama paket Firefox berbeda
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        finish()
    }
}
