import java.io.PrintStream;
import java.util.Random;

public final class Verifikasi {
    private Verifikasi() {
    }

    public static boolean terurut(Tontonan[] data, boolean menaik) {
        for (int i = 1; i < data.length; i++) {
            int selisih = Integer.compare(data[i - 1].tahunRilis(), data[i].tahunRilis());
            if (menaik ? selisih > 0 : selisih < 0) {
                return false;
            }
        }
        return true;
    }

    public static boolean jalankan(PrintStream out, Tontonan[] katalog) {
        out.println("=== Verifikasi kebenaran algoritma ===");
        boolean semuaLulus = true;
        semuaLulus &= laporkan(out, "Array kosong dan satu elemen", ujiKasusBatas());
        semuaLulus &= laporkan(out, "Urut benar, stabil, dan tidak ada data hilang (data sintetis)", ujiSintetis());
        semuaLulus &= laporkan(out, "Jumlah perbandingan sesuai teori (n = 10 dan n = 8)", ujiJumlahPerbandingan());
        semuaLulus &= laporkan(out, "Hasil Insertion Sort = hasil Merge Sort pada dataset asli", ujiDatasetAsli(katalog));
        out.println(semuaLulus ? "SEMUA PENGUJIAN LULUS." : "ADA PENGUJIAN YANG GAGAL.");
        return semuaLulus;
    }

    private static boolean laporkan(PrintStream out, String nama, boolean lulus) {
        out.printf("[%s] %s%n", lulus ? "LULUS" : "GAGAL", nama);
        return lulus;
    }

    private static SortStrategy[] semuaStrategi() {
        return new SortStrategy[] {new InsertionSort(), new MergeSort()};
    }

    private static boolean ujiKasusBatas() {
        for (SortStrategy s : semuaStrategi()) {
            Tontonan[] kosong = new Tontonan[0];
            s.urutkan(kosong, true);
            Tontonan[] satu = {new Tontonan("Movie", "A", 2000, "x")};
            s.urutkan(satu, true);
            if (kosong.length != 0 || satu.length != 1 || satu[0].tahunRilis() != 2000) {
                return false;
            }
        }
        return true;
    }

    private static boolean ujiSintetis() {
        Random acak = new Random(7);
        for (SortStrategy s : semuaStrategi()) {
            for (boolean menaik : new boolean[] {true, false}) {
                for (int percobaan = 0; percobaan < 200; percobaan++) {
                    int n = 1 + acak.nextInt(60);
                    Tontonan[] data = new Tontonan[n];
                    for (int i = 0; i < n; i++) {
                        data[i] = new Tontonan("Movie", String.valueOf(i), 2000 + acak.nextInt(5), "x");
                    }
                    s.urutkan(data, menaik);
                    if (!terurut(data, menaik) || !stabilDanLengkap(data, n)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean stabilDanLengkap(Tontonan[] hasil, int n) {
        boolean[] terlihat = new boolean[n];
        for (int i = 0; i < hasil.length; i++) {
            int indeksAsal = Integer.parseInt(hasil[i].judul());
            if (terlihat[indeksAsal]) {
                return false;
            }
            terlihat[indeksAsal] = true;
            if (i > 0 && hasil[i - 1].tahunRilis() == hasil[i].tahunRilis()
                && Integer.parseInt(hasil[i - 1].judul()) > indeksAsal) {
                return false;
            }
        }
        return true;
    }

    private static boolean ujiJumlahPerbandingan() {
        int n = 10;
        Tontonan[] terurutNaik = buatBerurutan(n, true);
        Tontonan[] terurutTurun = buatBerurutan(n, false);

        InsertionSort insertion = new InsertionSort();
        insertion.urutkan(terurutNaik.clone(), true);
        long insertionBest = insertion.jumlahPerbandingan();
        insertion.urutkan(terurutTurun.clone(), true);
        long insertionWorst = insertion.jumlahPerbandingan();
        if (insertionBest != n - 1 || insertionWorst != (long) n * (n - 1) / 2) {
            return false;
        }

        MergeSort merge = new MergeSort();
        Tontonan[] delapanTerurut = buatBerurutan(8, true);
        merge.urutkan(delapanTerurut, true);
        if (merge.jumlahPerbandingan() != 12) {
            return false;
        }
        Random acak = new Random(11);
        for (int percobaan = 0; percobaan < 100; percobaan++) {
            Tontonan[] data = new Tontonan[8];
            for (int i = 0; i < 8; i++) {
                data[i] = new Tontonan("Movie", String.valueOf(i), acak.nextInt(1000), "x");
            }
            merge.urutkan(data, true);
            if (merge.jumlahPerbandingan() > 8 * 3 - 8 + 1) {
                return false;
            }
        }
        return true;
    }

    private static Tontonan[] buatBerurutan(int n, boolean naik) {
        Tontonan[] data = new Tontonan[n];
        for (int i = 0; i < n; i++) {
            int tahun = naik ? 1900 + i : 1900 + n - i;
            data[i] = new Tontonan("Movie", String.valueOf(i), tahun, "x");
        }
        return data;
    }

    private static boolean ujiDatasetAsli(Tontonan[] katalog) {
        int[] ukuran = {Math.min(1000, katalog.length), katalog.length};
        for (int n : ukuran) {
            for (boolean menaik : new boolean[] {true, false}) {
                Tontonan[] untukInsertion = new Tontonan[n];
                System.arraycopy(katalog, 0, untukInsertion, 0, n);
                Tontonan[] untukMerge = untukInsertion.clone();

                new InsertionSort().urutkan(untukInsertion, menaik);
                new MergeSort().urutkan(untukMerge, menaik);

                if (!terurut(untukInsertion, menaik) || !terurut(untukMerge, menaik)) {
                    return false;
                }
                for (int i = 0; i < n; i++) {
                    if (untukInsertion[i] != untukMerge[i]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
