import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PemuatDataset {
    private static final String[] LOKASI_KANDIDAT = {
        "data/netflix_titles.csv",
        "netflix_titles.csv",
        "../data/netflix_titles.csv",
        "src/netflix_titles.csv"
    };

    private PemuatDataset() {
    }

    public static Path cariFile(String lokasiDiminta) {
        if (lokasiDiminta != null) {
            Path langsung = Path.of(lokasiDiminta);
            return Files.isRegularFile(langsung) ? langsung : null;
        }
        for (String lokasi : LOKASI_KANDIDAT) {
            Path kandidat = Path.of(lokasi);
            if (Files.isRegularFile(kandidat)) {
                return kandidat;
            }
        }
        return null;
    }

    public static Tontonan[] muat(Path file) throws IOException {
        String isi = Files.readString(file, StandardCharsets.UTF_8);
        if (!isi.isEmpty() && isi.charAt(0) == '\uFEFF') {
            isi = isi.substring(1);
        }
        List<List<String>> semuaRecord = urai(isi);
        if (semuaRecord.isEmpty()) {
            return new Tontonan[0];
        }

        List<String> header = semuaRecord.get(0);
        int kolomTipe = header.indexOf("type");
        int kolomJudul = header.indexOf("title");
        int kolomTahun = header.indexOf("release_year");
        int kolomGenre = header.indexOf("listed_in");
        if (kolomTipe < 0 || kolomJudul < 0 || kolomTahun < 0 || kolomGenre < 0) {
            throw new IOException("Kolom type, title, release_year, atau listed_in tidak ditemukan pada header CSV.");
        }
        int kolomTerjauh = Math.max(Math.max(kolomTipe, kolomJudul), Math.max(kolomTahun, kolomGenre));

        List<Tontonan> hasil = new ArrayList<>();
        for (int i = 1; i < semuaRecord.size(); i++) {
            List<String> record = semuaRecord.get(i);
            if (record.size() <= kolomTerjauh) {
                continue;
            }
            int tahun;
            try {
                tahun = Integer.parseInt(record.get(kolomTahun).trim());
            } catch (NumberFormatException e) {
                continue;
            }
            hasil.add(new Tontonan(
                record.get(kolomTipe).trim(),
                record.get(kolomJudul).trim(),
                tahun,
                record.get(kolomGenre).trim()));
        }
        return hasil.toArray(new Tontonan[0]);
    }

    private static List<List<String>> urai(String teks) {
        List<List<String>> semua = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder sel = new StringBuilder();
        boolean dalamKutip = false;
        int panjang = teks.length();

        for (int i = 0; i < panjang; i++) {
            char c = teks.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < panjang && teks.charAt(i + 1) == '"') {
                        sel.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    sel.append(c);
                }
            } else if (c == '"') {
                dalamKutip = true;
            } else if (c == ',') {
                record.add(sel.toString());
                sel.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < panjang && teks.charAt(i + 1) == '\n') {
                    i++;
                }
                record.add(sel.toString());
                sel.setLength(0);
                tambahJikaTidakKosong(semua, record);
                record = new ArrayList<>();
            } else {
                sel.append(c);
            }
        }
        if (sel.length() > 0 || !record.isEmpty()) {
            record.add(sel.toString());
            tambahJikaTidakKosong(semua, record);
        }
        return semua;
    }

    private static void tambahJikaTidakKosong(List<List<String>> semua, List<String> record) {
        boolean barisKosong = record.size() == 1 && record.get(0).isEmpty();
        if (!barisKosong) {
            semua.add(record);
        }
    }
}
