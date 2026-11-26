# CLAUDE.md — Tilas

Tilas adalah aplikasi scanner dokumen Compose Multiplatform (Android sekarang, iOS nanti). Package `com.aimcode.tilas`.
Prinsipnya: **tanpa iklan, watermark opsional (default mati), tanpa login, semua data lokal.**

## Baca dulu sebelum menulis kode
1. `docs/PROGRESS.md`: kerjakan milestone yang sedang berjalan, satu per sesi.
2. `docs/SPEC.md`: perilaku, data, modul, dan library. Ini sumber kebenaran.
3. `docs/DESIGN.md`: warna, tipografi, token, komponen. Nilainya adalah kontrak.
4. Mockup: https://claude.ai/artifact/Gzk31mRLRfRmiHjhnqMyHE

Kalau ada yang tidak jelas atau bertentangan, **tanya dulu**, jangan menebak. Kalau sebuah keputusan teknis mengubah SPEC, usulkan perubahan SPEC-nya juga.

## Aturan keras (tidak boleh dilanggar)
- **Tidak ada** izin `INTERNET` atau `CAMERA`, SDK iklan, analytics, Firebase, atau login.
- **Watermark tidak pernah dipaksa.** Switch watermark di export selalu mulai MATI. File halaman yang disimpan tidak pernah diberi watermark; watermark hanya digambar saat export.
- **Fitur dasar tidak boleh digerbangi `FeatureGate`** (daftar lengkap di SPEC §11).
- **Arah dependency modul** sesuai SPEC §4. `feature:*` hanya kenal `core:domain` (+ designsystem, i18n, common, model, billing). Feature tidak boleh saling bergantung.
- `core:model` dan `core:domain` bebas Android, Compose, dan Room.
- `commonMain` tidak boleh memakai API Android/iOS. Kode platform lewat `expect`/`actual` atau interface yang di-inject. iOS harus tetap bisa di-compile walaupun belum di-build.
- **Tidak ada string hardcode di UI.** Setiap teks baru wajib ditambahkan di `values/strings.xml` (EN) **dan** `values-id/strings.xml` (ID).
- **Tidak ada warna, ukuran font, radius, atau bayangan hardcode di feature module.** Pakai `MaterialTheme` + `LocalTilasTokens` + komponen `core:designsystem`. Butuh komponen baru? Buat di designsystem dulu.
- **16 KB page size**: jangan menambah library dengan native `.so` tanpa cek alignment. Gate rilis ada di SPEC §12.
- AGP 9: modul KMP memakai `com.android.kotlin.multiplatform.library` dengan DSL `kotlin { android { ... } }`. Jangan pakai `org.jetbrains.kotlin.android` dan jangan pakai kapt (pakai KSP).
- Versi library: ambil versi stabil terbaru dan cek rilis resminya. Jangan menebak nomor versi.

## Pola kode
- MVVM per layar: `XxxUiState` (immutable), `XxxAction` (sealed), `XxxEffect` (sealed, via Channel), `XxxViewModel` (`StateFlow` + `onAction`), `XxxRoute` (wiring Koin + collect) dan `XxxScreen` (stateless + `@Preview` terang/gelap).
- Use case: satu kelas satu aksi, `operator fun invoke`. Hasilnya `Result<T, AppError>` dari `core:common`.
- I/O di `DispatcherProvider.io`, proses gambar di `DispatcherProvider.default`. Jangan `runBlocking`.
- DI: Koin. Modul Koin per module Gradle (`xxxModule`), dirakit di `shared/initKoin()`.
- Navigasi: route `@Serializable` di `shared`. Bottom sheet adalah bagian dari state layar, bukan destinasi.
- Penamaan string: `<layar>_<elemen>`, mis. `export_watermark_label`.
- Kotlin idiomatik, explicit API di modul core, tanpa `!!`.

## Perintah
```bash
./gradlew build                                   # semua modul + test
./gradlew :androidApp:installDebug                # pasang di perangkat
./gradlew allTests                                # test KMP
./gradlew :androidApp:assembleRelease             # release (R8)
zipalign -c -P 16 -v 4 androidApp/build/outputs/apk/release/androidApp-release.apk   # cek 16 KB
```

## Alur kerja per sesi
1. Baca milestone aktif di `PROGRESS.md`, beri tanda `[~]`.
2. Kerjakan item satu per satu. Tulis test untuk logika murni (formatter, filter, layout kartu, use case).
3. Jalankan `./gradlew build`. Perbaiki semua error dan warning baru.
4. Centang item, isi "Catatan" (keputusan, hal yang ditunda, versi library yang dipakai).
5. Ringkas perubahan untuk user: file baru/berubah dan cara mengujinya manual.

## Yang tidak dikerjakan di MVP
OCR, tanda tangan, cloud/sinkron, folder terkunci, sensor area, paspor, billing, FTS, widget. Jangan dibuat walaupun terlihat mudah.
