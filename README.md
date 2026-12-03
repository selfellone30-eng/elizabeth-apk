# Elizabeth APK — bungkus halaman bot jadi aplikasi Android

APK ini = WebView khusus yang membuka halaman generator Elizabeth
+ **foreground service** yang menjaga bot tetap jalan di background
(notif permanen "Elizabeth standby", auto-nyala setelah HP restart).

## Yang dibutuhkan

- Akun GitHub (gratis) — buat ngerakit APK di cloud, nggak perlu install apa-apa di PC
- HP Samsung A30 (Android 11) — support penuh (minSdk 24 = Android 7+)

## Cara ngerakit APK (10–15 menit, tanpa PC)

1. Bikin repo GitHub baru (public nggak apa-apa — isinya nggak ada token/key),
   mis. nama `elizabeth-apk`.
2. Upload **semua file folder ini** ke repo itu (drag-drop lewat web GitHub,
   pertahankan struktur folder), **kecuali satu pengecualian**: folder
   `github-workflows/` harus di-upload sebagai `.github/workflows/`
   (titik di depan — GitHub butuh nama itu buat nemu workflow-nya).
   Isinya (`build-apk.yml`) tetap sama, cuma nama foldernya diganti.
3. Buka tab **Actions** → pilih **Build Elizabeth APK** → **Run workflow** → tunggu hijau (~5–10 mnt).
4. Download **Artifacts → elizabeth-apk** → ekstrak → dapat `app-debug.apk`.
5. Kirim file itu ke A30 (WA/kabel/USB), ketuk → **Install** (izinkan "install
   dari sumber tak dikenal". Kalau Play Protect protes → "Install anyway",
   wajar untuk APK sideload buatan sendiri).

## Pemakaian di A30

1. Buka aplikasi Elizabeth → izinkan notifikasi → setujui "bebaskan dari hemat
   baterai" (sekali saja, biar nggak dibunuh sistem).
2. Tempel token Telegram → **Connect** seperti biasa. Selesai — biarkan saja.
3. Notif "Elizabeth standby" = penjaga background lagi jaga. Ketuk notif buat buka app.
   Tombol **Matikan** di notif = matiin penjaga (bot ikut mati, hemat baterai).
4. Kalau HP restart, penjaga nyala sendiri. Kalau kamu **Force stop** manual dari
   Settings, dia mati total sampai app dibuka lagi.

## Ganti URL generator (kalau nanti rename generator)

Edit 1 baris di `app/src/main/java/com/elizabeth/companion/MainActivity.java`:

```java
public static final String GENERATOR_URL = "https://perchance.org/NAMA-BARU";
```

terus Run workflow lagi → install APK baru (nimpa yang lama, data aman).

## Notifikasi sistem (baru)

Halaman web memanggil `window.ElizabethNative.notify(judul, isi)` lewat
bridge native — jadi tiap ada **pesan Telegram masuk**, **nudge kangen**,
atau **selfie pagi**, HP bunyi + muncul notif "Kabar dari Elizabeth".
Ketuk notif → aplikasi kebuka. Di browser biasa bridge tidak ada → diam saja.

## Soal delay saat background (jujur)

WebView yang disembunyikan bisa kena *timer throttling* sistem (polling Telegram
yang harusnya tiap detik bisa molor sampai ~1 menit). Praktisnya: balasan bot bisa
telat dikit saat aplikasi lama nggak dibuka — tapi tetap masuk + notif bunyi.
Buka aplikasinya biar balik instan.

## Batasan jujur

- Foto upload (📎/🎭) jalan dari **galeri**. Jepret langsung dari kamera belum didukung v1.
- **Baterai**: penjaga background pegang kunci bangun parsial, jadi standby lebih
  boros dari HP idle biasa (tapi jauh lebih hemat dari Chrome + layar nyala).
  Nggak dipakai? Matikan lewat notif.
- APK debug = buat pribadi. Mau naik ke Play Store perlu signing key + perhatian
  kebijakan (foreground service, battery exemption) — urusan nanti.
- Versi web (PWA) tetap jalan paralel, nggak diganggu.

## Troubleshooting build

- Gagal di `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` → hapus blok `<property .../>`
  di `AndroidManifest.xml`, Run lagi (hanya dibutuhkan untuk target Play Store).
- Gagal download SDK → Run ulang (kadang jaringan CI GitHub lag).
