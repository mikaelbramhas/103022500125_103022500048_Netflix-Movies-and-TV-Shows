public abstract class PengurutDasar implements SortStrategy {
    private long perbandingan;
    private boolean menaik;

    @Override
    public final void urutkan(Tontonan[] data, boolean menaik) {
        this.menaik = menaik;
        this.perbandingan = 0;
        proses(data);
    }

    protected abstract void proses(Tontonan[] data);

    protected final int banding(Tontonan x, Tontonan y) {
        perbandingan++;
        int hasil = Integer.compare(x.tahunRilis(), y.tahunRilis());
        return menaik ? hasil : -hasil;
    }

    @Override
    public final long jumlahPerbandingan() {
        return perbandingan;
    }
}
