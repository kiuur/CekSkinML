<div align="center">

  <img src="https://raw.githubusercontent.com/kiuur/MLSkin/main/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="160" height="160" alt="kk6ay Logo" style="border-radius: 22%">

  <h1>kk6ay</h1>

  <p align="center">
    <strong>Profil &amp; Koleksi MLBB, rapi dalam satu aplikasi.</strong>
    <br />
    <em>Inspeksi profil, cari akun lewat nickname atau User ID, dan lihat seluruh koleksi skin-nya — dibungkus tampilan ala Google Pixel dengan Material 3 Expressive.</em>
  </p>

  <p align="center">
    <a href="#features"><b>Features</b></a> •
    <a href="#screenshots"><b>Screenshots</b></a> •
    <a href="#download-now"><b>Download</b></a> •
    <a href="#build"><b>Build</b></a> •
    <a href="https://github.com/kiuur/MLSkin/issues/new"><b>Support</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/Android-24%2B-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-Compose-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Material%203-Expressive-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=materialdesign&logoColor=white" alt="Material 3" />
    <img src="https://img.shields.io/github/stars/kiuur/MLSkin?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=github" alt="Stars" />
    <img src="https://img.shields.io/github/last-commit/kiuur/MLSkin?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=github" alt="Last commit" />
    <img src="https://img.shields.io/badge/Style-Google%20Pixel-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=googlepixel&logoColor=white" alt="Pixel Style" />
    <a href="https://github.com/kiuur/MLSkin/actions/workflows/build-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/kiuur/MLSkin/build-apk.yml?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=githubactions&logoColor=white" alt="Build" /></a>
  </div>

<br />

<div align="center">

  <a href="https://kotlinlang.org" target="_blank">
    <img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/built-with/kotlin/cozy.svg" alt="kk6ay | Kotlin" />
  </a>
  <a href="https://developer.android.com/jetpack/compose" target="_blank">
    <img src="https://img.shields.io/badge/Built%20with-Jetpack%20Compose-4285F4?style=for-the-badge&labelColor=1e1e2e&logo=jetpackcompose&logoColor=white" alt="kk6ay | Jetpack Compose" />
  </a>
</div>

</div>

<hr />

> [!CAUTION]
> **BUKAN APLIKASI RESMI MOONTON**
>
> `kk6ay` adalah proyek pribadi dan **tidak berafiliasi dengan Moonton**. Aplikasi ini tidak memodifikasi akun, tidak mengirim data ke pihak ketiga di luar API milik proyek, dan hanya menampilkan data profil yang memang bisa dilihat publik lewat in-game.
>
> Semua nama hero, skin, dan aset visual **Mobile Legends: Bang Bang** adalah milik Moonton.

---

> [!WARNING]
> **Fork tidak didukung.**
> Tidak ada bantuan, maintenance, atau troubleshooting untuk versi fork dari proyek ini. Kalau tetap dipakai, risiko ditanggung sendiri.

**kk6ay** bukan sekadar wrapper situs cek skin. Semua sesi, parsing, dan penyusunan koleksi terjadi di aplikasi lewat API milik proyek — dibangun dengan Kotlin dan Jetpack Compose supaya hasilnya ringan, konsisten, dan enak dipakai sehari-hari.

Sejak v1.6, seluruh antarmuka mengikuti bahasa visual **Google Pixel**: permukaan tonal, kontrol pill/segmented, tile Quick Settings, dan shape squircle — tetap di atas fondasi **Material 3 Expressive**.

---

## 📸 Showcase

<div align="center" id="screenshots">

<img src="https://cdn.nekohime.site/file/20mh5qle.jpg" alt="Beranda" width="30%" />
<img src="https://cdn.nekohime.site/file/5z0pocn2.jpg" alt="Pencarian" width="30%" />
<img src="https://cdn.nekohime.site/file/5gqvx1ay.jpg" alt="Profil Pemain" width="30%" />

</div>

---

## ✨ Features

