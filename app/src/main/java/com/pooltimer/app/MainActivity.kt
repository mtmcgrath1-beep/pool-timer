package com.pooltimer.app

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView

    private val prefs by lazy { getSharedPreferences("settings", Context.MODE_PRIVATE) }

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val elapsed = intent?.getLongExtra("elapsed", 0L) ?: 0L
            // forward to web page (if defined)
            webView.post {
                webView.evaluateJavascript("window.onNativeTick && window.onNativeTick(${elapsed})", null)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webview)

        val defaultUrl = prefs.getString("remote_url", getString(R.string.remote_url)) ?: ""
        val intentUrl = intent?.data?.toString()

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false
        }
        webView.webChromeClient = WebChromeClient()

        webView.addJavascriptInterface(WebAppInterface(this), "Android")

        // Priority: deep link > saved pref > bundled asset
        when {
            !intentUrl.isNullOrBlank() -> webView.loadUrl(intentUrl)
            !defaultUrl.isNullOrBlank() && (defaultUrl.startsWith("http://") || defaultUrl.startsWith("https://")) -> webView.loadUrl(defaultUrl)
            else -> webView.loadUrl("file:///android_asset/index.html")
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })

        // receive timer ticks from native service
        registerReceiver(tickReceiver, IntentFilter(TimerService.ACTION_TICK))
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(tickReceiver)
        webView.destroy()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // handle deep link runtime load
        val data = intent?.data
        data?.toString()?.let { webView.loadUrl(it) }
    }

    override fun onPause() {
        super.onPause()
        // Keep service running for background work; WebView itself may pause
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                showSettingsDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showSettingsDialog() {
        val edit = EditText(this)
        edit.setText(prefs.getString("remote_url", getString(R.string.remote_url)))
        AlertDialog.Builder(this)
            .setTitle("Remote URL (leave blank to use bundled)")
            .setView(edit)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit().putString("remote_url", edit.text.toString().trim()).apply()
                val url = edit.text.toString().trim()
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    webView.loadUrl(url)
                } else if (url.isBlank()) {
                    webView.loadUrl("file:///android_asset/index.html")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Helpers to start/stop service from code
    fun startNativeTimer(startMs: Long = System.currentTimeMillis()) {
        val it = Intent(this, TimerService::class.java).apply {
            putExtra(TimerService.EXTRA_START_MS, startMs)
            action = TimerService.ACTION_START
        }
        ContextCompat.startForegroundService(this, it)
    }

    fun stopNativeTimer() {
        val it = Intent(this, TimerService::class.java).apply { action = TimerService.ACTION_STOP }
        startService(it)
    }
}
