package com.aimcode.tilas.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest

/**
 * Model gambar Coil untuk file halaman. File `_proc`/thumbnail ditulis ulang di path yang sama setiap kali halaman
 * diedit, jadi [cacheKey] (mis. versi halaman) ikut menjadi kunci memory cache. Selama versi baru dimuat,
 * gambar versi sebelumnya tetap tampil sebagai placeholder supaya tidak berkedip.
 */
@Composable
internal fun pageImageModel(path: String, cacheKey: Any?): Any {
    if (cacheKey == null) return path
    val context = LocalPlatformContext.current
    val previousKey = remember(path) { mutableStateOf<String?>(null) }
    val key = "$path#$cacheKey"
    val request = remember(key) {
        ImageRequest.Builder(context)
            .data(path)
            .memoryCacheKey(key)
            .placeholderMemoryCacheKey(previousKey.value)
            .build()
    }
    SideEffect { previousKey.value = key }
    return request
}
