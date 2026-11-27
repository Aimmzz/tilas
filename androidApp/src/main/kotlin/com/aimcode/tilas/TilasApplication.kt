package com.aimcode.tilas

import android.app.Application
import com.aimcode.tilas.core.common.AppInfo
import com.aimcode.tilas.core.data.license.LicenseDataSource
import com.aimcode.tilas.shared.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

class TilasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TilasApplication)
            modules(
                module {
                    single { AppInfo(versionName = BuildConfig.VERSION_NAME) }
                    // JSON daftar library dari plugin AboutLibraries (SPEC §7.7).
                    single {
                        LicenseDataSource {
                            resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use { it.readText() }
                        }
                    }
                },
            )
        }
        DebugTools.onAppStart(this)
    }
}
