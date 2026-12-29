import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Benchmark {
    public static final int[] UKURAN_PENUH = {100, 1000, 5000, 10000, 50000, 100000};
    public static final int[] UKURAN_CEPAT = {100, 1000, 5000, 10000};

    public record Baris(int ukuran, PenyiapData.Skenario skenario, String algoritma,
                        double waktuMs, long perbandingan, int ulangan) {
    }

    private final PenyiapData penyiap;
    private final PrintStream out;

    public Benchmark(PenyiapData penyiap, PrintStream out) {
        this.penyiap = penyiap;
        this.out = out;
    }

    public List<Baris> jalankan(int[] daftarUkuran, SortStrategy[] strategi) {
        out.println("Pemanasan JVM...");
        panaskan(strategi);

        List<Baris> hasil = new ArrayList<>();
        out.printf("%-8s %-30s %-16s %16s %20s%n",
            "n", "Skenario", "Algoritma", "Waktu median(ms)", "Jumlah perbandingan");
        out.println("-".repeat(96));

        for (int ukuran : daftarUkuran) {
            if (ukuran >= 50000) {
                out.println("... n = " + ukuran + ", mohon tunggu (Insertion Sort bisa beberapa detik per percobaan)");
            }
            for (PenyiapData.Skenario skenario : PenyiapData.Skenario.values()) {
                Tontonan[] data = penyiap.skenario(skenario, ukuran);
                for (SortStrategy s : strategi) {
                    Baris baris = ukur(s, data, ukuran, skenario);
                    hasil.add(baris);
                    out.printf(Locale.ROOT, "%-8d %-30s %-16s %16.3f %20d%n",
                        baris.ukuran(), baris.skenario().label(), baris.algoritma(),
                        baris.waktuMs(), baris.perbandingan());
                }
            }
        }
        return hasil;
    }

    public void simpanCsv(List<Baris> hasil, Path file) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ukuran,skenario,algoritma,waktu_ms_median,jumlah_perbandingan,ulangan\n");
        for (Baris b : hasil) {
            sb.append(String.format(Locale.ROOT, "%d,%s,%s,%.4f,%d,%d\n",
                b.ukuran(), b.skenario().name(), b.algoritma(),
                b.waktuMs(), b.perbandingan(), b.ulangan()));
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    private void panaskan(SortStrategy[] strategi) {
        Tontonan[] contoh = penyiap.skenario(PenyiapData.Skenario.ACAK, 2000);
        for (int putaran = 0; putaran < 5; putaran++) {
            for (SortStrategy s : strategi) {
                s.urutkan(contoh.clone(), true);
            }
        }
    }

    private Baris ukur(SortStrategy strategi, Tontonan[] data, int ukuran, PenyiapData.Skenario skenario) {
        int ulangan = ukuran <= 10000 ? 5 : 3;
        long[] waktu = new long[ulangan];
        long perbandingan = 0;

        for (int r = 0; r < ulangan; r++) {
            Tontonan[] salinan = data.clone();
            System.gc();

            long mulai = System.nanoTime();
            strategi.urutkan(salinan, true);
            long selesai = System.nanoTime();

            waktu[r] = selesai - mulai;
            perbandingan = strategi.jumlahPerbandingan();
            if (!Verifikasi.terurut(salinan, true)) {
                throw new IllegalStateException(strategi.nama() + " menghasilkan urutan yang salah.");
            }
        }
        return new Baris(ukuran, skenario, strategi.nama(), median(waktu) / 1_000_000.0, perbandingan, ulangan);
    }

    private static long median(long[] nilai) {
        long[] salinan = nilai.clone();
        for (int i = 1; i < salinan.length; i++) {
            long kunci = salinan[i];
            int j = i - 1;
            while (j >= 0 && salinan[j] > kunci) {
                salinan[j + 1] = salinan[j];
                j--;
            }
            salinan[j + 1] = kunci;
        }
        return salinan[salinan.length / 2];
    }
}
