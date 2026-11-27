# Tilas — Rencana Kerja & Progres

> Kerjakan **satu milestone per sesi**, berurutan. Jangan lompat. Setelah milestone selesai: centang item, isi "Catatan", jalankan gate, baru commit.
> Gate setiap milestone: `./gradlew build` hijau, test hijau, tidak ada string hardcode baru, tidak ada warna/ukuran hardcode di feature module.

Status: `[ ]` belum · `[~]` sedang · `[x]` selesai

---

## M0 — Fondasi proyek
- [x] Buat proyek dengan struktur modul sesuai SPEC §4 (`androidApp`, `iosApp` kosong, `shared`, `core/*`, `feature/*`, `build-logic`)
- [x] `gradle/libs.versions.toml` dengan versi stabil terbaru (AGP 9.x, Kotlin, Compose MP, KSP ≥ 2.3.1, Room, Koin, Navigation, Lifecycle, DataStore, Coil 3, kotlinx-*)
- [x] Convention plugins: `tilas.kmp.library`, `tilas.kmp.compose`, `tilas.kmp.feature`, `tilas.kmp.room`, `tilas.android.application` (DSL AGP 9: `kotlin { android { ... } }`)
- [x] `androidApp`: applicationId `com.aimcode.tilas`, minSdk 26, targetSdk terbaru yang diwajibkan Play, `MainActivity : AppCompatActivity` memanggil `App()` dari `shared`
- [x] Target iOS (`iosArm64`, `iosSimulatorArm64`) dideklarasikan di semua modul KMP. Tidak perlu di-build sekarang, tapi `commonMain` tidak boleh memakai API Android
- [x] `packaging.jniLibs.useLegacyPackaging = false`, R8 aktif di release
- [x] Manifest: **tanpa** INTERNET/CAMERA. Tambahkan `WRITE_EXTERNAL_STORAGE maxSdkVersion=28`
- [x] Gate 16 KB: build release + `zipalign -c -P 16 -v 4` lolos
- Catatan:
  - **Versi** (stabil terbaru, dicek di Maven Central/Google Maven 2026-11-26): Gradle 9.9.2, AGP 9.5.3, Kotlin 2.4.21, KSP 2.3.14, Compose MP 1.12.2, CMP Material3 1.9.0, Navigation 2.10.0, Lifecycle 2.11.0, Room 2.8.5, sqlite-bundled 2.7.1, DataStore 1.3.0, Koin 4.2.2, Coil 3.6.3, coroutines 1.11.0, datetime 0.8.0, serialization 1.13.0, okio 3.18.2, Turbine 1.2.1, AppCompat 1.8.0, activity-compose 1.13.0, ML Kit Document Scanner 16.0.0 (baru dipakai di M4).
  - **compileSdk 37, targetSdk 36.** Play mewajibkan target API 36 sejak 31 Agu 2026; AndroidX Compose 1.12 / Lifecycle 2.11 mewajibkan compileSdk ≥ 37. Lint `OldTargetApi` dimatikan dengan alasan ini. SPEC §2 sudah diperbarui.
  - **Material3 CMP 1.9.0**: CMP 1.12.2 merekomendasikan `material3 1.12.0-alpha03`, tapi aturan proyek = stabil. Ditinjau ulang di M1 kalau ada API M3 yang dibutuhkan.
  - Izin INTERNET/CAMERA dijaga task `verifyNoForbiddenPermissions<Variant>` (convention plugin) yang membaca manifest hasil merge dan ikut jalan di `assemble*`/`check`. Laporan: `androidApp/build/reports/permissions/`. Merged manifest release: hanya `WRITE_EXTERNAL_STORAGE` (+ izin internal `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` dari AndroidX).
  - `allowBackup=false` + `dataExtractionRules` exclude semua: data dokumen (mis. KTP) tidak ikut backup cloud/transfer perangkat.
  - Gate 16 KB lolos: `zipalign -c -P 16` OK dan semua `.so` (sqliteJni, datastore_shared_counter, graphics.path) punya LOAD align 0x4000 (`llvm-readelf`, NDK 28.2). APK release R8: 5,6 MB (belum ada ikon/font).
  - Release sementara ditandatangani debug key agar gate bisa jalan lokal; keystore rilis di M8. Lint `MissingApplicationIcon` dimatikan sampai ikon dibuat di M8.
  - iOS: target dideklarasikan + framework `Shared` + `MainViewController`; tidak bisa dikompilasi di Windows (belum diverifikasi). `iosApp/` baru berisi README.
  - Peringatan `KLIB loader: same unique_name` (savedstate, navigationevent, annotation, collection) berasal dari campuran artefak `org.jetbrains.androidx.*` dan `androidx.*` di ekosistem CMP; tidak berbahaya, dibiarkan.
  - `explicitApi()` aktif untuk semua modul `core:*`. Resource class i18n: `com.aimcode.tilas.core.i18n.Res` (public).

