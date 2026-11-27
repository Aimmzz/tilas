# Tilas — Spesifikasi Produk & Teknis (MVP)

> Dokumen sumber kebenaran untuk membangun Tilas. Kalau ada yang bertentangan dengan dokumen lain, dokumen ini yang menang, kecuali `CLAUDE.md` menyebut aturan keras.
> Mockup visual: https://claude.ai/artifact/Gzk31mRLRfRmiHjhnqMyHE
> Token desain lengkap: `docs/DESIGN.md`. Urutan kerja: `docs/PROGRESS.md`.

---

## 1. Ringkasan produk

**Tilas** adalah aplikasi scanner dokumen yang cepat, rapi, dan jujur: **tanpa iklan, tanpa watermark paksa, tanpa login, semua data di HP.**

Masalah yang diselesaikan (dari app sejenis): iklan, watermark wajib, lambat, paywall untuk fitur dasar.

Prinsip produk:
1. **Fitur dasar selalu gratis**: scan, edit, export PDF/JPG, kompres, folder, mode kartu. Tidak pernah dikunci `FeatureGate`.
2. **Watermark opsional**: default MATI di setiap export. Pengguna yang menyalakan sendiri (mis. menandai salinan KTP).
3. **Lokal & privat**: tidak ada akun, tidak ada analytics, tidak ada SDK iklan, **tidak ada izin `INTERNET`** di MVP.
4. **Cepat**: dari tap Scan sampai PDF tersimpan ≤ 4 langkah.

Identitas:
- Nama app: **Tilas** (dari "napak tilas": menyimpan jejak dokumen)
- Package / applicationId: `com.aimcode.tilas`
- Bahasa: Indonesia & Inggris. Default ikut bahasa HP, fallback **Inggris** untuk bahasa lain. Bisa diganti dari dalam app.

---

## 2. Platform & batasan teknis

| Hal | Keputusan |
|---|---|
| UI | Compose Multiplatform (UI bersama Android + iOS) |
| Target | Android (dibangun & dirilis sekarang), iOS (kode disiapkan, **belum di-build**; tidak boleh ada kode yang memblokir iOS) |
| Android minSdk | **26** |
| Android targetSdk | Level yang diwajibkan Google Play saat ini: **36** (wajib sejak 31 Agu 2026). Naikkan saat Play menaikkan syarat. |
| Android compileSdk | **37**, minimal yang diwajibkan dependency AndroidX (Compose 1.12, Lifecycle 2.11). Boleh lebih tinggi dari targetSdk. |
| 16 KB page size | **Wajib lolos.** Lihat §12 |
| AGP | 9.x: modul app Android terpisah (`androidApp`), modul KMP pakai `com.android.kotlin.multiplatform.library` |
| Gradle / JDK | Gradle 9.1+, JDK 17+ |
| KSP | ≥ 2.3.1 (syarat AGP 9) |
| Arsitektur | Clean Architecture + MVVM, multi-module |

---

## 3. Stack library

Gunakan **versi stabil terbaru** saat setup. Kunci semuanya di `gradle/libs.versions.toml`. Jangan menebak versi: cek rilis resmi.

