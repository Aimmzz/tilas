# Tilas — Sistem Desain

> Referensi visual: https://claude.ai/artifact/Gzk31mRLRfRmiHjhnqMyHE (board "Palet warna, huruf & token" + semua layar).
> Gaya: **"Campuran C+"**, yaitu app kertas yang hangat. Latar krem, garis ink tebal, bayangan keras yang digeser, kartu berwarna, chip pil. Dekorasi tulisan tangan dipakai seperlunya saja.
> Semua nilai di sini adalah kontrak. Feature module tidak boleh menulis warna, ukuran font, atau radius sendiri.

---

## 1. Prinsip pemakaian gaya

| Pakai di semua layar | Pakai sesekali saja | Jangan dipakai |
|---|---|---|
| Garis ink 2–2,5 dp, bayangan keras 3–4 dp, latar kertas, kartu warna, chip pil, Bricolage + Plus Jakarta Sans | Caveat (tulisan tangan), stabilo kuning, selotip washi, elemen miring. Hanya untuk: judul besar Beranda, empty state, onboarding, momen sukses, petunjuk kecil ("tahan & geser untuk urutkan") | Rotasi kartu di daftar, dekorasi di area pratinjau halaman/crop, Caveat untuk teks lebih dari 1 baris, saffron sebagai warna teks |

Layar kerja (editor, crop, pratinjau) harus tenang: fokusnya dokumen.

---

## 2. Warna

Dynamic color **mati** secara default. Kalau dinyalakan, hanya `ColorScheme` yang diganti. `TilasTokens` tetap dari tabel ini.

### 2.1 ColorScheme Material 3

| Peran | Terang | Gelap |
|---|---|---|
| primary | `#2E3FA3` | `#BAC3FF` |
| onPrimary | `#FFFFFF` | `#0B1660` |
| primaryContainer | `#DDE1FF` | `#2A3990` |
| onPrimaryContainer | `#0B1660` | `#DDE1FF` |
| secondary (Saffron) | `#F5B000` | `#FFC94D` |
| onSecondary | `#141B3D` | `#141B3D` |
| secondaryContainer | `#FFE7A8` | `#4A3A00` |
| onSecondaryContainer | `#4A3A00` | `#FFE7A8` |
| tertiary (Coral bata) | `#B8401F` | `#FFB59F` |
| onTertiary | `#FFFFFF` | `#5C1A08` |
| tertiaryContainer | `#FFD9CC` | `#5C2414` |
| onTertiaryContainer | `#5C1A08` | `#FFDBD0` |
| error | `#BA1A1A` | `#FFB4AB` |
| onError | `#FFFFFF` | `#690005` |
| errorContainer | `#FFDAD6` | `#93000A` |
| onErrorContainer | `#410002` | `#FFDAD6` |
| background / surface | `#FFF8EC` | `#14162B` |
| onBackground / onSurface | `#141B3D` | `#ECEDF8` |
| surfaceVariant | `#ECE6D8` | `#2A2D4D` |
| onSurfaceVariant | `#454B6B` | `#B7BBD6` |
| outline | `#141B3D` | `#C9CDEB` |
| outlineVariant | `#C3C7DA` | `#3A3E63` |
| inverseSurface | `#2A2D45` | `#ECEDF8` |
| inverseOnSurface | `#F4F1EA` | `#2A2D45` |
| inversePrimary | `#BAC3FF` | `#2E3FA3` |
| surfaceContainerLowest (kartu, field) | `#FFFFFF` | `#0F1124` |
| surfaceContainerLow | `#FFFBF3` | `#181A31` |
| surfaceContainer (bottom bar, panel bawah) | `#FFF1D6` | `#1A1C36` |
| surfaceContainerHigh | `#FFEBC7` | `#1E2140` |
| surfaceContainerHighest | `#FFE4B8` | `#262A4D` |
| scrim | `#000000` | `#000000` |