## M1 — Sistem desain, tema, bahasa, pengaturan
- [x] Font dibundel (lihat DESIGN §3) + `OFL.txt`
- [x] `Color.kt`, `Type.kt`, `Shape.kt`, `TilasTheme`, `LocalTilasTokens`, `HardShadow.kt` sesuai DESIGN
- [x] Semua komponen di DESIGN §5 + `@Preview` terang & gelap
- [x] `core:i18n`: strings EN (default) + ID, `LocaleController` Android (AppCompat) + stub iOS
- [x] `core:datastore` + `SettingsRepository`
- [x] `feature:settings`: tema (berlaku langsung), warna dinamis (Android 12+), bahasa, default kertas & ukuran file, tentang
- [x] Shell navigasi + bottom bar (Dokumen / Folder / Pengaturan) dengan layar placeholder
- Uji manual: ganti tema & bahasa tanpa crash, setelan bertahan setelah app ditutup, bahasa app muncul di Setelan Android 13+
  - Hasil (emulator API 36): ganti Gelap + Bahasa Indonesia langsung berlaku tanpa crash ✓; setelah force-stop & buka ulang tetap Gelap + Indonesia ✓; `locale_config` ter-generate (en-US, id) ✓, tapi tampilannya di Setelan sistem belum dicek manual.
- Catatan:
  - **Font**: TTF statis dari repo resmi pembuat font (ateliertriay/bricolage, tokotype/PlusJakartaSans, googlefonts/caveat). Bricolage memakai varian default (bukan 12pt/96pt). Lisensi digabung di `core/designsystem/.../composeResources/files/OFL.txt` dan bisa dibuka dari Pengaturan › Lisensi open source.
  - **Tema**: `TilasTheme(themeMode, dynamicColor)` + objek `TilasTheme.tokens / extraTypography / reducedMotion / isDark`. Tambahan di luar DESIGN: `LocalIsDarkTheme` (dipakai TilasSegmented), `LocalReducedMotion` (expect/actual; Android = skala animasi 0), `TilasShapeTokens` (pill, tombol 14, FAB 18, field 14, sheet atas 28), `FolderColor.colors()`. Warna ikon status/nav bar mengikuti tema app (`ApplySystemBarStyle`).
  - **Komponen tambahan** di designsystem (butuh untuk Pengaturan): `TilasCompactButton`, `TilasIconButton`, `SectionLabel`, `TilasRadioRow`, `TilasValueRow`, `TilasSwitchRow`, `TilasRowDivider`, ikon garis `TilasIcons` (dari path SVG mockup). Semua punya `@Preview` terang & gelap lewat `TilasPreview(dark)`.
  - Garis "tulisan" di atas kertas (thumbnail, ilustrasi empty state) selalu memakai ink palet terang karena kertas tetap terang di mode gelap (DESIGN §8).
  - **Bahasa**: sumber kebenaran = `LocaleController` (AppCompat), karena di Android 13+ bahasa bisa diganti dari Setelan sistem; pilihan juga disimpan ke DataStore `app_language` sesuai SPEC. `AppLocalesMetadataHolderService` + `generateLocaleConfig` + `resources.properties` (`unqualifiedResLocale=en-US`); `androidApp/res/values-id/strings.xml` ada supaya locale config mendeteksi `id`. iOS = stub.
  - Compose Resources tidak meng-unescape `'` seperti resource Android: tulis apostrof apa adanya di strings.xml.
  - **DataStore**: `SettingsDataSource` (kunci & default SPEC §6, enum tak dikenal → default, opacity watermark di-clamp 0,10–0,60). Test memakai DataStore in-memory karena rename file DataStore gagal-acak di filesystem Windows saat test host.
  - **Domain/Data**: `SettingsRepository` + 6 use case (`ObserveSettings`, `SetThemeMode`, `SetDynamicColor`, `SetAppLanguage`, `SetDefaultPaper`, `SetDefaultQuality`), `Result`/`AppError`/`DispatcherProvider`/`AppInfo` di core:common. Koin: `dataModule` (+`datastoreModule`), `domainModule`, `i18nModule`, `settingsModule`, dirakit di `initKoin()`. `core:domain` kini bergantung pada koin-core (Kotlin murni) untuk `domainModule`.
  - **Pengaturan**: tema (segmented), warna dari wallpaper (hanya Android 12+), bahasa (radio, "Saat ini: …"), kertas & ukuran file (dialog pilihan), contoh nama file (teks statis sampai FileNameFormatter di M2), versi (BuildConfig), lisensi (dialog OFL).
  - **Shell**: NavHost type-safe (`HomeRoute`, `FoldersRoute`, `SettingsRoute`) + `TilasBottomBar`; Beranda & Folder masih placeholder di `feature:documents` (diganti di M3). `App()` menunggu setelan pertama terbaca supaya tema tidak berkedip.
  - Test: 13 lolos (`SettingsViewModelTest` 7 dengan Turbine, `SettingsDataSourceTest` 3, `LanguageTagTest` 3). Release R8 6,7 MB, gate 16 KB tetap lolos.
  - `androidx.core` 1.19.1 ditambahkan ke catalog (WindowCompat, LocaleListCompat).