| Kebutuhan | Library |
|---|---|
| UI | Compose Multiplatform + Material 3 (`org.jetbrains.compose.material3`) |
| Navigasi | `org.jetbrains.androidx.navigation:navigation-compose` (route type-safe dengan `@Serializable`); back handler di layar memakai `org.jetbrains.androidx.navigationevent:navigationevent-compose` (`NavigationBackHandler`) |
| ViewModel | `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose` |
| DI | Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`) |
| Database | Room KMP (`androidx.room` runtime + compiler via KSP) + `androidx.sqlite:sqlite-bundled` |
| Preferensi | DataStore Preferences KMP (`androidx.datastore:datastore-preferences-core`) + okio path |
| Async | kotlinx-coroutines |
| Waktu | kotlinx-datetime |
| Serialisasi | kotlinx-serialization (route nav + `CropQuad` ke JSON) |
| Gambar di UI | Coil 3 (KMP) untuk thumbnail dari path file |
| Scanner Android | ML Kit Document Scanner `com.google.android.gms:play-services-mlkit-document-scanner` |
| Scanner iOS | VisionKit `VNDocumentCameraViewController` (lewat interop UIKit) |
| Resource & string | Compose Multiplatform Resources (`composeResources`) |
| Bahasa Android | `androidx.appcompat` (per-app language via `AppCompatDelegate`) |
| Splash Android | `androidx.core:core-splashscreen` |
| Daftar lisensi | Plugin Gradle AboutLibraries (`com.mikepenz.aboutlibraries.plugin.android`, `offlineMode`) membuat `R.raw.aboutlibraries` saat build. JSON dibaca sendiri dengan kotlinx-serialization di `core:data` (tanpa library runtime AboutLibraries). |
| Test | kotlin-test, kotlinx-coroutines-test, Turbine |

**Dilarang**: SDK iklan, Firebase Analytics/Crashlytics, OpenCV (MVP tidak butuh native lib tambahan), Hilt (tidak KMP), library downloadable fonts.

---

## 4. Struktur modul

```
tilas/
├── androidApp/                 # com.android.application — MainActivity (AppCompatActivity), Application, manifest, ikon, FileProvider
├── iosApp/                     # proyek Xcode (disiapkan, belum di-build)
├── shared/                     # KMP: App() root composable, NavHost, inisialisasi Koin, MainViewController (iOS)
├── core/
│   ├── model/                  # data class domain murni (tanpa dependency Android/Compose)
│   ├── common/                 # Result/AppError, DispatcherProvider, FileNameFormatter, util waktu
│   ├── domain/                 # interface repository + use case
│   ├── database/               # Room KMP: entity, DAO, TilasDatabase, builder expect/actual
│   ├── datastore/              # SettingsDataSource (DataStore) expect/actual path
│   ├── storage/                # FileStore, ImageCodec (expect/actual), ImageFilters (common), PdfWriter (common), ExportGateway (expect/actual: simpan, bagikan, buka)
│   ├── scanner/                # DocumentScanner API (common) + ML Kit (android) + VisionKit (ios)
│   ├── data/                   # implementasi repository (gabung database + storage + datastore)
│   ├── i18n/                   # composeResources strings (en, id) + LocaleController expect/actual
│   ├── billing/                # FeatureGate + PremiumFeature + AllFreeFeatureGate (kosong)
│   └── designsystem/           # TilasTheme, ColorScheme, Typography, font, token tambahan, komponen
├── feature/
│   ├── documents/              # Beranda, pencarian, filter folder, kelola folder, aksi dokumen
│   ├── scan/                   # Sheet pilih mode, peluncur scanner, hasil mode kartu
│   ├── editor/                 # Editor halaman: crop, putar, filter, urutkan, hapus, tambah
│   ├── export/                 # Sheet simpan & bagikan: format, kertas, kompres, watermark, folder
│   └── settings/               # Tema, warna dinamis, bahasa, default dokumen, tentang
└── build-logic/                # convention plugins (DSL AGP 9, bukan BaseExtension)
```

### Aturan dependency (WAJIB)

```
androidApp ─► shared ─► feature:* ─► core:domain ─► core:model
                    │              └► core:designsystem, core:i18n, core:common, core:billing
                    └► core:data ─► core:database, core:datastore, core:storage, core:scanner, core:domain
```

- `feature:*` **tidak boleh** bergantung pada `core:data`, `core:database`, `core:datastore`, atau `core:storage`. Feature hanya tahu interface di `core:domain`.
  - Pengecualian: `feature:scan` boleh memakai `core:scanner` untuk composable peluncur scanner (UI-bound).
- `feature:*` tidak boleh saling bergantung. Navigasi antar-feature diatur di `shared`.
- `core:model` dan `core:domain` bebas dari Android, Compose, dan Room.
- Wiring Koin dilakukan di `shared` (`initKoin()`), dipanggil dari `androidApp` dan `MainViewController` iOS.

### Convention plugins (build-logic)

- `tilas.kmp.library`: kotlin multiplatform + `com.android.kotlin.multiplatform.library`, target `android`, `iosArm64`, `iosSimulatorArm64`, minSdk 26, compileSdk dari catalog
- `tilas.kmp.compose`: tambah compose multiplatform + compose compiler + `androidResources { enable = true }`
- `tilas.kmp.feature`: = library + compose + dependency standar feature (designsystem, i18n, domain, model, common, koin-compose-viewmodel, navigation)
- `tilas.kmp.room`: plugin Room + KSP untuk `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`; `room { schemaDirectory("$projectDir/schemas") }`
- `tilas.android.application`: untuk `androidApp`

---

## 5. Arsitektur per layer

### Domain (`core:domain`)
- Interface: `DocumentRepository`, `FolderRepository`, `PageRepository`, `SettingsRepository`, `ExportRepository`
- Use case: satu kelas satu aksi, `operator fun invoke`. Contoh: `ObserveDocumentsUseCase`, `CreateDocumentFromScanUseCase`, `ApplyPageFilterUseCase`, `ReorderPagesUseCase`, `ExportDocumentUseCase`, `BuildCardSheetUseCase`, `SearchDocumentsUseCase`, `GenerateDefaultTitleUseCase`
- Error: `sealed interface AppError` (`StorageFull`, `ScannerUnavailable`, `ScanCancelled`, `FileMissing`, `Unknown`) dibungkus `Result<T, AppError>` milik sendiri di `core:common`

### Data (`core:data`)
- Implementasi repository. Semua I/O di `DispatcherProvider.io`, proses gambar di `DispatcherProvider.default`.
- Mapper entity ↔ model ada di sini.

### Presentation (`feature:*`) — MVVM
Setiap layar punya:
- `XxxUiState` (data class immutable, default value aman)
- `XxxAction` (sealed interface: input dari UI)
- `XxxEffect` (sealed interface: event sekali jalan, mis. navigasi, snackbar, buka share sheet)
- `XxxViewModel`: `val state: StateFlow<XxxUiState>`, `val effects: Flow<XxxEffect>` (Channel), `fun onAction(action: XxxAction)`
- `XxxRoute` (ambil ViewModel via `koinViewModel()`, collect state/effect) dan `XxxScreen` (stateless, menerima state + `onAction`, punya `@Preview`)

---

## 6. Model data

### Model domain (`core:model`)

```kotlin
enum class DocumentType { DOCUMENT, IMAGE, CARD }
enum class CardType { KTP, SIM, DEBIT_CREDIT, NPWP, OTHER }
enum class PageFilter { ORIGINAL, GRAYSCALE, BLACK_WHITE, SHARP }
enum class FolderColor { PRIMARY, SECONDARY, TERTIARY, EMERALD }
enum class PaperSize { A4, F4, LETTER, FIT_IMAGE }
enum class Quality { SMALL, MEDIUM, ORIGINAL }
enum class ExportFormat { PDF, JPG, PNG }
enum class CardLayout { STACKED, SIDE_BY_SIDE }
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppLanguage { SYSTEM, INDONESIAN, ENGLISH }
enum class WatermarkStyle { DIAGONAL_CENTER, TILED }

