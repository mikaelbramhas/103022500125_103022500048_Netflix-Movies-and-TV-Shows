import java.util.Random;

public final class PenyiapData {
    public enum Skenario {
        HAMPIR_TERURUT("Hampir terurut (best case)"),
        ACAK("Acak (average case)"),
        TERBALIK("Terurut terbalik (worst case)");

        private final String label;

        Skenario(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final Tontonan[] asli;
    private final long seed;

    public PenyiapData(Tontonan[] asli, long seed) {
        this.asli = asli;
        this.seed = seed;
    }

    public Tontonan[] skenario(Skenario skenario, int ukuran) {
        Tontonan[] dasar = dasarAcak(ukuran);
        return switch (skenario) {
            case ACAK -> dasar;
            case TERBALIK -> terbalik(dasar);
            case HAMPIR_TERURUT -> hampirTerurut(dasar);
        };
    }

    public Tontonan[] dasarAcak(int ukuran) {
        Random acak = new Random(seed + ukuran);
        if (ukuran <= asli.length) {
            return sampel(ukuran, acak);
        }
        int siklus = ukuran / asli.length;
        int sisa = ukuran % asli.length;
        Tontonan[] hasil = new Tontonan[ukuran];
        int posisi = 0;
        for (int s = 0; s < siklus; s++) {
            for (int i = 0; i < asli.length; i++) {
                hasil[posisi++] = asli[i];
            }
        }
        Tontonan[] tambahan = sampel(sisa, acak);
        for (int i = 0; i < sisa; i++) {
            hasil[posisi++] = tambahan[i];
        }
        kocok(hasil, acak);
        return hasil;
    }

    private Tontonan[] sampel(int jumlah, Random acak) {
        Tontonan[] salinan = asli.clone();
        Tontonan[] hasil = new Tontonan[jumlah];
        for (int i = 0; i < jumlah; i++) {
            int j = i + acak.nextInt(salinan.length - i);
            Tontonan tukar = salinan[i];
            salinan[i] = salinan[j];
            salinan[j] = tukar;
            hasil[i] = salinan[i];
        }
        return hasil;
    }

    private void kocok(Tontonan[] data, Random acak) {
        for (int i = data.length - 1; i > 0; i--) {
            int j = acak.nextInt(i + 1);
            Tontonan tukar = data[i];
            data[i] = data[j];
            data[j] = tukar;
        }
    }

    private Tontonan[] terbalik(Tontonan[] dasar) {
        new MergeSort().urutkan(dasar, false);
        return dasar;
    }

    private Tontonan[] hampirTerurut(Tontonan[] dasar) {
        int total = dasar.length;
        int tambahan = Math.max(1, total / 100);
        int panjangTerurut = total - tambahan;

        Tontonan[] terurut = new Tontonan[panjangTerurut];
        System.arraycopy(dasar, 0, terurut, 0, panjangTerurut);
        new MergeSort().urutkan(terurut, true);

        Tontonan[] hasil = new Tontonan[total];
        System.arraycopy(terurut, 0, hasil, 0, panjangTerurut);
        System.arraycopy(dasar, panjangTerurut, hasil, panjangTerurut, tambahan);
        return hasil;
    }
}
