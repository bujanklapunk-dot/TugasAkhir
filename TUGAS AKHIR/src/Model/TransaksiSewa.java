package Model;

import Contract.DapatDiasuransikan;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TransaksiSewa {
    private static final double PERSENTASE_DENDA_HARIAN = 0.25;

    private String idTransaksi;
    private Pelanggan pelanggan;
    private List<AlatSewa> daftarAlat;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembaliRencana;
    private int durasiHari;
    private boolean pakaiAsuransi;
    private double totalBiaya;
    private double denda;
    private boolean statusSelesai;

    public TransaksiSewa(Pelanggan pelanggan, int durasiHari, boolean pakaiAsuransi) {
        if (durasiHari <= 0) {
            throw new IllegalArgumentException("Durasi sewa minimal 1 hari.");
        }
        this.idTransaksi = "TRX-" + (System.currentTimeMillis() % 1000000);
        this.pelanggan = pelanggan;
        this.daftarAlat = new ArrayList<>();
        this.durasiHari = durasiHari;
        this.pakaiAsuransi = pakaiAsuransi;
        this.tanggalPinjam = LocalDate.now();
        this.tanggalKembaliRencana = this.tanggalPinjam.plusDays(durasiHari);
        this.totalBiaya = 0.0;
        this.denda = 0.0;
        this.statusSelesai = false;
    }

    public void tambahAlat(AlatSewa alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak valid.");
        }
        if (!alat.isStatusTersedia()) {
            throw new IllegalStateException("Alat " + alat.getNamaAlat() + " sedang disewa!");
        }
        this.daftarAlat.add(alat);
        hitungTotalTagihan();
    }

    public double hitungTotalTagihan() {
        double total = 0.0;
        for (AlatSewa alat : daftarAlat) {
            total += alat.hitungBiayaSewa(this.durasiHari);
            if (this.pakaiAsuransi && alat instanceof DapatDiasuransikan itemAsuransi) {
                total += itemAsuransi.hitungBiayaAsuransi(this.durasiHari);
            }
        }
        this.totalBiaya = total;
        return this.totalBiaya;
    }

    public double hitungDenda(LocalDate tanggalAktualKembali) {
        if (tanggalAktualKembali.isAfter(this.tanggalKembaliRencana)) {
            long hariTelat = ChronoUnit.DAYS.between(this.tanggalKembaliRencana, tanggalAktualKembali);
            double tarifHarianTotal = 0.0;
            for (AlatSewa alat : daftarAlat) {
                tarifHarianTotal += alat.getHargaSewaPerHari();
            }
            this.denda = hariTelat * (tarifHarianTotal * PERSENTASE_DENDA_HARIAN);
        } else {
            this.denda = 0.0;
        }
        return this.denda;
    }

    public void selesaikanPengembalian(LocalDate tanggalAktualKembali) {
        hitungDenda(tanggalAktualKembali);
        for (AlatSewa alat : daftarAlat) {
            alat.setStatusTersedia(true);
        }
        this.statusSelesai = true;
    }

    public String getIdTransaksi() { return idTransaksi; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public List<AlatSewa> getDaftarAlat() { return daftarAlat; }
    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public LocalDate getTanggalKembaliRencana() { return tanggalKembaliRencana; }
    public int getDurasiHari() { return durasiHari; }
    public boolean isPakaiAsuransi() { return pakaiAsuransi; }
    public double getTotalBiaya() { return totalBiaya; }
    public double getDenda() { return denda; }
    public boolean isStatusSelesai() { return statusSelesai; }
}

