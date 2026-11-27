package com.aimcode.tilas

import android.app.Application
import com.aimcode.tilas.core.common.AppInfo
import com.aimcode.tilas.shared.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

class TilasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TilasApplication)
            modules(module { single { AppInfo(versionName = BuildConfig.VERSION_NAME) } })
        }
        DebugTools.onAppStart(this)
    }
}