## M2 — Data & penyimpanan
- [x] Room KMP (entity, DAO, migrasi kosong, schema export) + `BundledSQLiteDriver`
- [x] `FileStore` (path SPEC §6), pembersihan `cacheDir/exports` saat start, cek ruang kosong
- [x] Repository Folder/Document/Page + mapper
- [x] `FileNameFormatter` + unit test (ID/EN, duplikat)
- [x] `FeatureGate` + `AllFreeFeatureGate` terdaftar di Koin
- [x] Test DAO (reorder transaksi, cascade delete)
- Catatan:
  - **Model** (`core:model`): semua tipe SPEC §6 + `PointF`. Waktu pakai `kotlin.time.Instant`, ID `kotlin.uuid.Uuid` lewat `IdGenerator` (`core:common`, bisa diganti di test).
  - **Room** 2.8.5 + sqlite-bundled 2.7.1: `TilasDatabase` v1, schema di `core/database/schemas/`, `TILAS_MIGRATIONS` masih kosong. DAO berupa interface; `PageDao.reorder` dan `deleteAndReindex` adalah `@Transaction`. Reorder menolak daftar ID yang tidak persis sama dengan halaman dokumen.
  - Pencarian `LIKE ... ESCAPE ''` pada judul dan nama folder; `%` dan `_` di-escape (`escapeLike`). Urutan nama memakai `COLLATE NOCASE`.
  - **Path halaman disimpan relatif terhadap `filesDir`** di database (sandbox iOS bisa pindah); model domain selalu memegang path absolut. Mapper ada di `core:data`, crop disimpan sebagai JSON (kotlinx-serialization). JSON rusak atau enum tak dikenal jatuh ke default, tidak crash.
  - **FileStore** (`core:storage`, okio 3.18.2): layout SPEC §6, `ensureFreeSpace()` → `AppError.StorageFull` di bawah 50 MB (Android `StatFs`, iOS `NSFileSystemFreeSize`). iOS: files = Documents, cache = Caches.
  - Pembersihan `cacheDir/exports` jalan **sekali per proses** dari `initKoin()` (bukan di ViewModel), supaya file yang sedang dibagikan tidak terhapus saat Activity dibuat ulang.
  - Use case baru: `GenerateDefaultTitleUseCase` (bahasa yang sudah di-resolve dikirim pemanggil, zona waktu dibaca saat dipakai), `ReorderPagesUseCase`, `ClearTemporaryExportsUseCase`. Use case Beranda dan scan menyusul di M3 dan M4.
  - **FeatureGate** di `core:billing` (`billingModule`), belum dipakai UI.
  - Test: 25 unit (`FileNameFormatterTest` 12, `FileStoreTest` 5, `MappersTest` 4, `GenerateDefaultTitleUseCaseTest` 3, `AllFreeFeatureGateTest` 1) + 8 instrumented `TilasDatabaseTest` (`:core:database:connectedAndroidDeviceTest`, lolos di emulator API 36). Cascade lolos dengan driver bundled, jadi `PRAGMA foreign_keys` aktif.
  - **16 KB**: `libsqliteJni.so` (baru dari sqlite-bundled) LOAD align 0x4000 di keempat ABI; zipalign `-P 16` lolos. Release 6,8 MB.
  - Library test: androidx.test runner 1.7.0, ext-junit 1.3.0, okio-fakefilesystem 3.18.2.
  - Belum teruji: Room di build release (R8). Database baru benar-benar dipakai UI di M3, cek lagi di sana.