Catatan: di mode gelap, kartu memakai `surfaceContainerHigh` (`#1E2140`). Di mode terang, kartu memakai `surfaceContainerLowest` (`#FFFFFF`). Komponen `TilasCard` yang memutuskan, bukan feature.

### 2.2 Warna tambahan & token (di luar M3) → `TilasTokens`

| Token | Terang | Gelap | Dipakai untuk |
|---|---|---|---|
| `ink` | `#141B3D` | `#ECEDF8` | teks tegas |
| `outlineStrong` | `#141B3D` | `#C9CDEB` | semua garis tepi komponen |
| `hardShadow` | `#141B3D` | `#000000` | bayangan keras |
| `highlight` | `#FFD54A` | `#5A4500` | stabilo di belakang teks |
| `paper` | `#FFFFFF` | `#F4F1EA` | warna lembar dokumen di thumbnail (tetap terang di mode gelap) |
| `emerald` | `#0F8A5F` | `#7FDBB0` | ikon sukses |
| `emeraldContainer` | `#C7F0DC` | `#0F4A35` | status selesai, folder hijau |
| `onEmeraldContainer` | `#003D27` | `#A9F0CF` | teks di atas emeraldContainer |
| `canvasGrid` | `#ECE3CF` | `#22254A` | pola grid tipis di area kerja editor |

Warna folder (`FolderColor`) → pasangan latar/teks: PRIMARY = primaryContainer/onPrimaryContainer, SECONDARY = secondaryContainer/onSecondaryContainer, TERTIARY = tertiaryContainer/onTertiaryContainer, EMERALD = emeraldContainer/onEmeraldContainer.

Aturan:
- Saffron (`secondary`) hanya sebagai **latar** dengan teks `onSecondary`, selalu bergaris `outlineStrong`.
- Teks kecil (< 18 sp) wajib kontras ≥ 4,5:1. Semua pasangan di atas sudah lolos.

### 2.3 File `Color.kt` (copy apa adanya)

