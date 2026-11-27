package com.aimcode.tilas.shared.di

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Merakit semua modul Koin. Dipanggil sekali dari `TilasApplication` (Android)
 * dan `MainViewController` (iOS). Modul per Gradle module ditambahkan mulai M1/M2.
 */
fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication = startKoin {
    appDeclaration()
    modules(emptyList())
}