<div align="center" id="features">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Profil &amp; Inspeksi</h3>
        <ul>
          <li>Rank saat ini dan rank tertinggi lengkap dengan bintang</li>
          <li>Total skin, total match, likes, pengikut, following</li>
          <li>Battle likes dan likes profil</li>
          <li>Gelar, squad, lane favorit, dan gender</li>
          <li>Level serta poin koleksi</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Pencarian</h3>
        <ul>
          <li>Cari lewat nickname atau User ID + Zone ID</li>
          <li>Hasil lengkap: rank, skin, level, squad, status aktif, bio</li>
          <li>Latensi respons ditampilkan (cache vs live)</li>
          <li>Pencarian terakhir bisa dipanggil ulang sekali tap</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Koleksi Skin</h3>
        <ul>
          <li>Grid skin dengan potret resmi tiap skin</li>
          <li>Grouping per tier dan seri (StarLight, Annual Starlight, Collector, MSC, season, dan lainnya)</li>
          <li>Pencarian di dalam koleksi: hero, nama skin, atau seri</li>
          <li>Painted variant punya entri sendiri</li>
          <li>Rincian per kategori: Grand, Exquisite, Deluxe, Exceptional, Painted, Resplendent</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Poster &amp; Galeri</h3>
        <ul>
          <li>Generate poster koleksi skin langsung dari hp</li>
          <li>Gaya Pixel Expressive, kartu bisa dipilih</li>
          <li>Hasil poster siap dibagikan</li>
          <li>Galeri poster di beranda</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Penyimpanan &amp; Riwayat</h3>
        <ul>
          <li>Riwayat pencarian tersimpan otomatis (Room, offline)</li>
          <li>Favorit tersimpan lokal</li>
          <li>Bersihkan cache gambar kapan saja</li>
          <li>Hapus seluruh riwayat dan reset pengaturan</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Tampilan &amp; Preferensi</h3>
        <ul>
          <li>Gaya Google Pixel: squircle FAB, dock navigasi pill, QS toggle tiles 2×2</li>
          <li>Material 3 Expressive dengan MotionScheme</li>
          <li>Connected button group (segmented pill) dan scalloped shape</li>
          <li>Palet warna bisa diganti</li>
          <li>Bio di hasil cari bisa dinyalakan/dimatikan</li>
          <li>Efek zoom kartu skin</li>
          <li>Mode simpan otomatis riwayat</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Download Now

<div align="center" id="download-now">

<h2>Build Terbaru</h2>

<p>
  <img src="https://img.shields.io/github/v/release/kiuur/MLSkin?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=github" alt="Latest release" />
  <img src="https://img.shields.io/badge/Style-Google%20Pixel-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=googlepixel&logoColor=white" alt="Pixel Style" />
</p>

<p>
  <b>v1.6</b> · Pixel Style · <code>kk6ay-v1.6-md3-qs-debug.apk</code> (37 MB)<br />
  <code>com.kyuurzy.dev</code> · versionCode <code>6</code> · minSdk <code>24</code> · targetSdk <code>37</code>
</p>

<table>
  <thead>
    <tr>
      <th align="center">GitHub Actions</th>
      <th align="center">GitHub Releases</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <a href="https://github.com/kiuur/MLSkin/actions/workflows/build-apk.yml">
          <img src="https://img.shields.io/badge/Build%20APK-GitHub%20Actions-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=githubactions&logoColor=white" height="45" alt="Build APK">
        </a>
      </td>
      <td align="center">
        <a href="https://github.com/kiuur/MLSkin/releases/latest">
          <img src="https://img.shields.io/badge/Download-Latest%20Release-6366f1?style=for-the-badge&labelColor=1e1e2e&logo=github&logoColor=white" height="45" alt="Download">
        </a>
      </td>
    </tr>
  </tbody>
</table>

</div>

### 🗒️ Catatan Rilis v1.6 — Pixel Style

<div align="center">

<img src="https://img.shields.io/badge/v1.6-Pixel%20Style-6366f1?style=for-the-badge&labelColor=1e1e2e" alt="v1.6" />
<img src="https://img.shields.io/badge/SHA--256-2dd37d9-6366f1?style=for-the-badge&labelColor=1e1e2e" alt="SHA-256" />

</div>

**Tampilan baru — Google Pixel / Material 3 Expressive**

- **Permukaan tonal & squircle**: dock navigasi pill dengan indikator spring, FAB squircle terpisah, dan tile Quick Settings 2×2 di Settings.
- **Connected button group** dengan transisi pill aktif: `Cari Pemain | Cek ID`, `Semua | Favorit`, `Sistem | Gelap | Terang`, toggle `Kartu | List`.
- **Scalloped / cookie shape** pada indikator loading, piala rank, dan swatch palet warna.
- **Wavy progress indicator** animasi untuk progres pemindaian dan distribusi skin.
- **Dynamic Color** (Android 12+) plus empat palet manual: `Blue`, `Red`, `Yellow`, `Purple`.
- **Tipografi MD3**: seluruh 15 role diselaraskan, `JetBrains Mono` khusus untuk ID, kode, dan latensi.
- **SearchScreen** dirombak dengan animasi loading Lottie (`lottie-compose 6.7.1`).
- Dialog konfirmasi `AlertDialog` MD3, list `ListItem` + `HorizontalDivider`, warning deprecated dibersihkan.

**Berkas rilis**

| Item | Nilai |
|---|---|
| APK | `kk6ay-v1.6-md3-qs-debug.apk` (37 MB) |
| Package | `com.kyuurzy.dev` |
| versionCode / versionName | `6` / `1.6` |
| Target commit | `04364e3` |
| SHA-256 | `2dd37d90e5c8c76be463989575f51f9138258d5f1c24c69ee0395ce1d47531db` |
| Build & test | `assembleDebug` + `testDebugUnitTest` lulus (2/2) |

