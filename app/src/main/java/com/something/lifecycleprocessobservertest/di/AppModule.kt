package com.something.lifecycleprocessobservertest.di

import com.something.lifecycleprocessobservertest.SomeAnalytics
import com.something.lifecycleprocessobservertest.UserSessionAnalyticsManager
import org.koin.dsl.module

val appModule = module {
    single { SomeAnalytics() }
    single { UserSessionAnalyticsManager(get()) }
}