data class Folder(val id: String, val name: String, val color: FolderColor, val createdAt: Instant, val documentCount: Int)
data class Document(
    val id: String, val title: String, val type: DocumentType, val cardType: CardType?,
    val folderId: String?, val pageCount: Int, val coverThumbPath: String?,
    val createdAt: Instant, val updatedAt: Instant,
)
data class CropQuad(val tl: PointF, val tr: PointF, val br: PointF, val bl: PointF) // nilai 0..1 relatif ke gambar asli
data class Page(
    val id: String, val documentId: String, val index: Int,
    val originalPath: String, val processedPath: String, val thumbPath: String,
    val filter: PageFilter, val rotation: Int /* 0,90,180,270 */, val crop: CropQuad?,
    val widthPx: Int, val heightPx: Int,
)
data class WatermarkOptions(val text: String, val opacity: Float /* 0.10–0.60, default 0.25 */, val style: WatermarkStyle)
data class ExportRequest(
    val documentId: String, val fileName: String, val format: ExportFormat,
    val paperSize: PaperSize, val quality: Quality, val watermark: WatermarkOptions?, // null = tanpa watermark (default)
    val cardLayout: CardLayout?,
)
```

ID memakai UUID string (`kotlin.uuid.Uuid`).

### Room (`core:database`)
- `FolderEntity(id PK, name, color, createdAt, sortOrder)`
- `DocumentEntity(id PK, title, type, cardType?, folderId? FK→folders ON DELETE SET NULL, createdAt, updatedAt, lastExportPath?)` + index `folderId`, `updatedAt`
- `PageEntity(id PK, documentId FK→documents ON DELETE CASCADE, pageIndex, originalPath, processedPath, thumbPath, filter, rotation, cropJson?, widthPx, heightPx)` + index `(documentId, pageIndex)`
- DAO pakai `Flow` untuk observasi dan `suspend` untuk tulis. Reorder halaman dalam satu `@Transaction`.
- Pencarian MVP: `LIKE '%q%'` pada `documents.title` dan `folders.name` (case-insensitive). FTS ditunda.
- `exportSchema = true`, migrasi eksplisit mulai versi 2.
- Builder: `Room.databaseBuilder<TilasDatabase>(...)`, `.setDriver(BundledSQLiteDriver())`, `.setQueryCoroutineContext(Dispatchers.IO)`, dengan `@ConstructedBy(TilasDatabaseConstructor::class)` dan `expect object TilasDatabaseConstructor : RoomDatabaseConstructor<TilasDatabase>`.

### Settings (DataStore)
| Kunci | Tipe | Default |
|---|---|---|
| `theme_mode` | ThemeMode | SYSTEM |
| `dynamic_color` | Boolean | **false** |
| `app_language` | AppLanguage | SYSTEM |
| `default_paper` | PaperSize | A4 |
| `default_quality` | Quality | MEDIUM |
| `last_watermark_text` | String | "" |
| `last_watermark_opacity` | Float | 0.25 |
| `last_watermark_style` | WatermarkStyle | DIAGONAL_CENTER |
| `sort_order` | enum (DATE_DESC, NAME_ASC) | DATE_DESC |

Catatan: **status nyala/mati watermark tidak disimpan**. Setiap export dimulai dengan watermark MATI. Yang diingat hanya teks, opacity, dan gaya terakhir.

### Penyimpanan file (internal storage app)
```
filesDir/documents/{documentId}/pages/{pageId}_orig.jpg   # hasil scanner, tidak pernah ditimpa
filesDir/documents/{documentId}/pages/{pageId}_proc.jpg   # hasil filter + rotasi + crop
filesDir/documents/{documentId}/thumbs/{pageId}.jpg       # sisi panjang 256 px
cacheDir/exports/{namaFile}.pdf|jpg|png                     # hasil export sementara untuk share, dibersihkan saat app start
```
- Hapus dokumen = hapus baris Room + folder `documents/{id}` (repository yang mengurus keduanya, file dulu baru DB tidak masalah asalkan idempoten).
- Sebelum menulis, cek ruang kosong. Kalau kurang dari 50 MB, kembalikan `AppError.StorageFull`.

---

## 7. Fitur MVP & perilaku detail

### 7.1 Beranda (`feature:documents`) — mockup "1. Beranda"
- Header: logo + "Tilas", tombol Pengaturan.
- Judul "Dokumen kamu" dengan highlight stabilo pada kata "Dokumen". Subjudul berisi jumlah dokumen + "tersimpan di HP ini".
- Kolom pencarian (debounce 250 ms) mencari judul & nama folder.
- Chip folder horizontal: "Semua · N" + tiap folder (warna sesuai `FolderColor`) + chip "+ Folder".
- Daftar dokumen: kartu dengan thumbnail halaman 1, badge jumlah halaman, judul (1 baris, ellipsis), meta ("3 halaman · PDF · 1,2 MB" atau tanggal), pill folder, tombol opsi (⋮).
- Opsi dokumen: Ganti nama, Pindah folder, Bagikan, Export, Hapus (dialog konfirmasi).
- Urutkan: Terbaru / Nama A–Z.
- FAB "Scan" (saffron) membuka sheet Pilih mode scan.
- Bottom navigation: Dokumen, Folder, Pengaturan.
- Empty state: ilustrasi garis sederhana + teks Caveat "Belum ada dokumen. Yuk scan yang pertama!" + tombol Scan.
- Tab Folder: daftar folder (buat, ganti nama, ganti warna, hapus → dokumen pindah ke "Tanpa folder").

### 7.2 Pilih mode scan (`feature:scan`) — mockup "0. Pilih mode scan"
Bottom sheet dengan 3 opsi radio:
| Mode | Hasil | Konfigurasi scanner |
|---|---|---|
| **Dokumen** | Dokumen multi-halaman, default export PDF | pageLimit 0 (tanpa batas), import galeri diizinkan |
| **Gambar** | Dokumen bertipe IMAGE, default export JPG, bisa simpan ke galeri | pageLimit 0, import galeri diizinkan |
| **Kartu** | Dokumen bertipe CARD, 2 sisi, auto-crop rasio ID-1 | pageLimit **2**, import galeri diizinkan |

Saat mode Kartu dipilih, muncul chip jenis kartu: KTP, SIM, Debit/Kredit, NPWP, Lainnya. Jenis hanya untuk label & judul, karena ukurannya sama (ID-1). Tombol "Mulai scan".

### 7.3 Scanner (`core:scanner`)
API umum:
```kotlin
data class ScanConfig(val pageLimit: Int, val allowGalleryImport: Boolean)
data class ScannedPage(val uri: String, val widthPx: Int, val heightPx: Int)
sealed interface ScanResult { data class Success(val pages: List<ScannedPage>) : ScanResult; data object Cancelled : ScanResult; data class Failed(val error: AppError) : ScanResult }