> **Catatan instalasi:** APK bertipe **debug build** dengan tanda tangan debug lokal. Kalau sebelumnya sudah ada versi dengan signature berbeda, uninstall dulu.

> [!WARNING]
> **Sumber resmi cuma dua:** GitHub Actions artifact dan GitHub Releases dari repo ini. File APK yang di-share ulang di grup atau situs lain bukan build resmi dan tidak didukung.

## ❓ Need Help or Have Questions?

Ada bug, crash, atau permintaan fitur? Buka issue di repo ini.

[![Issues](https://img.shields.io/badge/GitHub-Issues-6366f1?style=for-the-badge&logo=github&logoColor=white)](https://github.com/kiuur/MLSkin/issues/new)

---

## 🛠️ Build

Butuh **JDK 21** dan **Android SDK 37** (platform + build-tools).

```bash
git clone https://github.com/kiuur/MLSkin.git
cd MLSkin

# debug
./gradlew :app:assembleDebug
```

APK debug ada di `app/build/outputs/apk/debug/`.

Workflow [`build-apk.yml`](.github/workflows/build-apk.yml) otomatis jalan tiap push ke `main`: generate debug keystore, build `assembleDebug`, lalu upload artifact `kk6ay-debug-apk`.

### ✨ Project Contributors
<a href="https://github.com/kiuur/MLSkin/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=kiuur/MLSkin&columns=6" />
</a>

### 🧑‍💻 Credits
<table>
  <thead>
    <tr>
      <th align="left">Nama</th>
      <th align="left">Peran</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><a href="https://github.com/kiuur">kyuurzy</a></td><td>Developer</td></tr>
    <tr><td><b>S</b></td><td>my bini</td></tr>
    <tr><td><a href="https://github.com/sanzydev">sanzy</a></td><td>Contributor</td></tr>
    <tr><td><a href="https://github.com/Daff404">Daff404</a></td><td>Contributor</td></tr>
    <tr><td><a href="https://caliphcloud.web.id/">CaliphCloud</a></td><td>Cloud</td></tr>
    <tr><td><a href="https://github.com/weirdsync">weirdsync</a></td><td>Pemburu Burassa</td></tr>
  </tbody>
</table>

---

### Open-Source Acknowledgments

`kk6ay` berdiri di atas kerja proyek open-source ini:

- **ArchiveTune** oleh [Rukamori](https://github.com/rukamori/ArchiveTune) untuk bahasa desain dan inspirasi layout README ini.
- [Jetpack Compose](https://developer.android.com/jetpack/compose) &amp; [Material 3 Expressive](https://m3.material.io/) untuk seluruh UI.
- [Coil](https://github.com/coil-kt/coil) untuk pemuatan gambar skin.
- [Retrofit](https://github.com/square/retrofit) + [OkHttp](https://github.com/square/okhttp) + [Moshi](https://github.com/square/moshi) untuk networking dan parsing data.
- [Room](https://developer.android.com/jetpack/androidx/releases/room) dan [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) untuk penyimpanan lokal.
- [Lottie](https://github.com/airbnb/lottie-android) untuk animasi.
- Kontributor, tester, dan siapa pun yang melaporkan skin yang gambarnya salah.

---

## ⚖️ Legal Disclaimer

`kk6ay` adalah aplikasi pihak ketiga yang independen.

- Tidak berafiliasi dengan Moonton, publisher, atau pengembang Mobile Legends: Bang Bang.
- Tidak melakukan bypass proteksi teknis apa pun.
- Data yang ditampilkan hanya data profil publik dari akun yang dicek.
- Dukung developer aslinya: beli item dari kanal resmi kalau memang menginginkannya.

## ⚖️ Copyright &amp; Trademark Notice

Source code `kk6ay` dibuat oleh kyuurzy dan kontributor proyek ini.

Nama **kk6ay**, logo, ikon aplikasi, dan branding resmi proyek **tidak** ikut dalam lisensi kode. Fork boleh jalan, tapi **tidak boleh** mengaku sebagai rilis resmi `kk6ay` atau menyiratkan endorsement dari maintainer.

Semua merek, nama hero, skin, dan aset visual Mobile Legends: Bang Bang adalah milik Moonton. Penggunaan di aplikasi ini murni untuk identifikasi dan informasi.

---

<div align="center">
  <img src="https://raw.githubusercontent.com/kiuur/MLSkin/main/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="kk6ay Banner" style="width: 100%; max-width: 160px;">
  <p><b>Kalau kk6ay ngebantu lu ngintip koleksi skin, kasih ⭐ di repo ini.</b></p>
</div>
