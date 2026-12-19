# Kantor Tab

Aplikasi Android ringan yang membungkus WordCraft, GridCraft, dan DeckCraft (WebAssembly) supaya dokumen bisa dibuka, diedit, dan disimpan di tablet.

- `src/`: kode Java aplikasi
- `aset/jembatan.js`: penghubung antara halaman web dan Android
- `rakit.sh`: merakit APK tanpa Gradle

Berkas WordCraft, GridCraft, dan DeckCraft adalah karya pihak lain dan tidak disertakan. Letakkan di `aset/` sebelum merakit.

## Menjalankan

```bash
./rakit.sh
```