@Composable expect fun rememberDocumentScanner(onResult: (ScanResult) -> Unit): DocumentScannerLauncher
interface DocumentScannerLauncher { fun launch(config: ScanConfig) }
```
Android (ML Kit):
- `GmsDocumentScannerOptions.Builder()`: `setGalleryImportAllowed(true)`, `setPageLimit(...)` (lewati kalau 0), `setResultFormats(RESULT_FORMAT_JPEG)`, **`setScannerMode(SCANNER_MODE_BASE)`** (filter dibuat sendiri di editor, jadi jangan ada dua UI filter)
- `GmsDocumentScanning.getClient(options).getStartScanIntent(activity)` → `IntentSender` → `rememberLauncherForActivityResult(StartIntentSenderForResult())`
- Hasil: `GmsDocumentScanningResult.fromActivityResultIntent(data)?.pages` → salin tiap `imageUri` ke `_orig.jpg` di storage internal **segera** (URI ML Kit bersifat sementara)
- Gagal (perangkat tidak didukung, Play services tidak ada, RAM kurang) → `AppError.ScannerUnavailable`. UI menampilkan dialog dengan opsi "Pilih dari galeri" (Photo Picker, tanpa deteksi tepi, lalu masuk editor untuk crop manual)

iOS (VisionKit): `VNDocumentCameraViewController` lewat `UIKitViewController`. Implementasi boleh berupa stub yang mengembalikan `ScannerUnavailable` sampai fase iOS, **asal compile**.

Judul default dokumen baru: `"Scan d MMM yyyy HH.mm"` (contoh `Scan 26 Nov 2026 16.33`). Singkatan bulan sesuai bahasa app (ID: Jan Feb Mar Apr Mei Jun Jul Agu Sep Okt Nov Des; EN: Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec). Mode kartu: `"KTP 26 Nov 2026 16.33"` (prefix sesuai jenis kartu). Kalau nama sudah ada, tambahkan " (2)", " (3)", dst. Logika ini ada di `FileNameFormatter` (common, wajib unit test).

### 7.4 Editor halaman (`feature:editor`) — mockup "2. Editor halaman"
- Top bar: kembali, judul (ketuk untuk ganti nama), tombol "Simpan" → buka sheet Export.
- Pratinjau halaman aktif + indikator "Halaman X dari N". Geser kiri/kanan untuk pindah halaman.
- Toolbar: **Potong** (crop quad 4 titik + koreksi perspektif; di dokumen CARD rasio terkunci ID-1), **Putar** (90° searah jarum jam), **Filter**, **Ulangi** (scan ulang halaman ini), **Hapus** (konfirmasi; dokumen tanpa halaman ikut terhapus).
- Strip filter: Asli, Abu-abu, Hitam putih, Tajam. Pratinjau langsung, diterapkan per halaman. Ada opsi "Terapkan ke semua halaman".
- Strip halaman: thumbnail bernomor. **Tahan & geser untuk mengurutkan.** Tombol "+" untuk menambah halaman (memanggil scanner dengan config mode dokumen).
- Setiap perubahan disimpan otomatis (tidak ada "unsaved changes").

Pemrosesan gambar:
- `ImageCodec` (expect/actual): decode file → `RgbaImage(width, height, pixels: IntArray)` dengan downsample sampai sisi panjang **≤ 2480 px**, encode ke JPEG/PNG dengan kualitas tertentu.
- `ImageFilters` (commonMain, Kotlin murni, wajib unit test):
  - ORIGINAL: tanpa perubahan
  - GRAYSCALE: luminance `0.299R + 0.587G + 0.114B`
  - BLACK_WHITE: grayscale → adaptive threshold (mean blok persegi, sisi = sisi pendek gambar / 16 dibatasi 31..127 px, offset C=10) + ambang gelap absolut (luminans < 80 selalu hitam)
  - SHARP: kontras +25%, saturasi +30%, white-balance sederhana (stretch histogram per kanal 1%–99%)
- Rotasi & crop/perspektif: transformasi di commonMain (bilinear sampling). Android boleh memakai `Matrix.setPolyToPoly` di actual demi kecepatan.
- Proses satu halaman sekaligus di `Dispatchers.Default`. Tampilkan progress kalau lebih dari 300 ms.

### 7.5 Simpan & bagikan (`feature:export`) — mockup "3. Export & bagikan"
Bottom sheet berisi:
1. **Nama file** (teks, divalidasi: buang `\ / : * ? " < > |`, maks 80 karakter)
2. **Format**: PDF | JPG (PNG di menu lanjutan). Default: PDF untuk DOCUMENT & CARD, JPG untuk IMAGE
3. **Ukuran kertas** (hanya PDF): A4 (default dari Settings), F4/Folio, Letter, Ikuti gambar
4. **Ukuran file**: Kecil / Sedang (disarankan) / Asli, dengan estimasi ukuran
5. **Watermark**: switch, **default MATI**. Saat dinyalakan: teks (prefill teks terakhir, contoh placeholder "Hanya untuk pendaftaran CPNS 2026"), opacity (slider 10–60%), gaya (Diagonal tengah / Berulang)
6. **Folder** tujuan
7. Tombol **Bagikan** (share sheet sistem) dan **Simpan** (simpan ke perangkat)

