# Pengurutan Katalog Netflix Berdasarkan Tahun Rilis: Insertion Sort (Iteratif) vs Merge Sort (Rekursif)

Tugas Besar Analisis Kompleksitas Algoritma (CAK2BAB2), Fakultas Informatika, Telkom University.
Studi kasus nomor 5: **Netflix Movies and TV Shows**.

## Anggota Kelompok

| NIM | Nama Lengkap |
|---|---|
| 103022500125 | Mikael Bramantyo H |
| 103022500084 | Muhammad Khoirul Izzan J.F |

## Deskripsi Studi Kasus

Sebuah aplikasi katalog tontonan (seperti layanan streaming) perlu menampilkan daftar judul yang diurutkan berdasarkan **tahun rilis**, sehingga pengguna dapat menjelajahi konten lama maupun konten terbaru.

- **Dataset:** [Netflix Movies and TV Shows (Kaggle, shivamb)](https://www.kaggle.com/datasets/shivamb/netflix-shows), berisi 8.807 judul (6.131 Movie dan 2.676 TV Show) dengan tahun rilis 1925 sampai 2021. Hanya ada 74 nilai tahun yang berbeda, jadi banyak judul memiliki tahun yang sama.
- **Kolom yang dipakai:** `release_year` (kunci pengurutan), `title`, `type`, dan `listed_in` (genre).
- **Fitur:** mengurutkan katalog secara menaik (lama ke baru) atau menurun (baru ke lama), dengan filter tipe (Semua, Movie, TV Show), memakai salah satu dari dua algoritma. Setiap pengurutan menampilkan waktu eksekusi dan jumlah perbandingan.
- **Antarmuka:** CLI (command line interface).

## Algoritma yang Dipilih dan Relevansinya

### 1. Insertion Sort (iteratif)

Elemen diambil satu per satu dari kiri ke kanan, lalu disisipkan ke posisi yang tepat pada bagian kiri yang sudah terurut. Elemen yang lebih besar digeser satu langkah ke kanan.

```
InsertionSort(A, n)
for i ← 1 to n−1
    kunci ← A[i]
    j ← i − 1
    while j ≥ 0 and A[j] > kunci
        A[j+1] ← A[j]
        j ← j − 1
    A[j+1] ← kunci
```

**Relevansi:** katalog streaming terus bertambah. Judul baru biasanya ditambahkan ke daftar yang sudah terurut, sehingga datanya selalu hampir terurut. Pada kondisi itu Insertion Sort hanya perlu sedikit pergeseran. Algoritma ini juga bekerja di tempat (memori tambahan O(1)) dan stabil.

### 2. Merge Sort (rekursif)

Array dibagi dua sampai tinggal satu elemen, tiap bagian diurutkan secara rekursif, lalu dua bagian yang sudah terurut digabung menjadi satu.

```
MergeSort(A, kiri, kanan)
if kiri < kanan
    tengah ← (kiri + kanan) / 2
    MergeSort(A, kiri, tengah)
    MergeSort(A, tengah+1, kanan)
    Gabung(A, kiri, tengah, kanan)
```

**Relevansi:** pengurutan ulang katalog dari nol (misalnya setelah impor data dalam jumlah besar atau data acak) membutuhkan algoritma dengan waktu terjamin O(n log n). Merge Sort tidak terpengaruh oleh urutan awal data dan juga stabil, jadi judul dengan tahun rilis sama tetap berada dalam urutan semula.

## Struktur Proyek

```
.
├── README.md
├── data/
│   └── netflix_titles.csv
├── src/
│   ├── Main.java            menu CLI
│   ├── Tontonan.java        model data (tipe, judul, tahun rilis, genre)
│   ├── SortStrategy.java    kontrak bersama (Strategy Pattern)
│   ├── PengurutDasar.java   penghitung perbandingan dan arah urutan
│   ├── InsertionSort.java   algoritma iteratif
│   ├── MergeSort.java       algoritma rekursif
│   ├── PemuatDataset.java   pembaca CSV buatan sendiri
│   ├── PenyiapData.java     sampling, duplikasi, dan tiga skenario data uji
│   ├── Benchmark.java       pengukuran waktu dan penyimpanan CSV
│   └── Verifikasi.java      pengujian kebenaran algoritma
├── screenshots/             gambar untuk README
└── hasil/                   dibuat otomatis: hasil_benchmark.csv
```

Kedua algoritma diakses lewat satu interface `SortStrategy` (Strategy Pattern), sehingga dapat ditukar tanpa mengubah kode pemanggil. Tidak ada fungsi sorting bawaan Java (`Arrays.sort`, `Collections.sort`, dan sejenisnya) yang dipakai di mana pun, termasuk saat menyiapkan data uji. Tidak ada library pihak ketiga.

## Cara Menjalankan (Windows, VS Code)

**Prasyarat:** JDK 17 atau lebih baru. Cek dengan `java -version` dan `javac -version`.

1. Buka folder proyek ini di VS Code (File, Open Folder).
2. Buka terminal VS Code (Ctrl + `) pada folder utama proyek.
3. Kompilasi dan jalankan:

```
javac -d out src\*.java
java -cp out Main
```

Alternatif: pasang ekstensi **Extension Pack for Java**, buka `src/Main.java`, lalu klik **Run** di atas fungsi `main`.

Program membaca `data/netflix_titles.csv`, jadi jalankan dari folder utama proyek. Lokasi file lain dapat diberikan sebagai argumen: `java -cp out Main <lokasi-file.csv>`.

### Menu

| Menu | Fungsi |
|---|---|
| 1 | Mengurutkan katalog: pilih algoritma, arah, dan tipe. Menampilkan waktu, jumlah perbandingan, serta 10 judul pertama dan terakhir. |
| 2 | Benchmark penuh: n = 100, 1.000, 5.000, 10.000, 50.000, 100.000, tiga skenario (sekitar 1 menit). |
| 3 | Benchmark cepat: n sampai 10.000 (hitungan detik). |
| 4 | Verifikasi kebenaran algoritma. |
| 5 | Keluar. |

Hasil benchmark disimpan di `hasil/hasil_benchmark.csv`.

## Metodologi Pengujian

- **Data uji berasal dari dataset asli.** Untuk n sampai 8.807, data diambil dengan sampling tanpa pengembalian. Untuk n yang lebih besar (10.000 sampai 100.000), seluruh dataset diduplikasi beberapa kali dan sisanya disampling, lalu diacak (bootstrap). Seed acak tetap (42), jadi hasil dapat diulang.
- **Ukuran input:** 100, 1.000, 5.000, 10.000, 50.000, dan 100.000.
- **Tiga skenario**, diurutkan menaik:
  - *Hampir terurut (best case):* 99% data sudah terurut menaik, 1% judul baru ditambahkan di akhir secara acak (meniru penambahan inkremental).
  - *Acak (average case):* urutan acak.
  - *Terurut terbalik (worst case):* data terurut menurun.
- **Pengukuran waktu:** `System.nanoTime()` hanya mengapit pemanggilan proses pengurutan. Pemuatan data, penyalinan array, dan verifikasi hasil berada di luar pengukuran.
- **Ketelitian:** pemanasan JVM sebelum pengukuran; setiap titik diukur 5 kali (n ≤ 10.000) atau 3 kali (n > 10.000), lalu diambil **median**. Setiap hasil diverifikasi terurut.
- **Jumlah perbandingan** dihitung oleh kedua algoritma dengan cara yang sama (setiap evaluasi perbandingan antar dua elemen).

## Hasil Pengujian

### Screenshot aplikasi

> **TODO:** tempel screenshot dan penjelasannya di bagian ini. Simpan gambar di folder `screenshots/` lalu rujuk dengan `![keterangan](screenshots/nama-file.png)`.
>
> Usulan: (1) tampilan menu utama, (2) hasil pengurutan Insertion Sort, (3) hasil pengurutan Merge Sort, (4) hasil verifikasi, (5) hasil benchmark.

### Tabel hasil benchmark

> **TODO:** salin dari `hasil/hasil_benchmark.csv` hasil menjalankan menu 2 di komputer kelompok.

| n | Skenario | Insertion Sort (ms) | Merge Sort (ms) | Perbandingan Insertion | Perbandingan Merge |
|---|---|---|---|---|---|
| 100 | Hampir terurut | | | | |
| 100 | Acak | | | | |
| 100 | Terbalik | | | | |
| ... | ... | | | | |

### Grafik waktu eksekusi terhadap ukuran data

> **TODO:** buat grafik dari `hasil/hasil_benchmark.csv` (satu grafik per skenario atau satu grafik gabungan, sumbu Y boleh skala logaritmik), simpan di `screenshots/`, lalu sisipkan di sini.

## Kelas Kompleksitas Waktu

| Algoritma | Pendekatan | Best case | Average case | Worst case | Memori tambahan |
|---|---|---|---|---|---|
| Insertion Sort | Iteratif | Θ(n) | Θ(n²) | Θ(n²) | O(1) |
| Merge Sort | Rekursif | Θ(n log n) | Θ(n log n) | Θ(n log n) | O(n) |

**Insertion Sort** (operasi dasar: perbandingan `A[j] > kunci`):
- Best case (data sudah terurut): C(n) = n − 1, jadi Θ(n).
- Worst case (data terurut terbalik): C(n) = Σ i dari 1 sampai n−1 = n(n−1)/2, jadi Θ(n²).
- Average case: rata-rata separuh dari worst case, sekitar n²/4, jadi Θ(n²).

**Merge Sort** (operasi dasar: perbandingan saat penggabungan):
- Relasi rekurensi: T(n) = 2T(n/2) + n − 1, dengan T(1) = 0.
- Teorema Master: a = 2, b = 2, d = 1, sehingga a = bᵈ dan T(n) ∈ Θ(n log n).
- Dengan substitusi n = 2ᵏ didapat T(n) = n log₂ n − n + 1.

## Analisis Perbandingan

> **TODO:** setelah benchmark dijalankan, lengkapi bagian bertanda `[ISI]` dengan angka dari tabel hasil.

**Kesesuaian dengan teori.** Pada data acak dan terbalik, waktu Insertion Sort naik sekitar 100 kali lipat ketika n naik 10 kali lipat (contoh: n = 10.000 ke 100.000, `[ISI: waktu]` ke `[ISI: waktu]`), sesuai pertumbuhan kuadratik Θ(n²). Waktu Merge Sort hanya naik sekitar 11 sampai 13 kali lipat pada kenaikan yang sama (`[ISI]` ke `[ISI]`), sesuai Θ(n log n). Jumlah perbandingan mengikuti pola yang sama: pada data terbalik berukuran 100.000, Insertion Sort melakukan `[ISI]` perbandingan, mendekati n(n−1)/2, sedangkan Merge Sort hanya `[ISI]`.

**Pengaruh kondisi data.** Waktu Merge Sort relatif stabil di ketiga skenario karena bergantung pada n, bukan urutan awal. Insertion Sort sangat dipengaruhi urutan awal: data terbalik adalah yang paling lambat, data acak sekitar setengahnya, dan data hampir terurut jauh lebih cepat. Pada n kecil (100 sampai 1.000) Insertion Sort setara atau lebih cepat, karena tidak ada beban rekursi dan alokasi array bantu. Titik ketika Merge Sort mulai lebih cepat pada data hampir terurut berada di sekitar n = `[ISI]`.

**Catatan tentang data.** Dataset hanya memiliki 74 tahun rilis yang berbeda sehingga banyak judul kembar tahunnya. Insertion Sort tidak menggeser elemen yang bernilai sama (sifat stabil), jadi pada data "terbalik" jumlah perbandingannya sedikit di bawah n(n−1)/2 (sekitar 92%), bukan tepat sama. Skenario "hampir terurut" juga bukan best case murni n − 1, karena 1% elemen di akhir tetap harus disisipkan, jadi pertumbuhannya tetap kuadratik dengan konstanta yang jauh lebih kecil.

**Kesimpulan.** Hasil empiris sesuai teori. Untuk pengurutan katalog dalam jumlah besar atau data acak, Merge Sort jauh lebih unggul. Insertion Sort hanya layak untuk n kecil atau data yang sudah hampir terurut.

## ADR Mini (Architecture Decision Record)

**ADR-001: Pemilihan algoritma pengurutan katalog berdasarkan kondisi data**

- **Status:** Diterima.
- **Konteks:** katalog diurutkan berdasarkan tahun rilis. Ada dua pola penggunaan: (a) judul baru ditambahkan sedikit demi sedikit ke katalog yang sudah terurut, dan (b) pengurutan ulang dari nol pada data besar atau acak.
- **Keputusan:** kedua algoritma disediakan lewat `SortStrategy`.
  - Gunakan **Insertion Sort** bila data hampir terurut atau pembaruan bersifat inkremental (sedikit elemen baru), bila n kecil (`[ISI: ambang n dari benchmark]`), atau bila memori sangat terbatas (O(1)).
  - Gunakan **Merge Sort** untuk pengurutan ulang dari nol, data besar, data acak, atau urutan awal yang tidak diketahui, karena waktunya terjamin Θ(n log n).
- **Konsekuensi:** Merge Sort membutuhkan memori tambahan O(n). Insertion Sort memburuk menjadi Θ(n²) bila asumsi "hampir terurut" tidak terpenuhi. Keduanya stabil, sehingga urutan judul dengan tahun sama tidak berubah. Strategy Pattern memungkinkan penambahan algoritma lain (misalnya hibrida) tanpa mengubah kode pemanggil.

## Pengujian Kebenaran

Menu 4 menjalankan pengujian otomatis: kasus batas (array kosong dan satu elemen), kebenaran urutan dan kestabilan pada data sintetis, kesesuaian jumlah perbandingan dengan teori (Insertion Sort: n−1 dan n(n−1)/2; Merge Sort: batas n log₂ n − n + 1), serta kesamaan hasil kedua algoritma pada dataset asli.

## Referensi

1. Bansal, S. *Netflix Movies and TV Shows* (dataset). Kaggle. https://www.kaggle.com/datasets/shivamb/netflix-shows
2. Cormen, T. H., Leiserson, C. E., Rivest, R. L., Stein, C. *Introduction to Algorithms*, 4th ed. MIT Press, 2022.
3. Levitin, A. *Introduction to the Design and Analysis of Algorithms*, 3rd ed. Pearson, 2012.
4. Neapolitan, R., Naimipour, K. *Foundations of Algorithms*. D.C. Heath and Company, 1996.
5. Materi kuliah Analisis Kompleksitas Algoritma, Fakultas Informatika, Telkom University.
6. Oracle. *Java SE API Documentation: System.nanoTime()*.
## Hasil Benchmark
Pengujian dilakukan pada dataset `netflix_titles.csv` (atribut `tahunRilis`) menggunakan mode **Benchmark Penuh** (`n = 100` s.d. `100.000`; `ulangan = 5` untuk `n <= 10.000` dan `ulangan = 3` untuk `n >= 50.000`).

### Ringkasan Utama
- **Titik potong waktu:** Pada `n = 100`, `Insertion Sort` lebih cepat di semua skenario (`0.0149–0.0336 ms` vs `0.0371–0.0444 ms`). Mulai `n = 5.000` ke atas, `Merge Sort` konsisten lebih cepat di semua skenario.
- **Lonjakan skala besar (`n = 100.000`):** Pada `TERBALIK`, `Insertion Sort` mencapai `24.032,8292 ms` (`4.596.816.269` perbandingan), sedangkan `Merge Sort` hanya `8,0326 ms` (`957.384` perbandingan).
- **Kasus `HAMPIR_TERURUT`:** Meskipun jauh lebih cepat daripada `ACAK` dan `TERBALIK` untuk `Insertion Sort`, pertumbuhannya tetap melampaui `Merge Sort` mulai `n = 5.000` (`226,9652 ms` vs `11,1700 ms` di `n = 100.000`).

### Tabel Hasil Benchmark

| Ukuran (`n`) | Skenario | Algoritma | Waktu Median (ms) | Jumlah Perbandingan | Ulangan |
| ---: | :--- | :--- | ---: | ---: | ---: |
| 100 | HAMPIR_TERURUT | Insertion Sort | 0.0149 | 128 | 5 |
| 100 | HAMPIR_TERURUT | Merge Sort | 0.0371 | 359 | 5 |
| 100 | ACAK | Insertion Sort | 0.0241 | 2.258 | 5 |
| 100 | ACAK | Merge Sort | 0.0444 | 536 | 5 |
| 100 | TERBALIK | Insertion Sort | 0.0336 | 4.676 | 5 |
| 100 | TERBALIK | Merge Sort | 0.0417 | 408 | 5 |
| 1.000 | HAMPIR_TERURUT | Insertion Sort | 0.0607 | 5.642 | 5 |
| 1.000 | HAMPIR_TERURUT | Merge Sort | 0.1255 | 5.104 | 5 |
| 1.000 | ACAK | Insertion Sort | 1.1127 | 231.528 | 5 |
| 1.000 | ACAK | Merge Sort | 0.1768 | 8.541 | 5 |
| 1.000 | TERBALIK | Insertion Sort | 2.2972 | 461.066 | 5 |
| 1.000 | TERBALIK | Merge Sort | 0.1304 | 5.924 | 5 |
| 5.000 | HAMPIR_TERURUT | Insertion Sort | 0.7270 | 122.457 | 5 |
| 5.000 | HAMPIR_TERURUT | Merge Sort | 0.5902 | 32.354 | 5 |
| 5.000 | ACAK | Insertion Sort | 31.8943 | 5.757.587 | 5 |
| 5.000 | ACAK | Merge Sort | 0.8845 | 54.319 | 5 |
| 5.000 | TERBALIK | Insertion Sort | 64.8333 | 11.498.344 | 5 |
| 5.000 | TERBALIK | Merge Sort | 0.5250 | 37.018 | 5 |
| 10.000 | HAMPIR_TERURUT | Insertion Sort | 2.2846 | 436.814 | 5 |
| 10.000 | HAMPIR_TERURUT | Merge Sort | 1.2778 | 69.744 | 5 |
| 10.000 | ACAK | Insertion Sort | 126.5208 | 23.281.199 | 5 |
| 10.000 | ACAK | Merge Sort | 1.8678 | 118.245 | 5 |
| 10.000 | TERBALIK | Insertion Sort | 248.8024 | 45.978.196 | 5 |
| 10.000 | TERBALIK | Merge Sort | 1.1474 | 79.344 | 5 |
| 50.000 | HAMPIR_TERURUT | Insertion Sort | 53.0869 | 11.465.504 | 3 |
| 50.000 | HAMPIR_TERURUT | Merge Sort | 5.4569 | 406.222 | 3 |
| 50.000 | ACAK | Insertion Sort | 2.788.7249 | 572.657.704 | 3 |
| 50.000 | ACAK | Merge Sort | 8.6206 | 702.569 | 3 |
| 50.000 | TERBALIK | Insertion Sort | 5.532.1738 | 1.149.267.762 | 3 |
| 50.000 | TERBALIK | Merge Sort | 5.4321 | 454.751 | 3 |
| 100.000 | HAMPIR_TERURUT | Insertion Sort | 226.9652 | 46.241.490 | 3 |
| 100.000 | HAMPIR_TERURUT | Merge Sort | 11.1700 | 862.908 | 3 |
| 100.000 | ACAK | Insertion Sort | 12.403.2843 | 2.311.898.309 | 3 |
| 100.000 | ACAK | Merge Sort | 25.1949 | 1.501.802 | 3 |
| 100.000 | TERBALIK | Insertion Sort | 24.032.8292 | 4.596.816.269 | 3 |
| 100.000 | TERBALIK | Merge Sort | 8.0326 | 957.384 | 3 |
