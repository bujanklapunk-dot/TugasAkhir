package Model;

import Contract.DapatDiasuransikan;

public class Lensa extends AlatSewa implements DapatDiasuransikan {
    private static final double TARIF_ASURANSI_HARIAN = 10000.0;

    private String focalLength;
    private String aperture;

    public Lensa(String kodeAlat, String namaAlat, double hargaSewaPerHari, String focalLength, String aperture) {
        super(kodeAlat, namaAlat, hargaSewaPerHari);
        this.focalLength = focalLength;
        this.aperture = aperture;
    }

    public String getFocalLength() {
        return focalLength;
    }

    public String getAperture() {
        return aperture;
    }

    @Override
    public double hitungBiayaSewa(int durasiHari) {
        return getHargaSewaPerHari() * durasiHari;
    }

    @Override
    public double hitungBiayaAsuransi(int durasiHari) {
        return TARIF_ASURANSI_HARIAN * durasiHari;
    }

    @Override
    public String getDeskripsiDetail() {
        return String.format("Lensa %s | Focal Length: %s | Aperture: %s",
                getNamaAlat(), focalLength, aperture);
    }
}
