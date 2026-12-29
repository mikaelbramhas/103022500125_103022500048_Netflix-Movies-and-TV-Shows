import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final PrintStream OUT = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final int BARIS_TAMPIL = 10;

    public static void main(String[] args) throws IOException {
        Path file = PemuatDataset.cariFile(args.length > 0 ? args[0] : null);
        if (file == null) {
            OUT.println("File netflix_titles.csv tidak ditemukan.");
            OUT.println("Letakkan di folder data/ lalu jalankan program dari folder utama proyek,");
            OUT.println("atau berikan lokasinya sebagai argumen: java -cp out Main <lokasi-file>");
            return;
        }

        Tontonan[] katalog = PemuatDataset.muat(file);
        OUT.println("=== Pengurut Katalog Netflix Berdasarkan Tahun Rilis ===");
        OUT.println("Sumber data : " + file);
        OUT.println("Jumlah judul: " + katalog.length);

        Scanner masukan = new Scanner(System.in, StandardCharsets.UTF_8);
        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            int pilihan = bacaPilihan(masukan, 1, 5);
            switch (pilihan) {
                case 1 -> urutkanKatalog(masukan, katalog);
                case 2 -> jalankanBenchmark(katalog, Benchmark.UKURAN_PENUH);
                case 3 -> jalankanBenchmark(katalog, Benchmark.UKURAN_CEPAT);
                case 4 -> Verifikasi.jalankan(OUT, katalog);
                default -> berjalan = false;
            }
        }
        OUT.println("Selesai.");
    }

    private static void tampilkanMenu() {
        OUT.println();
        OUT.println("--- MENU ---");
        OUT.println("1. Urutkan katalog (pilih algoritma, arah, dan tipe)");
        OUT.println("2. Benchmark penuh  (n = 100 sampai 100.000, 3 skenario)");
        OUT.println("3. Benchmark cepat  (n = 100 sampai 10.000, 3 skenario)");
        OUT.println("4. Verifikasi kebenaran algoritma");
        OUT.println("5. Keluar");
    }

    private static void urutkanKatalog(Scanner masukan, Tontonan[] katalog) {
        OUT.println("Pilih algoritma:");
        OUT.println("  1. Insertion Sort (iteratif)");
        OUT.println("  2. Merge Sort (rekursif)");
        SortStrategy strategi = bacaPilihan(masukan, 1, 2) == 1 ? new InsertionSort() : new MergeSort();

        OUT.println("Pilih arah pengurutan:");
        OUT.println("  1. Menaik  (tahun rilis lama ke baru)");
        OUT.println("  2. Menurun (tahun rilis baru ke lama)");
        boolean menaik = bacaPilihan(masukan, 1, 2) == 1;

        OUT.println("Pilih tipe tontonan:");
        OUT.println("  1. Semua");
        OUT.println("  2. Movie");
        OUT.println("  3. TV Show");
        int tipe = bacaPilihan(masukan, 1, 3);
        Tontonan[] data = saring(katalog, tipe == 1 ? null : (tipe == 2 ? "Movie" : "TV Show"));

        long mulai = System.nanoTime();
        strategi.urutkan(data, menaik);
        long selesai = System.nanoTime();

        OUT.println();
        OUT.printf(Locale.ROOT, "%-20s: %s (%s)%n", "Algoritma", strategi.nama(), strategi.pendekatan());
        OUT.printf(Locale.ROOT, "%-20s: %d%n", "Jumlah data", data.length);
        OUT.printf(Locale.ROOT, "%-20s: %s%n", "Arah", menaik ? "menaik" : "menurun");
        OUT.printf(Locale.ROOT, "%-20s: %.3f ms%n", "Waktu eksekusi", (selesai - mulai) / 1_000_000.0);
        OUT.printf(Locale.ROOT, "%-20s: %d%n", "Jumlah perbandingan", strategi.jumlahPerbandingan());
        OUT.println();

        tampilkanBaris("%d judul pertama", data, 0, Math.min(BARIS_TAMPIL, data.length));
        if (data.length > BARIS_TAMPIL) {
            int awalAkhir = Math.max(BARIS_TAMPIL, data.length - BARIS_TAMPIL);
            tampilkanBaris("%d judul terakhir", data, awalAkhir, data.length);
        }
    }

    private static Tontonan[] saring(Tontonan[] katalog, String tipe) {
        if (tipe == null) {
            return katalog.clone();
        }
        int jumlah = 0;
        for (Tontonan t : katalog) {
            if (t.tipe().equals(tipe)) {
                jumlah++;
            }
        }
        Tontonan[] hasil = new Tontonan[jumlah];
        int posisi = 0;
        for (Tontonan t : katalog) {
            if (t.tipe().equals(tipe)) {
                hasil[posisi++] = t;
            }
        }
        return hasil;
    }

    private static void tampilkanBaris(String judulBagian, Tontonan[] data, int dari, int sampai) {
        OUT.println(String.format(judulBagian, sampai - dari) + ":");
        OUT.printf("%-6s %-8s %-44s %s%n", "Tahun", "Tipe", "Judul", "Genre");
        for (int i = dari; i < sampai; i++) {
            Tontonan t = data[i];
            OUT.printf("%-6d %-8s %-44s %s%n",
                t.tahunRilis(), t.tipe(), potong(t.judul(), 44), potong(t.genre(), 50));
        }
        OUT.println();
    }

    private static String potong(String teks, int maksimum) {
        if (teks.length() <= maksimum) {
            return teks;
        }
        return teks.substring(0, maksimum - 3) + "...";
    }

    private static void jalankanBenchmark(Tontonan[] katalog, int[] ukuran) throws IOException {
        PenyiapData penyiap = new PenyiapData(katalog, 42L);
        Benchmark benchmark = new Benchmark(penyiap, OUT);
        SortStrategy[] strategi = {new InsertionSort(), new MergeSort()};

        List<Benchmark.Baris> hasil = benchmark.jalankan(ukuran, strategi);

        Path keluaran = Path.of("hasil", "hasil_benchmark.csv");
        benchmark.simpanCsv(hasil, keluaran);
        OUT.println();
        OUT.println("Hasil disimpan ke: " + keluaran.toAbsolutePath());
    }

    private static int bacaPilihan(Scanner masukan, int minimum, int maksimum) {
        while (true) {
            OUT.print("Pilihan [" + minimum + "-" + maksimum + "]: ");
            if (!masukan.hasNextLine()) {
                return maksimum == 5 ? 5 : minimum;
            }
            String baris = masukan.nextLine().trim();
            try {
                int nilai = Integer.parseInt(baris);
                if (nilai >= minimum && nilai <= maksimum) {
                    return nilai;
                }
            } catch (NumberFormatException e) {
                OUT.println("Masukkan angka.");
                continue;
            }
            OUT.println("Pilihan di luar rentang.");
        }
    }
}