## M3 — Beranda & folder
- [x] Daftar dokumen (LazyColumn, key), kartu sesuai mockup, badge halaman, pill folder
- [x] Pencarian (debounce 250 ms), chip folder, urutkan
- [x] Aksi dokumen: ganti nama, pindah folder, hapus (konfirmasi)
- [x] Tab Folder: buat/ganti nama/ganti warna/hapus
- [x] Empty state
- [x] ViewModel test (search, filter)
- Catatan:
  - **Beranda** (`feature:documents/home`):
    - Header logo + tombol Pengaturan, judul berstabilo, subjudul jumlah dokumen (plural).
    - Pencarian dengan debounce 250 ms; mengosongkan kolom langsung berlaku.
    - Chip "Semua · N", chip folder, dan "+ Folder". Folder baru dari Beranda langsung terpilih.
    - Urutan Terbaru / Nama A–Z disimpan ke DataStore (`sort_order`).
    - Meta kartu "N halaman · 26 Nov 2026". Ukuran file dan format ("PDF · 1,2 MB") baru tersedia setelah export di M6.
  - **Aksi dokumen:** bottom sheet Ganti nama / Pindah folder / Hapus. Judul dibersihkan dengan `FileNameFormatter.sanitize`; judul kosong ditolak.
    - Bagikan & Export menyusul di M6.
    - Ketuk kartu untuk membuka Editor menyusul di M5.
    - FAB Scan dan tombol Scan di empty state menyusul di M4, supaya tidak ada tombol mati.
  - **Tab Folder:** daftar dengan jumlah dokumen, buat (nama + warna), ganti nama, ganti warna, hapus dengan konfirmasi (dokumen pindah ke "Tanpa folder").
    - Ketuk folder membuka Beranda dengan filter folder itu (diteruskan lewat `TilasNavHost`).
    - Kalau folder terpilih dihapus, filter kembali ke "Semua".
  - **Domain:**
    - Use case baru: `ObserveDocuments`, `ObserveDocumentCount`, `RenameDocument`, `MoveDocument`, `DeleteDocument`, `ObserveFolders`, `CreateFolder`, `RenameFolder`, `SetFolderColor`, `DeleteFolder`, `SetSortOrder`.
    - `FolderNameRules`: nama dipangkas, tidak boleh kosong, maksimal 40 karakter.
  - **Designsystem:**
    - Komponen baru: `TilasActionRow`, `FolderPill`, `FolderSwatch`, `FolderColorPicker`, `TilasLogo`.
    - Ikon baru: Plus, Edit, Trash, FolderMove, Palette, Sort.
    - `TilasDialog` mendapat `confirmEnabled`.
  - **Perbaikan `TilasBottomSheet` (M1):** border digambar di dalam konten karena modifier `ModalBottomSheet` tidak ikut bergeser bersama sheet (sebelumnya muncul kotak di atas layar). Parameter `sheetState` (API experimental) tidak lagi diekspos.
  - **i18n:**
    - Plural `home_doc_count`, `home_page_count`, `folders_doc_count`.
    - `string-array month_short`, dipakai oleh `shortDate()` di `core:i18n`.
    - `common_delete`.
    - `home_subtitle_local` dan `settings_filename_example` dihapus.
  - **Pengaturan:** contoh nama file sekarang dihitung `FileNameFormatter` dari jam sekarang dan bahasa app (janji M1).
  - **Debug saja:** `androidApp/src/debug/DebugTools` mengisi data contoh kalau ada file penanda (`adb shell run-as com.aimcode.tilas touch files/seed_demo`). Build release memakai versi kosong.
  - Test: 57 unit total. Baru di M3: `HomeViewModelTest` 13 (debounce 250 ms, cari nama folder, filter + reset, urutan, ganti nama, pindah, hapus, buat folder, error), `FoldersViewModelTest` 3, `FolderNameRulesTest` 2, contoh nama file di Settings 1.
  - Diuji di emulator (API 36), debug dan release R8:
    - Cari lewat nama folder, pindah folder, buka folder dari tab Folder, hapus folder, buat folder di release.
    - Tampilan ID + gelap.
    - Room di build release kini terbukti jalan, menutup catatan M2.
  - Gate 16 KB tetap lolos (tidak ada `.so` baru). Release 7,2 MB.

