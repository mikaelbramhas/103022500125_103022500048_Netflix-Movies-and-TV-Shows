public interface SortStrategy {
    String nama();

    String pendekatan();

    void urutkan(Tontonan[] data, boolean menaik);

    long jumlahPerbandingan();
}
