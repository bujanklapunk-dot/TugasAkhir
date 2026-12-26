package Model;

public abstract class AlatSewa {
    private String kodeAlat;
    private String namaAlat;
    private double hargaSewaPerHari;
    private boolean statusTersedia;

    public AlatSewa(String kodeAlat, String namaAlat, double hargaSewaPerHari) {
        this.kodeAlat = kodeAlat;
        this.namaAlat = namaAlat;
        setHargaSewaPerHari(hargaSewaPerHari);
        this.statusTersedia = true;
    }

    public String getKodeAlat() {
        return kodeAlat;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public void setNamaAlat(String namaAlat) {
        if (namaAlat != null && !namaAlat.trim().isEmpty()) {
            this.namaAlat = namaAlat;
        }
    }

    public double getHargaSewaPerHari() {
        return hargaSewaPerHari;
    }

    public void setHargaSewaPerHari(double hargaSewaPerHari) {
        if (hargaSewaPerHari < 0) {
            throw new IllegalArgumentException("Harga sewa tidak boleh negatif.");
        }
        this.hargaSewaPerHari = hargaSewaPerHari;
    }

    public boolean isStatusTersedia() {
        return statusTersedia;
    }

    public void setStatusTersedia(boolean statusTersedia) {
        this.statusTersedia = statusTersedia;
    }

    public abstract double hitungBiayaSewa(int durasiHari);
    public abstract String getDeskripsiDetail();

    @Override
    public String toString() {
        return kodeAlat + " - " + namaAlat + " (Rp " + (long) hargaSewaPerHari + "/hari)";
    }
}