```kotlin
package com.aimcode.tilas.core.designsystem.theme

val TilasLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E3FA3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF0B1660),
    secondary = Color(0xFFF5B000),
    onSecondary = Color(0xFF141B3D),
    secondaryContainer = Color(0xFFFFE7A8),
    onSecondaryContainer = Color(0xFF4A3A00),
    tertiary = Color(0xFFB8401F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9CC),
    onTertiaryContainer = Color(0xFF5C1A08),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8EC),
    onBackground = Color(0xFF141B3D),
    surface = Color(0xFFFFF8EC),
    onSurface = Color(0xFF141B3D),
    surfaceVariant = Color(0xFFECE6D8),
    onSurfaceVariant = Color(0xFF454B6B),
    outline = Color(0xFF141B3D),
    outlineVariant = Color(0xFFC3C7DA),
    inverseSurface = Color(0xFF2A2D45),
    inverseOnSurface = Color(0xFFF4F1EA),
    inversePrimary = Color(0xFFBAC3FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF3),
    surfaceContainer = Color(0xFFFFF1D6),
    surfaceContainerHigh = Color(0xFFFFEBC7),
    surfaceContainerHighest = Color(0xFFFFE4B8),
    scrim = Color(0xFF000000),
)

val TilasDarkColorScheme = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF0B1660),
    primaryContainer = Color(0xFF2A3990),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFFFC94D),
    onSecondary = Color(0xFF141B3D),
    secondaryContainer = Color(0xFF4A3A00),
    onSecondaryContainer = Color(0xFFFFE7A8),
    tertiary = Color(0xFFFFB59F),
    onTertiary = Color(0xFF5C1A08),
    tertiaryContainer = Color(0xFF5C2414),
    onTertiaryContainer = Color(0xFFFFDBD0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF14162B),
    onBackground = Color(0xFFECEDF8),
    surface = Color(0xFF14162B),
    onSurface = Color(0xFFECEDF8),
    surfaceVariant = Color(0xFF2A2D4D),
    onSurfaceVariant = Color(0xFFB7BBD6),
    outline = Color(0xFFC9CDEB),
    outlineVariant = Color(0xFF3A3E63),
    inverseSurface = Color(0xFFECEDF8),
    inverseOnSurface = Color(0xFF2A2D45),
    inversePrimary = Color(0xFF2E3FA3),
    surfaceContainerLowest = Color(0xFF0F1124),
    surfaceContainerLow = Color(0xFF181A31),
    surfaceContainer = Color(0xFF1A1C36),
    surfaceContainerHigh = Color(0xFF1E2140),
    surfaceContainerHighest = Color(0xFF262A4D),
    scrim = Color(0xFF000000),
)

@Immutable
data class TilasTokens(
    val ink: Color,
    val outlineStrong: Color,
    val hardShadow: Color,
    val highlight: Color,
    val paper: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val canvasGrid: Color,
    val cardSurface: Color,
    val borderThin: Dp = 2.dp,
    val borderThick: Dp = 2.5.dp,
    val shadowOffset: Dp = 4.dp,
    val shadowOffsetSmall: Dp = 3.dp,
)

val TilasLightTokens = TilasTokens(
    ink = Color(0xFF141B3D),
    outlineStrong = Color(0xFF141B3D),
    hardShadow = Color(0xFF141B3D),
    highlight = Color(0xFFFFD54A),
    paper = Color(0xFFFFFFFF),
    emerald = Color(0xFF0F8A5F),
    emeraldContainer = Color(0xFFC7F0DC),
    onEmeraldContainer = Color(0xFF003D27),
    canvasGrid = Color(0xFFECE3CF),
    cardSurface = Color(0xFFFFFFFF),
)

val TilasDarkTokens = TilasTokens(
    ink = Color(0xFFECEDF8),
    outlineStrong = Color(0xFFC9CDEB),
    hardShadow = Color(0xFF000000),
    highlight = Color(0xFF5A4500),
    paper = Color(0xFFF4F1EA),
    emerald = Color(0xFF7FDBB0),
    emeraldContainer = Color(0xFF0F4A35),
    onEmeraldContainer = Color(0xFFA9F0CF),
    canvasGrid = Color(0xFF22254A),
    cardSurface = Color(0xFF1E2140),
)

val LocalTilasTokens = staticCompositionLocalOf { TilasLightTokens }
```

---

## 3. Tipografi

Font (OFL, dibundel di `composeResources/font`):
- **Bricolage Grotesque**: judul. Nama file: `bricolage_grotesque_semibold.ttf`, `bricolage_grotesque_bold.ttf`, `bricolage_grotesque_extrabold.ttf`
- **Plus Jakarta Sans**: isi, tombol, label. Nama file: `plus_jakarta_sans_regular.ttf`, `_medium`, `_semibold`, `_bold`, `_extrabold`
- **Caveat**: tulisan tangan. Nama file: `caveat_bold.ttf`

| Gaya M3 | Font | Berat | Ukuran / line height | Letter spacing | Contoh pemakaian |
|---|---|---|---|---|---|
| displaySmall | Bricolage | 800 | 36 / 40 sp | −0,5 sp | — |
| headlineLarge | Bricolage | 800 | 34 / 38 sp | −0,8 sp | "Dokumen kamu" |
| headlineMedium | Bricolage | 800 | 28 / 32 sp | −0,5 sp | "Pengaturan" |
| headlineSmall | Bricolage | 800 | 24 / 30 sp | −0,3 sp | judul sheet "Simpan & bagikan" |
| titleLarge | Bricolage | 800 | 22 / 28 sp | −0,3 sp | top bar "Tilas", "Mode kartu" |
| titleMedium | Plus Jakarta | 700 | 16 / 22 sp | 0 | judul kartu dokumen |
| titleSmall | Plus Jakarta | 700 | 14 / 20 sp | 0 | baris pengaturan |
| bodyLarge | Plus Jakarta | 400 | 16 / 24 sp | 0 | isi |
| bodyMedium | Plus Jakarta | 400 | 14 / 20 sp | 0 | meta, subjudul |
| bodySmall | Plus Jakarta | 500 | 12 / 16 sp | 0 | keterangan kecil |
| labelLarge | Plus Jakarta | 800 | 15 / 20 sp | 0 | tombol |
| labelMedium | Plus Jakarta | 700 | 13 / 16 sp | 0 | chip, pill folder |
| labelSmall | Plus Jakarta | 800 | 11 / 14 sp | 0,8 sp, UPPERCASE | judul seksi "TERBARU", "FORMAT" |

