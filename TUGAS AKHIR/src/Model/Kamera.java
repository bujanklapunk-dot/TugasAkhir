package Model;

import Contract.DapatDiasuransikan;

public class Kamera extends AlatSewa implements DapatDiasuransikan {
    private static final double DISKON_SEWA_LAMA = 0.10;
    private static final double TARIF_ASURANSI_HARIAN = 20000.0;

    private int resolusiMP;
    private String tipeSensor;

    public Kamera(String kodeAlat, String namaAlat, double hargaSewaPerHari, int resolusiMP, String tipeSensor) {
        super(kodeAlat, namaAlat, hargaSewaPerHari);
        this.resolusiMP = resolusiMP;
        this.tipeSensor = tipeSensor;
    }

    public int getResolusiMP() {
        return resolusiMP;
    }

    public String getTipeSensor() {
        return tipeSensor;
    }

    @Override
    public double hitungBiayaSewa(int durasiHari) {
        double total = getHargaSewaPerHari() * durasiHari;
        if (durasiHari > 3) {
            total -= (total * DISKON_SEWA_LAMA);
        }
        return total;
    }

    @Override
    public double hitungBiayaAsuransi(int durasiHari) {
        return TARIF_ASURANSI_HARIAN * durasiHari;
    }

    @Override
    public String getDeskripsiDetail() {
        return String.format("Kamera %s | Sensor: %s | Resolusi: %d MP",
                getNamaAlat(), tipeSensor, resolusiMP);
    }
}
