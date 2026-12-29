public class InsertionSort extends PengurutDasar {
    @Override
    public String nama() {
        return "Insertion Sort";
    }

    @Override
    public String pendekatan() {
        return "Iteratif";
    }

    @Override
    protected void proses(Tontonan[] data) {
        for (int i = 1; i < data.length; i++) {
            Tontonan kunci = data[i];
            int j = i - 1;
            while (j >= 0 && banding(data[j], kunci) > 0) {
                data[j + 1] = data[j];
                j--;
            }
            data[j + 1] = kunci;
        }
    }
}