Ukuran kertas (point PDF, 1 pt = 1/72 inci):
| Kertas | mm | pt |
|---|---|---|
| A4 | 210 × 297 | 595 × 842 |
| F4/Folio | 215 × 330 | 609 × 935 |
| Letter | 216 × 279 | 612 × 792 |
| Ikuti gambar | lebar 595 pt, tinggi mengikuti rasio gambar | — |

Gambar ditaruh fit di tengah halaman (pertahankan rasio, latar putih, tanpa margin tambahan). Orientasi halaman otomatis mengikuti orientasi gambar (landscape untuk gambar melebar).

Preset kompresi:
| Preset | Sisi panjang maks | JPEG quality |
|---|---|---|
| Kecil | 1240 px | 60 |
| Sedang | 1754 px | 75 |
| Asli | ukuran proses (≤ 2480 px) | 92 |

Estimasi ukuran = encode halaman pertama dengan preset tersebut × jumlah halaman (+ overhead PDF 2%). Hitung di background, tampilkan "kira-kira 1,2 MB".

Watermark:
- **Hanya digambar saat export.** File `_orig`/`_proc` tidak pernah diberi watermark.
- Warna `#141B3D` dengan opacity pilihan. Font Plus Jakarta Sans Bold. Diagonal −30°.
- DIAGONAL_CENTER: satu teks di tengah, ukuran ≈ 6% lebar halaman (diperkecil kalau teks lebih panjang dari 85% diagonal). TILED: grid teks berulang tiap ±180 pt, ukuran ≈ 3,5% lebar halaman.
- Untuk JPG/PNG, ukuran dihitung seolah lebar gambar = 595 pt (lebar A4).
- Berlaku sama untuk PDF dan JPG/PNG.

