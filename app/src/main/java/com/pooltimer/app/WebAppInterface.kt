package com.pooltimer.app

import android.content.Context
import android.webkit.JavascriptInterface

class WebAppInterface(private val context: Context) {

    @JavascriptInterface
    fun startTimer() {
        if (context is MainActivity) context.startNativeTimer()
    }

    @JavascriptInterface
    fun stopTimer() {
        if (context is MainActivity) context.stopNativeTimer()
    }

}