## M4 — Scan
- [x] `core:scanner`: API umum, actual Android (ML Kit, `SCANNER_MODE_BASE`, JPEG), stub iOS
- [x] Sheet Pilih mode scan (Dokumen / Gambar / Kartu + chip jenis kartu)
- [x] Salin hasil ke storage internal segera, buat Document + Page, buat thumbnail
- [x] Penanganan gagal: dialog + fallback Photo Picker
- [x] Navigasi ke Editor (Dokumen/Gambar) atau Hasil kartu (Kartu)
- Uji manual: scan 1 halaman, 5 halaman, import dari galeri, batal di tengah
- Catatan:
  - **`core:scanner`:**
    - `rememberDocumentScanner` (ML Kit `SCANNER_MODE_BASE`, JPEG, import galeri di dalam scanner diizinkan; kartu dibatasi 2 halaman).
    - `rememberImagePicker` (Photo Picker, tanpa izin media).
    - iOS: stub yang mengembalikan `ScannerUnavailable`.
  - **Import** (`PageRepository.importPages`):
    - Setiap URI disalin byte-per-byte ke `_orig.jpg`, lalu dibuat `_proc.jpg` (sisi panjang ≤ 2480 px, JPEG 92) dan thumbnail (256 px, JPEG 80).
    - Orientasi EXIF diterapkan saat membuat `_proc`/thumbnail; `_orig` tidak pernah diubah.
    - Semua atau tidak sama sekali: kalau satu gambar gagal, file yang sudah dibuat dihapus. `CreateDocumentFromScanUseCase` juga menghapus dokumen yang baru dibuat.
    - Ruang < 50 MB → dialog "Penyimpanan hampir penuh".
  - **`ImageCodec`** di `core:storage` (SPEC §7.4) baru berisi salin, ukur, dan tulis versi kecil. Decode ke piksel untuk filter menyusul di M5. Versi iOS masih stub.
  - **Sheet scan** (`feature:scan`): `ScanFlowHost` dipasang sekali di atas NavHost dan dibuka dari FAB Beranda atau tombol Scan di empty state.
    - Folder yang sedang difilter di Beranda menjadi folder dokumen baru.
    - Mode, jenis kartu, dan folder disimpan di `SavedStateHandle`, karena scanner berjalan di proses lain dan app bisa dimatikan sistem.
    - Mode terakhir diingat selama app hidup.
  - **Gagal:**
    - Scanner tidak bisa dibuka → dialog "Scanner tidak tersedia" + "Pilih dari galeri".
    - Gambar tidak terbaca → dialog gagal.
    - Batal → tidak terjadi apa-apa.
    - Selama menyimpan, tampil dialog progres yang tidak bisa ditutup.
  - **Navigasi:**
    - `EditorRoute` dan `CardResultRoute` ditambahkan. Bottom bar disembunyikan di luar tab utama.
    - Ketuk kartu di Beranda membuka Editor atau Hasil kartu.
    - Editor baru berupa pratinjau halaman (pager + "Halaman X dari N"); alat edit datang di M5. Hasil kartu menampilkan sisi depan/belakang; crop ID-1 datang di M7.
  - **Izin:** ML Kit membawa `datatransport` (telemetri Google) yang menambah `INTERNET` dan `ACCESS_NETWORK_STATE`. Keduanya dibuang dengan `tools:node="remove"` dan dicatat di SPEC §13. Manifest final hanya berisi `WRITE_EXTERNAL_STORAGE` (≤ API 28).
  - **Designsystem:**
    - Komponen baru: `TilasOptionCard` (+ `OptionTagTone`), `TilasLabeledPanel`, `TilasProgressDialog`, `PagePreview`.
    - `TilasBottomSheet` mendapat aksi judul ("Batal").
  - **Domain:** use case baru `CreateDocumentFromScanUseCase`, `ObserveDocumentUseCase`, `ObservePagesUseCase`.
  - **Versi:** ML Kit Document Scanner 16.0.0, androidx.exifinterface 1.4.2 (murni Java, tanpa `.so`).
  - Test: 77 unit total. Baru di M4: `ScanViewModelTest` 9, `CreateDocumentFromScanUseCaseTest` 6, `ImageSizingTest` 4, Beranda (scan ke folder aktif + buka dokumen) 1.
  - **Diuji di emulator (API 36):**
    - Sheet sesuai mockup, termasuk panel jenis kartu.
    - Scanner ML Kit terbuka, tapi emulator tidak bisa mengunduh modul docscan ("Something went wrong"). Cancel kembali ke Beranda tanpa efek.
    - Dengan Play services dimatikan sementara: muncul dialog fallback → Photo Picker → 2 foto (salah satunya EXIF rotasi 90°) → Editor 2 halaman, keduanya tegak. Masuk folder Kantor.
    - Kartu SIM dari galeri → Hasil kartu, judul "SIM 27 Nov 2026 13.12".
    - **Belum diuji:** scan kamera sungguhan 1 dan 5 halaman. Perlu HP dengan Play services yang bisa mengunduh modul.
  - Gate 16 KB lolos (tidak ada `.so` baru). Release 7,3 MB.