Output:
- **PDF**: `PdfWriter` sendiri di `commonMain` (Kotlin murni, tanpa native lib): tiap halaman satu gambar JPEG yang disematkan apa adanya (`DCTDecode`), ditulis streaming ke file. Watermark digambar ke piksel gambar sebelum di-encode. Alasan: `PdfDocument` Android menyimpan ulang gambar tanpa kompresi JPEG sehingga file ±10× lebih besar (diukur di perangkat), dan preset "Kecil" jadi tidak berarti.
- **JPG/PNG multi-halaman**: satu file per halaman (`Nama (1).jpg`, `Nama (2).jpg`).
- **Simpan**: PDF ke `Download/Tilas` via `MediaStore.Downloads`, gambar ke `Pictures/Tilas` via `MediaStore.Images`, keduanya dengan `RELATIVE_PATH` + `IS_PENDING` (API 29+). API 26–28: minta `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="28"`) saat menyimpan, tulis ke folder publik yang sama, lalu `MediaScannerConnection`. Nama bentrok diberi akhiran ` (1)`, ` (2)`.
- **Bagikan**: tulis ke `cacheDir/exports`, bagikan via `FileProvider` + `Intent.ACTION_SEND` / `ACTION_SEND_MULTIPLE`.
- Setelah berhasil: snackbar "Tersimpan di Download/Tilas" + aksi "Buka".

### 7.6 Mode kartu (`feature:scan`) — mockup "4. Mode kartu"
- Rasio ID-1: **85,6 × 54 mm (1,586 : 1)**. Berlaku untuk KTP, SIM, debit/kredit, NPWP, BPJS, kartu pelajar.
- Setelah ML Kit mengembalikan 1–2 gambar (sudah dikoreksi perspektif):
  1. Hitung rasio gambar (sisi panjang / sisi pendek). Kalau dalam toleransi ±12% dari 1,586, crop tengah ke rasio tepat. Hasilnya disimpan sebagai `crop` halaman; kartu dengan `crop == null` berarti "belum dipotong".
  2. Kalau di luar toleransi (deteksi meleset), buka crop manual otomatis (sekali per halaman). Bingkai berupa persegi panjang tegak dengan rasio terkunci: bisa digeser, diubah ukurannya dari sudut, dan diputar ke vertikal/horizontal (tombol "Putar bingkai"). Bingkai seluas gambar tetap disimpan (tidak dijadikan `null`).
  3. `_proc` kartu selalu tepat 1012 × 638 px (vertikal 638 × 1012, ≈ 300 dpi), termasuk diperbesar kalau sumbernya lebih kecil.
- Hal yang sama berlaku untuk scan ulang satu sisi dan menambah sisi belakang.
- Layar hasil: status "Sisi depan ✓ / Sisi belakang ✓" (sisi yang belum dipotong: "Perlu dipotong"), pratinjau lembar A4, pilihan tata letak **Atas-bawah** / **Berdampingan**, info privasi "Data kartu hanya tersimpan di HP ini", tombol "Ulangi sisi" dan "Lanjut simpan" (→ sheet Export dengan tata letak terpilih). Ketuk sisi untuk "Atur potongan" atau "Scan ulang". Baris chip jenis kartu di mockup tidak dipakai: jenis sudah dipilih di sheet scan.
- Lembar cetak: selalu A4, kartu ukuran asli (242,6 × 153,1 pt), center horizontal, jarak antar kartu 10 mm, mulai 25 mm dari atas. Berdampingan: dua kartu sejajar dengan jarak 8 mm.
- Export kartu: sheet Export menampilkan pilihan tata letak sebagai ganti pilihan kertas. PDF = satu halaman A4 berisi satu JPEG per kartu (≤ 1012 px, kualitas JPEG sesuai preset). JPG/PNG = **satu gambar lembar A4** (tinggi = sisi panjang preset), bukan satu file per sisi. Watermark digambar per kartu, ukurannya relatif ke lebar kartu (kartu dianggap selebar acuan 595 pt), supaya tetap terbaca. "Bagikan" langsung dari menu dokumen memakai Atas-bawah.
- Satu sisi saja juga boleh: tile sisi belakang menampilkan "Dilewati · ketuk untuk tambah", yang membuka scanner dengan batas 1 halaman.
- Untuk jenis Debit/Kredit, tampilkan tip: "Tutup nomor CVV sebelum dibagikan."

### 7.7 Pengaturan (`feature:settings`) — mockup "5. Pengaturan"
- **Tema**: Sistem / Terang / Gelap (segmented). Berlaku langsung.
- **Warna dari wallpaper** (dynamic color): default MATI. Hanya tampil di Android 12+. Kalau nyala, pakai `dynamicLightColorScheme`/`dynamicDarkColorScheme`, tapi **token tambahan Tilas (ink, bayangan, highlight) tetap dari palet Tilas**.
- **Bahasa**: Ikuti bahasa HP (tampilkan bahasa yang sedang aktif) / Bahasa Indonesia / English.
- **Dokumen**: ukuran kertas default, ukuran file default, contoh format nama file (hanya info).
- **Tentang**: versi, "Tanpa iklan · watermark sesukamu", baris "Lisensi open source" yang membuka layar Lisensi.
- **Layar Lisensi** (`LicensesRoute`, bukan top-level): kartu Font (ketuk → dialog teks OFL lengkap), lalu daftar library (nama, versi, nama lisensi) urut nama; artefak Android dan KMP dengan nama + versi sama digabung. Ketuk library → teks lisensinya dibuka di browser (app tetap tanpa izin `INTERNET`; tanpa browser → snackbar). Data dari `LicenseRepository` (`core:domain`); platform menyediakan `LicenseDataSource` (Android: `R.raw.aboutlibraries`, iOS sementara `null` = hanya font).

