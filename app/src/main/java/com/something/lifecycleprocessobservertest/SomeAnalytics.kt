package com.something.lifecycleprocessobservertest

import android.util.Log

class SomeAnalytics() {
    fun sendEvent(event: String) {
        Thread.sleep(10) // эмулируем работу
        Log.i("Event", event)
    }
}