## M5 — Editor halaman
- [x] Pratinjau + swipe antar halaman + indikator
- [x] Filter (4 jenis, unit test `ImageFilters`), "terapkan ke semua"
- [x] Putar, crop quad + perspektif, scan ulang halaman, hapus halaman
- [x] Strip halaman: drag-to-reorder, tambah halaman
- [x] Auto-save, progress kalau > 300 ms
- Uji manual: dokumen 20 halaman tetap lancar, tidak OOM
- Catatan:
  - **Pipeline gambar (`core:storage`, commonMain, tanpa library baru):**
    - `_orig` tidak pernah diubah. Setiap edit me-render ulang `_proc` (≤ 2480 px, JPEG 92) dan thumbnail (256 px, JPEG 80) dari `_orig`.
    - Urutan: decode (EXIF) → crop perspektif (homografi, sampling bilinear) → putar → filter.
    - Dokumen `CARD` dikunci ke rasio ID-1 saat crop.
    - Tulis ke `.tmp` lalu `atomicMove`. Satu `Mutex` membatasi render satu halaman sekaligus supaya memori aman.
  - **Filter:**
    - Abu-abu: luminans 0,299/0,587/0,114.
    - Tajam: stretch histogram 1–99% per kanal, lalu kontras ×1,25 dan saturasi ×1,3.
    - Hitam putih: adaptive threshold dengan rata-rata blok dari jumlah geser terpisah (baris `ShortArray` + satu akumulator kolom). Hasilnya sama dengan integral image, tapi memori ±3× lebih kecil dan tanpa risiko overflow `Int`.
    - Blok hitam putih mengikuti ukuran gambar (sisi pendek / 16, 31..127 px), ditambah ambang gelap absolut (luminans < 80 selalu hitam). Diubah setelah uji emulator: blok tetap 31 px membuat area gelap tebal jadi berongga.
  - **Koordinat crop** disimpan relatif terhadap `_orig` yang sudah dikoreksi EXIF. UI crop menampilkan `_orig` diputar `rotation`, lalu dikonversi bolak-balik (`CropGeometry`). Quad penuh disimpan sebagai `null`.
  - **Cache Coil:** file proses ditulis ulang di path yang sama, jadi kunci cache memori memakai `path#cacheKey`. Halaman memakai `filter|rotation|crop`, kartu Home memakai `updatedAt`.
  - **Scan ulang dan tambah halaman:**
    - Tombol "Ulangi" dan "+" diteruskan lewat `shared` ke `ScanFlowState.rescanPage` / `addPages`. `feature:editor` tidak bergantung pada `core:scanner` atau `feature:scan`.
    - Scan ulang membuat halaman dengan id baru di index yang sama (`PageDao.replace`), lalu file lama dihapus. Batas picker 1 untuk scan ulang.
  - **Editor:**
    - Dikunci (`isBusy`) selama proses. Dialog progress baru muncul setelah 300 ms.
    - "Terapkan ke semua" hanya me-render halaman yang filternya berbeda dan menampilkan "x dari n".
    - Setelah "+", editor lompat ke halaman baru pertama.
    - Back (tombol atas maupun back sistem/gesture) di mode crop membatalkan crop. Memakai `NavigationBackHandler` dari `org.jetbrains.androidx.navigationevent:navigationevent-compose` 1.1.0 (stabil terbaru, sudah ikut transitif lewat navigation-compose). `BackHandler` CMP sudah deprecated.
    - Area sentuh crop melebar 24 dp di sekeliling gambar (`CROP_OVERLAY_INSET`), supaya handle di sudut bisa disentuh penuh dan tidak jatuh di zona gesture back.
    - `NavigateBack` dikirim sekali saja walau halaman terakhir dihapus dan dokumen hilang bersamaan.
  - **Ditunda:**
    - Tombol "Simpan" di mockup ditunda ke M6 (belum ada layar Export), supaya tidak ada tombol mati.
    - `IosImageCodec.decode` / `encodeJpeg` masih stub.
  - **Test:**
    - `core:storage` 25: `ImageFilters` 8, `ImageTransforms` 8, `ImageSizing` 4, `FileStore` 5.
    - `core:domain` 18, termasuk `PageEditUseCasesTest` 7.
    - `feature:editor` 16: `EditorViewModelTest` 12, `CropGeometryTest` 4.
    - `feature:scan` 12.
  - **Uji emulator (API 36):**
    - Hitam putih, putar, crop perspektif, atur ulang crop, back di mode crop, hapus halaman, urut ulang, tambah halaman dan scan ulang lewat galeri (GMS dimatikan sementara).
    - 20 halaman: "Terapkan ke semua" 19 halaman ±21 detik (±1 dtk/halaman di emulator), tanpa OOM. Thumbnail dan pratinjau ikut diperbarui.
  - **Rilis:** `zipalign -c -P 16` lulus, tidak ada `.so` baru (tetap 12 file seperti M4).