---

## 8. Bahasa (i18n)

- Semua teks UI di `core:i18n/src/commonMain/composeResources/values/strings.xml` (**Inggris, default/fallback**) dan `values-id/strings.xml` (Indonesia). **Tidak ada string hardcode di UI.**
- Penamaan kunci: `<layar>_<elemen>`, contoh `home_title`, `export_watermark_label`, `card_privacy_note`. Plural pakai `<plurals>` (`home_doc_count`).
- `LocaleController` (expect/actual):
  - **Android**: `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("id"|"en"))`. SYSTEM = `LocaleListCompat.getEmptyLocaleList()`. `MainActivity` harus `AppCompatActivity`. Manifest menambahkan `AppLocalesMetadataHolderService` dengan `autoStoreLocales=true` (untuk API < 33). Aktifkan `generateLocaleConfig` di `androidApp` + `res/resources.properties` (`unqualifiedResLocale=en`) supaya muncul di setelan bahasa per-app Android 13+. Activity di-recreate otomatis dan Compose Resources ikut locale baru. Verifikasi ini di perangkat.
  - **iOS**: simpan ke `AppleLanguages` di `NSUserDefaults` + dialog "Mulai ulang app untuk menerapkan". Boleh stub sampai fase iOS.
- Format angka & ukuran file mengikuti locale (ID: `1,2 MB`; EN: `1.2 MB`).

---

## 9. Tema & sistem desain

Ringkas di sini, detail di `docs/DESIGN.md`.
- `TilasTheme(themeMode, dynamicColor)` membungkus `MaterialTheme(colorScheme, typography, shapes)` + `CompositionLocalProvider(LocalTilasTokens provides ...)`.
- `TilasTokens`: `ink`, `outlineStrong`, `hardShadow`, `highlight`, `paper`, `borderThin = 2.dp`, `borderThick = 2.5.dp`, `shadowOffset = 4.dp`, `shadowOffsetSmall = 3.dp`.
- Komponen wajib di `core:designsystem` (feature **hanya** memakai ini, tidak membuat versi sendiri): `TilasCard`, `TilasPrimaryButton` (saffron), `TilasSecondaryButton`, `TilasFab`, `TilasChip`, `TilasSegmented`, `TilasSwitch`, `TilasTextField`, `TilasTopBar`, `TilasBottomBar`, `TilasBottomSheet`, `TilasDialog`, `HighlightText`, `HandNote` (Caveat), `PageThumbnail`, `EmptyState`, modifier `Modifier.hardShadow(...)`.
- Font dibundel di `core:designsystem/src/commonMain/composeResources/font/`: Bricolage Grotesque (SemiBold, Bold, ExtraBold), Plus Jakarta Sans (Regular, Medium, SemiBold, Bold, ExtraBold), Caveat (Bold). Lisensi OFL, simpan `OFL.txt`.

---

## 10. Navigasi

Route (`@Serializable`) di `shared`:
```kotlin
@Serializable data object HomeRoute
@Serializable data object FoldersRoute
@Serializable data object SettingsRoute
@Serializable data object LicensesRoute
@Serializable data class EditorRoute(val documentId: String, val startPage: Int = 0)
@Serializable data class CardResultRoute(val documentId: String)
```
- Sheet Pilih mode scan dan sheet Export adalah `ModalBottomSheet` milik layar pemanggil (bukan destinasi), dikendalikan oleh UiState.
- Alur utama: Home → (FAB) ModeScan sheet → scanner sistem → (Dokumen/Gambar) Editor → Export sheet → Home. (Kartu) → CardResult → Export sheet → Home.
- Back dari Editor kembali ke Home. Dokumen sudah tersimpan karena auto-save.
- Pindah layar: fade bawaan Navigation; dengan "kurangi animasi" tanpa transisi.
- Layar top-level (tanpa top bar) memakai `TilasStatusBarScrim`: isi yang di-scroll tidak tampil di bawah status bar transparan.

---

## 11. FeatureGate (persiapan fitur berbayar)

```kotlin
enum class PremiumFeature { OCR, E_SIGNATURE, CLOUD_BACKUP, LOCKED_FOLDER, REDACTION }
interface FeatureGate {
    fun observe(feature: PremiumFeature): Flow<Boolean>
    suspend fun isUnlocked(feature: PremiumFeature): Boolean
}
class AllFreeFeatureGate : FeatureGate { /* selalu true */ }
```
- Didaftarkan di Koin sekarang. Belum dipakai di UI karena fitur-fiturnya belum ada.
- **Tidak boleh** dipakai untuk menggerbangi: scan, editor, filter, export PDF/JPG, kompres, ukuran kertas, folder, pencarian, mode kartu, watermark opsional, tema, bahasa.
- Billing (Play Billing / StoreKit) baru dikerjakan saat fase berbayar.

