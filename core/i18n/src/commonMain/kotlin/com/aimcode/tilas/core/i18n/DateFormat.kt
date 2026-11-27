package com.aimcode.tilas.core.i18n

import androidx.compose.runtime.Composable
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import kotlin.time.Instant

/** Tanggal pendek `d MMM yyyy` (mis. `3 Mei 2026`) di zona waktu perangkat, bulan mengikuti bahasa app. */
@Composable
public fun shortDate(instant: Instant): String {
    val months = stringArrayResource(Res.array.month_short)
    val date = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val month = months.getOrNull(date.month.ordinal) ?: (date.month.ordinal + 1).toString()
    return "${date.day} $month ${date.year}"
}
