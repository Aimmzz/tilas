package com.aimcode.tilas.core.data.di

import com.aimcode.tilas.core.storage.export.WatermarkFont
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Font watermark untuk export. [fontUri] berasal dari resource designsystem (dirakit di `shared`), karena
 * `core:storage` tidak mengenal resource Compose. `null` = font tebal bawaan sistem.
 */
public fun watermarkFontModule(fontUri: String?): Module = module {
    single { WatermarkFont(fontUri) }
}