---

## 12. Kepatuhan 16 KB page size

- AGP 9.x dan NDK terbaru (kalau ada modul native, saat ini seharusnya tidak ada).
- Sumber native lib yang diketahui: `androidx.sqlite:sqlite-bundled`. Pakai versi yang sudah 16 KB-aligned (versi stabil terbaru).
- ML Kit Document Scanner berjalan lewat Google Play services, jadi tidak menambah `.so` ke APK.
- Jangan menambah library dengan native lib tanpa dicek.
- `packaging { jniLibs { useLegacyPackaging = false } }` di `androidApp`.
- Verifikasi setiap rilis (masukkan ke `PROGRESS.md` sebagai gate):
  ```bash
  ./gradlew :androidApp:assembleRelease
  zipalign -c -P 16 -v 4 androidApp/build/outputs/apk/release/androidApp-release.apk
  ```
  Ditambah APK Analyzer di Android Studio (kolom "16 KB alignment"), dan uji di emulator 16 KB (system image "16 KB Page Size").

---

## 13. Izin Android (manifest)

| Izin | Alasan |
|---|---|
| *(tidak ada CAMERA)* | Kamera ditangani ML Kit/Play services |
| `WRITE_EXTERNAL_STORAGE` `maxSdkVersion=28` | Simpan PDF dan gambar ke `Download`/`Pictures` di Android 8–9 |
| *(tidak ada INTERNET)* | Prinsip privasi MVP |
| *(tidak ada ACCESS_NETWORK_STATE)* | Prinsip privasi MVP |
| *(tidak ada READ_MEDIA_IMAGES)* | Pakai Photo Picker untuk import galeri |

- ML Kit Document Scanner membawa `com.google.android.datatransport` (telemetri pemakaian Google) yang menambah `INTERNET` dan `ACCESS_NETWORK_STATE` ke manifest hasil merge. Keduanya dibuang di `androidApp` dengan `tools:node="remove"`. UI scanner dan unduhan modulnya berjalan di proses Play services, jadi scanner tetap jalan.
- Task `verifyNoForbiddenPermissions*` memeriksa manifest hasil merge di setiap build.

---

## 14. Kualitas, aksesibilitas, performa

- Target sentuh ≥ 48 dp. Semua ikon tombol punya `contentDescription` dari strings.
- Kontras teks ≥ 4.5:1 (palet sudah dicek; jangan pakai saffron sebagai warna teks).
- Dukung font scale 200% tanpa teks terpotong (layout memakai `wrapContentHeight`, bukan tinggi tetap).
- Cold start ke Home < 1,5 detik di perangkat menengah. Daftar dokumen memakai `LazyColumn` dengan `key`.
- Hormati "kurangi animasi" (`animation scale = 0`): tanpa animasi stabilo, tanpa transisi layar, pager/strip halaman pindah langsung, tanpa animasi urutan item. Baca lewat `TilasTheme.reducedMotion`.
- Font scale ≥ 150%: judul dan catatan boleh satu baris lebih (`scaledMaxLines()`); label pendek di ruang sempit (segmented, tag, tombol alat/filter) mengecil otomatis sampai 9 sp (`TextAutoSize`), tidak pernah terpotong di tengah kata.
- Crop dokumen dan kartu bisa dipakai dengan pembaca layar: tiap sudut (dan bingkai kartu) punya target ≥ 48 dp dengan aksi "Geser kiri/kanan/atas/bawah" (2% ukuran gambar per aksi).
- Ikon app: adaptive (latar primary, huruf "T" putih bergaris ink dengan bayangan keras) + monochrome untuk ikon bertema. Splash `core-splashscreen`: ikon yang sama di atas latar `background` (terang `#FFF8EC`, gelap `#14162B`).
- R8 aktif di release dengan `proguard-android-optimize.txt` dan resource shrinking.
- Penandatanganan rilis: `keystore.properties` di root (di-.gitignore, berisi `storeFile`, `storePassword`, `keyAlias`, `keyPassword`), dibuat sendiri oleh pemilik app. Tanpa file itu release memakai debug key (hanya untuk uji lokal, jangan diunggah).

---

## 15. Pengujian minimum

- Unit test (commonTest): `FileNameFormatter` (format ID/EN, duplikat), `ImageFilters` (gambar kecil sintetis), kalkulasi layout kartu & ukuran kertas, rasio/toleransi auto-crop kartu, use case utama (dengan fake repository).
- ViewModel test (Turbine): Home (search debounce, filter folder), Export (default watermark MATI, estimasi ukuran), Settings.
- Android instrumented: DAO Room (reorder dalam transaksi, cascade delete).
- Manual checklist per milestone ada di `PROGRESS.md`.

---

## 16. Di luar lingkup MVP (jangan dikerjakan)

OCR, tanda tangan, cloud backup/sinkron, folder terkunci, sensor area, scan paspor (ID-3), FTS, widget, tablet layout khusus, billing, analytics, crash reporting online.