Gaya ekstra (di `TilasTypography`, di luar M3):
- `handNote`: Caveat 700, 20 / 24 sp. Dipakai lewat komponen `HandNote`.

---

## 4. Bentuk & elevasi

| Token | Nilai |
|---|---|
| Shapes.extraSmall | 4 dp (thumbnail halaman) |
| Shapes.small | 10 dp (ikon kotak, logo) |
| Shapes.medium | 12 dp (field, tombol kecil, segmented) |
| Shapes.large | 16 dp (kartu dokumen, kartu pengaturan) |
| Shapes.extraLarge | 28 dp (bottom sheet, sudut atas) |
| Chip / pill | `RoundedCornerShape(50)` |
| Tombol utama & FAB | 14–18 dp |

**Tidak memakai elevasi bayangan blur M3** untuk komponen bergaya Tilas. Kedalaman dibuat dari `hardShadow` (offset solid) + garis `outlineStrong`. Elevasi tonal M3 tetap boleh untuk dialog sistem.

### `HardShadow.kt` (copy apa adanya)

```kotlin
package com.aimcode.tilas.core.designsystem.modifier

/**
 * Bayangan keras ala neo-brutal: bentuk yang sama digeser ke kanan-bawah, warna solid.
 * Pasang SEBELUM background/border. Parent jangan clip, dan beri ruang ekstra (padding end/bottom = offset).
 */
fun Modifier.hardShadow(
    shape: Shape,
    color: Color,
    offset: Dp = 4.dp,
): Modifier = this.drawBehind {
    if (offset <= 0.dp) return@drawBehind
    val outline = shape.createOutline(size, layoutDirection, this)
    val px = offset.toPx()
    translate(left = px, top = px) {
        drawOutline(outline = outline, color = color)
    }
}

/**
 * Versi interaktif: saat ditekan, komponen "masuk" (bergeser 2 dp) dan bayangan mengecil.
 * Hormati reduced motion: tanpa animasi kalau animasi sistem dimatikan.
 */
@Composable
fun Modifier.pressableHardShadow(
    interactionSource: MutableInteractionSource,
    shape: Shape,
    color: Color,
    offset: Dp = 4.dp,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val shift by animateDpAsState(targetValue = if (pressed) 2.dp else 0.dp, label = "pressShift")
    return this
        .offset(x = shift, y = shift)
        .hardShadow(shape = shape, color = color, offset = offset - shift)
}
```

---

## 5. Spesifikasi komponen

Semua ada di `core:designsystem/component`. Garis = `outlineStrong`, bayangan = `hardShadow`.

