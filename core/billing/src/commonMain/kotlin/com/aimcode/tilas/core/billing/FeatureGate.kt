package com.aimcode.tilas.core.billing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Fitur yang kelak bisa berbayar (SPEC §11). Semuanya di luar MVP. */
public enum class PremiumFeature { OCR, E_SIGNATURE, CLOUD_BACKUP, LOCKED_FOLDER, REDACTION }

/**
 * Gerbang fitur berbayar. **Tidak boleh** dipakai untuk fitur dasar: scan, editor, filter, export PDF/JPG,
 * kompres, ukuran kertas, folder, pencarian, mode kartu, watermark opsional, tema, bahasa.
 */
public interface FeatureGate {
    public fun observe(feature: PremiumFeature): Flow<Boolean>
    public suspend fun isUnlocked(feature: PremiumFeature): Boolean
}

/** Implementasi MVP: semua fitur terbuka. Billing (Play Billing / StoreKit) baru di fase berbayar. */
public class AllFreeFeatureGate : FeatureGate {
    override fun observe(feature: PremiumFeature): Flow<Boolean> = flowOf(true)
    override suspend fun isUnlocked(feature: PremiumFeature): Boolean = true
}
