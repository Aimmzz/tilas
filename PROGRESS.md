# Tilas — Rencana Kerja & Progres

> Kerjakan **satu milestone per sesi**, berurutan. Jangan lompat. Setelah milestone selesai: centang item, isi "Catatan", jalankan gate, baru commit.
> Gate setiap milestone: `./gradlew build` hijau, test hijau, tidak ada string hardcode baru, tidak ada warna/ukuran hardcode di feature module.

Status: `[ ]` belum · `[~]` sedang · `[x]` selesai

---

## M0 — Fondasi proyek
- [ ] Buat proyek dengan struktur modul sesuai SPEC §4 (`androidApp`, `iosApp` kosong, `shared`, `core/*`, `feature/*`, `build-logic`)
- [ ] `gradle/libs.versions.toml` dengan versi stabil terbaru (AGP 9.x, Kotlin, Compose MP, KSP ≥ 2.3.1, Room, Koin, Navigation, Lifecycle, DataStore, Coil 3, kotlinx-*)
- [ ] Convention plugins: `tilas.kmp.library`, `tilas.kmp.compose`, `tilas.kmp.feature`, `tilas.kmp.room`, `tilas.android.application` (DSL AGP 9: `kotlin { android { ... } }`)
- [ ] `androidApp`: applicationId `com.aimcode.tilas`, minSdk 26, targetSdk terbaru yang diwajibkan Play, `MainActivity : AppCompatActivity` memanggil `App()` dari `shared`
- [ ] Target iOS (`iosArm64`, `iosSimulatorArm64`) dideklarasikan di semua modul KMP. Tidak perlu di-build sekarang, tapi `commonMain` tidak boleh memakai API Android
- [ ] `packaging.jniLibs.useLegacyPackaging = false`, R8 aktif di release
- [ ] Manifest: **tanpa** INTERNET/CAMERA. Tambahkan `WRITE_EXTERNAL_STORAGE maxSdkVersion=28`
- [ ] Gate 16 KB: build release + `zipalign -c -P 16 -v 4` lolos
- Catatan:

## M1 — Sistem desain, tema, bahasa, pengaturan
- [ ] Font dibundel (lihat DESIGN §3) + `OFL.txt`
- [ ] `Color.kt`, `Type.kt`, `Shape.kt`, `TilasTheme`, `LocalTilasTokens`, `HardShadow.kt` sesuai DESIGN
- [ ] Semua komponen di DESIGN §5 + `@Preview` terang & gelap
- [ ] `core:i18n`: strings EN (default) + ID, `LocaleController` Android (AppCompat) + stub iOS
- [ ] `core:datastore` + `SettingsRepository`
- [ ] `feature:settings`: tema (berlaku langsung), warna dinamis (Android 12+), bahasa, default kertas & ukuran file, tentang
- [ ] Shell navigasi + bottom bar (Dokumen / Folder / Pengaturan) dengan layar placeholder
- Uji manual: ganti tema & bahasa tanpa crash, setelan bertahan setelah app ditutup, bahasa app muncul di Setelan Android 13+
- Catatan:

## M2 — Data & penyimpanan
- [ ] Room KMP (entity, DAO, migrasi kosong, schema export) + `BundledSQLiteDriver`
- [ ] `FileStore` (path SPEC §6), pembersihan `cacheDir/exports` saat start, cek ruang kosong
- [ ] Repository Folder/Document/Page + mapper
- [ ] `FileNameFormatter` + unit test (ID/EN, duplikat)
- [ ] `FeatureGate` + `AllFreeFeatureGate` terdaftar di Koin
- [ ] Test DAO (reorder transaksi, cascade delete)
- Catatan:

## M3 — Beranda & folder
- [ ] Daftar dokumen (LazyColumn, key), kartu sesuai mockup, badge halaman, pill folder
- [ ] Pencarian (debounce 250 ms), chip folder, urutkan
- [ ] Aksi dokumen: ganti nama, pindah folder, hapus (konfirmasi)
- [ ] Tab Folder: buat/ganti nama/ganti warna/hapus
- [ ] Empty state
- [ ] ViewModel test (search, filter)
- Catatan:

## M4 — Scan
- [ ] `core:scanner`: API umum, actual Android (ML Kit, `SCANNER_MODE_BASE`, JPEG), stub iOS
- [ ] Sheet Pilih mode scan (Dokumen / Gambar / Kartu + chip jenis kartu)
- [ ] Salin hasil ke storage internal segera, buat Document + Page, buat thumbnail
- [ ] Penanganan gagal: dialog + fallback Photo Picker
- [ ] Navigasi ke Editor (Dokumen/Gambar) atau Hasil kartu (Kartu)
- Uji manual: scan 1 halaman, 5 halaman, import dari galeri, batal di tengah
- Catatan:

## M5 — Editor halaman
- [ ] Pratinjau + swipe antar halaman + indikator
- [ ] Filter (4 jenis, unit test `ImageFilters`), "terapkan ke semua"
- [ ] Putar, crop quad + perspektif, scan ulang halaman, hapus halaman
- [ ] Strip halaman: drag-to-reorder, tambah halaman
- [ ] Auto-save, progress kalau > 300 ms
- Uji manual: dokumen 20 halaman tetap lancar, tidak OOM
- Catatan:

## M6 — Simpan & bagikan
- [ ] Sheet export: nama file (validasi), format, kertas, ukuran file + estimasi, watermark (default MATI), folder
- [ ] `PdfWriter` Android (`PdfDocument`) dengan ukuran kertas SPEC §7.5, orientasi otomatis
- [ ] Export JPG/PNG multi-file
- [ ] Watermark (diagonal & berulang) di PDF dan gambar, hanya saat export
- [ ] Simpan: PDF → `Download/Tilas`, gambar → `Pictures/Tilas` (API 29+ MediaStore, 26–28 SAF/izin legacy)
- [ ] Bagikan via FileProvider (single & multiple)
- [ ] ViewModel test: watermark selalu mulai MATI, teks terakhir diingat
- Uji manual: buka PDF di Drive/Adobe, cetak A4 & F4 ukuran pas, file "Kecil" benar-benar kecil
- Catatan:

## M7 — Mode kartu
- [ ] Auto-crop rasio ID-1 (toleransi ±12%) + unit test
- [ ] Crop manual dengan rasio terkunci kalau di luar toleransi
- [ ] Layar hasil: status sisi, pratinjau A4, tata letak atas-bawah/berdampingan, info privasi, tip CVV untuk debit/kredit
- [ ] Lembar cetak ukuran asli (SPEC §7.6), lewati sisi belakang
- Uji manual: cetak, lalu ukur dengan penggaris (85,6 × 54 mm)
- Catatan:

## M8 — Polesan & rilis
- [ ] Aksesibilitas: contentDescription, target 48 dp, font scale 200%, TalkBack di alur utama
- [ ] Reduced motion
- [ ] Ikon app (adaptive + monochrome), splash
- [ ] R8 release diuji, ukuran APK/AAB dicatat
- [ ] Gate 16 KB final + uji di emulator 16 KB
- [ ] Halaman lisensi open source
- Catatan:

## Fase berikutnya (belum dikerjakan)
- iOS: build & uji di Mac, actual VisionKit, `PdfWriter` iOS, `LocaleController` iOS
- Fitur Pro (lewat `FeatureGate`): OCR, tanda tangan, folder terkunci, sensor area, backup
