# iosApp

Proyek Xcode untuk Tilas iOS. **Belum dibuat dan belum di-build** (lihat "Fase berikutnya" di `PROGRESS.md`).

Saat fase iOS:
1. Buat proyek Xcode (SwiftUI App) di folder ini.
2. Tambahkan build phase yang memanggil `./gradlew :shared:embedAndSignAppleFrameworkForXcode`.
3. Tampilkan `MainViewControllerKt.MainViewController()` dari framework `Shared` lewat `UIViewControllerRepresentable`.
