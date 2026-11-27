package com.aimcode.tilas.core.designsystem.theme

import com.aimcode.tilas.core.designsystem.Res

/** Font yang dipakai di luar Compose (mis. watermark yang digambar ke bitmap saat export). */
public object TilasFonts {
    /** URI Plus Jakarta Sans Bold di resource app (`file:///android_asset/...` di Android). */
    public fun watermarkFontUri(): String = Res.getUri("font/plus_jakarta_sans_bold.ttf")
}
