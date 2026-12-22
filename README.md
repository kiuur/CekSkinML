# kk6ay

**Profil & Koleksi MLBB** — aplikasi Android buat ngecek profil pemain, nyari akun lewat nickname / User ID, dan ngintip seluruh koleksi skin-nya. Dibikin pakai Kotlin + Jetpack Compose dengan tampilan Material 3 Expressive.

<p align="center">
  <img src="https://cdn.nekohime.site/file/5gqvx1ay.jpg" width="250" alt="Profil pemain" />
  <img src="https://cdn.nekohime.site/file/20mh5qle.jpg" width="250" alt="Halaman utama" />
  <img src="https://cdn.nekohime.site/file/5z0pocn2.jpg" width="250" alt="Pencarian pemain" />
</p>

<p align="center">
  <i>Profil pemain &middot; Beranda &middot; Pencarian</i>
</p>

---

## Fitur

### Profil pemain

- Rank saat ini & rank tertinggi lengkap dengan jumlah bintang
- Total skin, total match, likes profil, pengikut, mengikuti, battle likes
- Identitas: gelar, squad, lane favorit, gender
- Rincian skin per kategori: Grand, Exquisite, Deluxe, Exceptional, **Painted**, Resplendent
- Level & poin koleksi

### Pencarian

- Cari pakai nickname atau langsung User ID + Zone ID
- Hasil pencarian nampilin rank, jumlah skin, level, squad, status aktif, dan bio
- Waktu respons ditampilkan (`1.9s`) biar tau cache vs live
- Riwayat pencarian tersimpan otomatis, bisa dipanggil ulang

### Koleksi skin

- Grid skin lengkap dengan potret resmi tiap skin
- Filter & grouping per tier / seri (StarLight, Annual Starlight, Collector, MSC, NeZha, season, dll.)
- Pencarian di dalam koleksi (nama hero, nama skin, atau seri)
- Painted variant punya entri sendiri — bukan digabung diam-diam

### Poster generator

- Bikin poster koleksi skin langsung dari HP, gaya Pixel Expressive
- Pilih kartu yang mau ditampilin, hasilnya bisa dibagikan

### Lainnya

- **Galeri Poster** di beranda
- **Favorit** dan **Riwayat** (Room, offline)
- Tema & palet warna bisa diganti
- Preferensi: tampilkan bio di hasil cari, tampilkan latensi, simpan otomatis riwayat, efek zoom kartu
- Bersihkan cache gambar, hapus riwayat, reset pengaturan
- Background sync service untuk refresh data

## Tech stack

| Bagian | Dipakai |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 Expressive |
| Arsitektur | MVVM (`ViewModel` + `StateFlow`), repository pattern |
| Networking | Retrofit + OkHttp + Moshi |
| Lokal | Room (`StalkHistory`), DataStore Preferences |
| Gambar | Coil |
| Animasi | Lottie |
| Build | Gradle KTS, KSP, AGP, Secrets Gradle Plugin |
| CI | GitHub Actions (`assembleDebug` → artifact APK) |

- `minSdk 24` &middot; `targetSdk 37` &middot; `applicationId com.kyuurzy.dev`
- Versi saat ini: **1.6** (`versionCode 6`)

## Struktur proyek

```
app/src/main/java/com/example/
├── data/
│   ├── local/        Room: AppDatabase, StalkHistoryDao, ThemePreferences
│   ├── remote/       StalkApiService (Retrofit), model request/response
│   └── repository/   jembatan API ↔ UI
├── network/          NetworkMonitor
├── security/         hardening aplikasi
├── service/          BackgroundSyncService
└── ui/
    ├── components/   komponen bersama
    ├── poster/       PosterGenerator, PosterPixelExpressive
    ├── screens/      Stalk, Search, Skins, History, Stats, Settings
    └── theme/        warna, tipografi, MotionScheme
```

## Build

Butuh JDK 21 dan Android SDK (platform 37 / build-tools 37).

```bash
# debug
./gradlew :app:assembleDebug

# release (butuh keystore sendiri)
KEYSTORE_PATH=/path/my-upload-key.jks \
STORE_PASSWORD=... KEY_PASSWORD=... \
./gradlew :app:assembleRelease
```

APK debug ada di `app/build/outputs/apk/debug/`.

Di CI, workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) jalan tiap push ke `main`, bikin debug keystore sendiri, lalu upload `kk6ay-debug-apk` sebagai artifact.

## API

Aplikasi ini bukan client game — semua sesi, enkripsi, dan parsing ada di API terpisah:

| Method | Endpoint | Keterangan |
|---|---|---|
| `GET` | `/api/stalk?uid=&zone=` | profil + koleksi skin |
| `GET` | `/api/search?q=&zone=` | cari pemain via nickname / UID |
| `GET` | `/health` | status & versi API |

Base URL ada di `app/src/main/java/com/example/data/remote/StalkApiService.kt`.

## Credits

| Nama | Peran |
|---|---|
| [kyuurzy](https://github.com/kiuur) | Developer |
| **S** | my bini |
| [sanzy](https://github.com/sanzydev) | Contributor |
| [Daff404](https://github.com/Daff404) | Contributor |
| [CaliphCloud](https://caliphcloud.web.id/) | Cloud |
| [weirdsync](https://github.com/weirdsync) | Pemburu Burassa |

---

## Disclaimer

Proyek ini tidak berafiliasi dengan Moonton. Semua nama hero, skin, dan aset visual Mobile Legends: Bang Bang adalah milik Moonton. Aplikasi cuma menampilkan data publik yang bisa dilihat siapa pun lewat profil in-game.
