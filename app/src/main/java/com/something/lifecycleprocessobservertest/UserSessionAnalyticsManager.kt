package com.something.lifecycleprocessobservertest

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.atomic.AtomicBoolean

internal class UserSessionAnalyticsManager(
    private val analytics: SomeAnalytics
) : LifecycleEventObserver {

    private val defaultHandler by lazy { Thread.getDefaultUncaughtExceptionHandler() }

    private var isHideSent: Boolean = true

    private var isCrash: AtomicBoolean = AtomicBoolean(false)

    private var isConfigChange = false

    init {
        defaultHandler?.let { handler ->
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                isCrash.set(true)
                handler.uncaughtException(thread, throwable)
            }
        }
    }

    override fun onStateChanged(
        source: LifecycleOwner,
        event: Lifecycle.Event
    ) {
        when (event) {
            Lifecycle.Event.ON_START -> {
                registerUncaughtExceptionHandler()
                if (!isConfigChange && !isCrash.get()) {
                    analytics.sendEvent("show")
                    isHideSent = false
                }
                isConfigChange = false
            }

            Lifecycle.Event.ON_STOP -> {
                if (!isConfigChange) {
                    synchronizedWithHideCheck {
                        analytics.sendEvent("hide")
                    }
                }
                unregisterUncaughtExceptionHandler()
            }

            else -> {}
        }
    }

    fun notifyConfigChange() {
        isConfigChange = true
    }

    private fun registerUncaughtExceptionHandler() {
        defaultHandler?.let { handler ->
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                synchronizedWithHideCheck {
                    analytics.sendEvent("hide")
                }
                handler.uncaughtException(thread, throwable)
            }
        }
    }

    private fun unregisterUncaughtExceptionHandler() {
        defaultHandler?.let { Thread.setDefaultUncaughtExceptionHandler(it) }
    }

    private fun synchronizedWithHideCheck(block: () -> Unit) {
        if (!isHideSent) {
            synchronized(this) {
                if (!isHideSent) {
                    isHideSent = true
                    block()
                }
            }
        }
    }
}