package Model;

public class Aksesoris extends AlatSewa {
    private String kategori;
    private double beratGram;

    public Aksesoris(String kodeAlat, String namaAlat, double hargaSewaPerHari, String kategori, double beratGram) {
        super(kodeAlat, namaAlat, hargaSewaPerHari);
        this.kategori = kategori;
        this.beratGram = beratGram;
    }

    public String getKategori() {
        return kategori;
    }

    public double getBeratGram() {
        return beratGram;
    }

    @Override
    public double hitungBiayaSewa(int durasiHari) {
        return getHargaSewaPerHari() * durasiHari;
    }

    @Override
    public String getDeskripsiDetail() {
        return String.format("Aksesoris %s [%s] | Berat: %.0f gram",
                getNamaAlat(), kategori, beratGram);
    }
}