## M6 — Simpan & bagikan
- [x] Sheet export: nama file (validasi), format, kertas, ukuran file + estimasi, watermark (default MATI), folder
- [x] `PdfWriter` (Kotlin murni di commonMain, JPEG disematkan; menggantikan `PdfDocument`, lihat Catatan) dengan ukuran kertas SPEC §7.5, orientasi otomatis
- [x] Export JPG/PNG multi-file
- [x] Watermark (diagonal & berulang) di PDF dan gambar, hanya saat export
- [x] Simpan: PDF → `Download/Tilas`, gambar → `Pictures/Tilas` (API 29+ MediaStore, 26–28 izin legacy)
- [x] Bagikan via FileProvider (single & multiple)
- [x] ViewModel test: watermark selalu mulai MATI, teks terakhir diingat
- Uji manual: buka PDF di Drive/Adobe, cetak A4 & F4 ukuran pas, file "Kecil" benar-benar kecil (**belum**, menunggu perangkat)
- Catatan:
  - **PDF writer sendiri (disetujui user, SPEC §7.5 diubah).** `PdfDocument` Android menyimpan ulang gambar tanpa JPEG, hasilnya ±10,6× lebih besar (diukur di perangkat), jadi preset "Kecil" tidak berarti. `core:storage/export/PdfWriter` menulis PDF 1.4 secara streaming: tiap halaman satu XObject `DCTDecode` (JPEG apa adanya), xref dan trailer standar. Watermark digambar ke piksel sebelum di-encode. Uji perangkat: ukuran PDF ≈ ukuran JPEG-nya.
  - **Android 8–9 (disetujui user, SPEC §7.5 diubah):** PDF dan gambar sama-sama memakai `WRITE_EXTERNAL_STORAGE` (maxSdk 28) yang diminta saat menekan Simpan, ditulis ke `Download/Tilas` / `Pictures/Tilas`, lalu media scanner. Tidak memakai SAF supaya alurnya sama dengan API 29+ (MediaStore + `IS_PENDING`).
  - Watermark: ukuran TILED 3,5% lebar halaman (SPEC sebelumnya tidak menyebut angka; ditambahkan). Untuk JPG/PNG ukuran dihitung dengan lebar acuan 595 pt. Teks DIAGONAL_CENTER yang panjang diperkecil sampai 85% diagonal. Font Plus Jakarta Sans Bold dari resource designsystem (`TilasFonts.watermarkFontUri()`), dirakit lewat `watermarkFontModule()` di `core:data` supaya `shared` tidak perlu bergantung ke `core:storage`.
  - Watermark tidak pernah disimpan nyala: setiap sheet dibuka switch MATI; teks, opacity, dan gaya diingat hanya setelah export yang memakai watermark berhasil.
  - Beranda: menu dokumen dapat "Bagikan" (langsung, pengaturan awal, tanpa watermark) dan "Ekspor" (buka sheet). Editor: tombol "Simpan" di top bar, nonaktif saat memproses atau ada crop yang belum diterapkan.
  - Ganti folder di sheet memindahkan dokumen saat Simpan/Bagikan (hanya kalau berubah).
  - Ukuran file desimal (1 KB = 1000 B) seperti pengelola file Android; pemisah desimal mengikuti bahasa (`1,2 MB` / `1.2 MB`).
  - Layout kartu (`cardLayout`) tetap `null`; kartu diekspor seperti dokumen biasa sampai M7.
  - SPEC juga dirapikan: §4 deskripsi `core:storage`, §7.4 hitam putih (blok mengikuti ukuran gambar + ambang gelap, dari M5), tabel izin §13.
  - iOS: `IosImageCodec.renderForExport` dan `IosExportGateway` masih stub (iOS belum di-build), tapi semua target iOS terkompilasi.
  - Library baru: tidak ada. `androidx.activity:activity-compose` 1.13.0 (sudah di katalog) dipakai `feature:export` androidMain untuk izin; `androidx.core` 1.19.1 dipakai `core:storage` (FileProvider).
  - **Test (host):** total 149 lulus. Baru: `ExportViewModelTest` 12, `ExportUseCasesTest` 3, `PdfWriterTest` 5, `PaperLayoutTest` 7, `FileSizeFormatterTest` 3. Device test `AndroidExportRenderTest` 3 lulus di HP fisik.
  - **Rilis:** `zipalign -c -P 16` lulus, tidak ada `.so` baru (tetap 12 file).

