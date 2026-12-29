public class MergeSort extends PengurutDasar {
    @Override
    public String nama() {
        return "Merge Sort";
    }

    @Override
    public String pendekatan() {
        return "Rekursif";
    }

    @Override
    protected void proses(Tontonan[] data) {
        if (data.length < 2) {
            return;
        }
        Tontonan[] bantu = new Tontonan[data.length];
        urutRekursif(data, bantu, 0, data.length - 1);
    }

    private void urutRekursif(Tontonan[] data, Tontonan[] bantu, int kiri, int kanan) {
        if (kiri >= kanan) {
            return;
        }
        int tengah = kiri + (kanan - kiri) / 2;
        urutRekursif(data, bantu, kiri, tengah);
        urutRekursif(data, bantu, tengah + 1, kanan);
        gabung(data, bantu, kiri, tengah, kanan);
    }

    private void gabung(Tontonan[] data, Tontonan[] bantu, int kiri, int tengah, int kanan) {
        for (int idx = kiri; idx <= kanan; idx++) {
            bantu[idx] = data[idx];
        }
        int i = kiri;
        int j = tengah + 1;
        int k = kiri;
        while (i <= tengah && j <= kanan) {
            if (banding(bantu[i], bantu[j]) <= 0) {
                data[k++] = bantu[i++];
            } else {
                data[k++] = bantu[j++];
            }
        }
        while (i <= tengah) {
            data[k++] = bantu[i++];
        }
        while (j <= kanan) {
            data[k++] = bantu[j++];
        }
    }
}
