package com.aimcode.tilas

import android.app.Application
import com.aimcode.tilas.shared.di.initKoin
import org.koin.android.ext.koin.androidContext

class TilasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TilasApplication)
        }
    }
}