## M7 — Mode kartu
- [x] Auto-crop rasio ID-1 (toleransi ±12%) + unit test
- [x] Crop manual dengan rasio terkunci kalau di luar toleransi
- [x] Layar hasil: status sisi, pratinjau A4, tata letak atas-bawah/berdampingan, info privasi, tip CVV untuk debit/kredit
- [x] Lembar cetak ukuran asli (SPEC §7.6), lewati sisi belakang
- Uji manual: cetak, lalu ukur dengan penggaris (85,6 × 54 mm) (**belum**, menunggu perangkat; digabung dengan uji manual M6)
- Catatan:
  - **Geometri murni di `core:common/card`:** `IdCard` (rasio, toleransi, auto-crop tengah, ukuran 1012 × 638) dan `CardSheetLayout` (posisi kartu di A4 dalam point, asal kiri atas). Dipakai bersama oleh domain, data, dan UI pratinjau.
  - **Auto-crop:** `AutoCropCardPagesUseCase` dipanggil setelah scan dokumen kartu baru, tambah sisi, dan scan ulang sisi. Halaman di luar toleransi dibiarkan `crop == null` = "perlu dipotong", lalu layar hasil membuka crop manual otomatis (sekali per halaman).
  - **Crop manual:** bingkai persegi panjang tegak dengan rasio terkunci (geser, ubah ukuran dari sudut lewat proyeksi diagonal, tombol "Putar bingkai" untuk kartu vertikal). Bukan quad bebas, karena hasil ML Kit sudah dikoreksi perspektif. `CropCardSideUseCase` menyimpan bingkai seluas gambar apa adanya (tidak di-`null`-kan seperti crop dokumen).
  - **Render kartu:** `_proc` kartu selalu tepat 1012 × 638 (vertikal 638 × 1012), termasuk diperbesar (`warpPerspective(exactSize)`).
  - **Lembar cetak dan export (disetujui user, SPEC §7.6 diubah):**
    - Sheet Export kartu menampilkan pilihan tata letak sebagai ganti kertas; kartu selalu A4.
    - PDF = satu halaman dengan satu JPEG per kartu (`PdfWriter.addJpegPage(page, List<PlacedJpeg>)`).
    - JPG/PNG = satu gambar lembar A4 (`ImageCodec.renderCardSheet`), bukan satu file per sisi.
    - Watermark per kartu, relatif ke lebar kartu (acuan 595 pt), supaya tetap terbaca di kartu kecil.
    - Perkiraan ukuran kartu dihitung dengan render sungguhan per preset (paling banyak 2 kartu).
  - **Lewati sisi belakang:** tile belakang "Dilewati · ketuk untuk tambah" membuka scanner dengan batas 1 halaman (`ScanAction.AddPages(maxPages = 1)`, disimpan di `SavedStateHandle`).
  - **Disederhanakan dari mockup:** baris chip jenis kartu di layar hasil tidak dibuat (jenis sudah dipilih di sheet scan).
  - Designsystem baru: `CardSideStatus`, `PaperSheetPreview`, `TilasNotice`, `CardCropOverlay`; ikon `Lock` dan `Info`.
  - iOS: `IosImageCodec.renderCardSheet` masih stub, semua target iOS terkompilasi.
  - Library baru: tidak ada.
  - **Test (host):** total 177 lulus. Baru: `IdCardTest` 8, `CardFrameGeometryTest` 6, `CardResultViewModelTest` 6, auto-crop di `CreateDocumentFromScanUseCaseTest` 3, `ImageTransforms` exact size 1, `PdfWriter` banyak gambar 1, `ExportViewModelTest` kartu 2, scan sisi belakang 1.
  - **Rilis:** `zipalign -c -P 16` lulus, tidak ada `.so` baru (tetap 12 file). Release 7,8 MB.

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