| Komponen | Spesifikasi |
|---|---|
| `TilasCard` | latar `cardSurface`, garis 2 dp, radius 16, bayangan 4 dp, padding 12 dp |
| `TilasPrimaryButton` | latar `secondary` (saffron), teks `onSecondary` labelLarge, garis 2,5 dp, radius 14, bayangan 4 dp, tinggi 56 dp, ikon opsional 20–22 dp |
| `TilasSecondaryButton` | latar `cardSurface`, teks `ink`, garis 2,5 dp, radius 14, **tanpa bayangan**, tinggi 56 dp |
| `TilasCompactButton` | latar `primary`, teks `onPrimary`, garis 2 dp, radius 12, bayangan 3 dp, tinggi 40 dp (mis. "Simpan" di top bar) |
| `TilasFab` | extended, latar `secondary`, garis 2,5 dp, radius 18, bayangan 4 dp, tinggi 60 dp, ikon scan 24 dp + label |
| `TilasChip` | tinggi 36 dp, pill, garis 2 dp. Terpilih: latar `primary`/`onPrimary`. Folder: pasangan warna folder |
| `TilasSegmented` | kontainer garis 2 dp radius 12, clip. Terpilih: latar `ink` (terang) / `primary` (gelap) dengan teks kontras. Tinggi 44 dp |
| `TilasSwitch` | track 52×32 dp, garis 2 dp. Mati: track `surfaceVariant`, knob `onSurfaceVariant`. Nyala: track `primary`, knob `onPrimary` |
| `TilasTextField` | tinggi 48–50 dp, latar `cardSurface`, garis 2 dp, radius 12–14, bayangan 3 dp (field cari) atau tanpa bayangan (field form) |
| `TilasTopBar` | tinggi 60 dp, garis bawah 2 dp (layar detail) atau tanpa garis (Beranda) |
| `TilasBottomBar` | tinggi 80 dp, latar `surfaceContainer`, garis atas 2 dp, indikator aktif pill 64×32 `primaryContainer` |
| `TilasBottomSheet` | latar `background`, garis atas 2,5 dp, radius atas 28, handle 40×5 `onSurfaceVariant` @60% |
| `PageThumbnail` | latar `paper`, garis 1,5 dp, radius 4, rasio 4:5 (dokumen) / 1,586:1 (kartu), badge jumlah halaman saffron 22 dp di pojok kanan bawah |
| `HighlightText` | stabilo `highlight` di 58%–92% tinggi baris di belakang teks. Animasi "gores" 0,9 s sekali saat pertama tampil (skip kalau reduced motion) |
| `HandNote` | Caveat, warna `primary`, maks 1 baris, boleh miring −3° |
| `EmptyState` | ilustrasi garis (stroke 2,5 dp, warna ink), judul titleMedium, `HandNote`, tombol utama |

Ikon: garis (outline) 2–2,4 dp stroke, ujung bulat, 20–24 dp. Pakai Material Symbols Rounded (outlined) atau ikon SVG sendiri dengan gaya yang sama. **Jangan pakai emoji.**

---

## 6. Spasi & layout

- Grid dasar 4 dp. Padding horizontal layar 16 dp (sheet 18 dp).
- Jarak antar kartu di daftar 12 dp. Jarak antar seksi 14–16 dp.
- Area kerja editor memakai latar `background` + grid `canvasGrid` 22 dp.
- Bayangan keras butuh ruang: daftar memberi padding kanan/bawah ekstra 4 dp supaya bayangan tidak terpotong.

---

## 7. Gerak

- Durasi standar 200 ms (emphasized decelerate) untuk sheet & navigasi. Tekan tombol 100 ms.
- Stabilo "gores" 900 ms, delay 400 ms, sekali per sesi layar.
- Sukses export: centang emerald + `HandNote` "Tersimpan!" muncul 1,2 s.
- Semua animasi dekoratif dimatikan kalau animasi sistem = 0.

---

## 8. Mode gelap: aturan khusus

- Garis tepi berubah jadi `#C9CDEB` (terang), bayangan jadi hitam pekat. Efek stiker tetap terlihat.
- Lembar dokumen (thumbnail, pratinjau) **tetap berwarna kertas terang** (`paper`), karena itu isi dokumen asli.
- Stabilo memakai `#5A4500` supaya teks terang di atasnya tetap terbaca.
- Pola titik/grid dikurangi opacity-nya.
