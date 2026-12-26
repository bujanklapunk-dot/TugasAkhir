package Contract;

import java.text.NumberFormat;
import java.util.Locale;
import Model.AlatSewa;
import Model.TransaksiSewa;

public class PembayaranQRIS implements Pembayaran {
    private String kodeReferensi;
    private String namaPenyedia;

    public PembayaranQRIS(String kodeReferensi, String namaPenyedia) {
        this.kodeReferensi = kodeReferensi;
        this.namaPenyedia = namaPenyedia;
    }

    public String getKodeReferensi() {
        return kodeReferensi;
    }

    public String getNamaPenyedia() {
        return namaPenyedia;
    }

    @Override
    public boolean prosesBayar(double nominal) {
        return nominal > 0 && this.kodeReferensi != null && !this.kodeReferensi.trim().isEmpty();
    }

    @Override
    public String cetakStruk(TransaksiSewa transaksi) {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        StringBuilder sb = new StringBuilder();

        sb.append("==========================================\n");
        sb.append("          STRUK PENYEWAAN KAMERA          \n");
        sb.append("==========================================\n");
        sb.append("ID Transaksi   : ").append(transaksi.getIdTransaksi()).append("\n");
        sb.append("Penyewa        : ").append(transaksi.getPelanggan().getNama()).append("\n");
        sb.append("No. Telepon    : ").append(transaksi.getPelanggan().getNoTelepon()).append("\n");
        sb.append("Tgl Pinjam     : ").append(transaksi.getTanggalPinjam()).append("\n");
        sb.append("Tgl Kembali    : ").append(transaksi.getTanggalKembaliRencana()).append("\n");
        sb.append("Durasi Sewa    : ").append(transaksi.getDurasiHari()).append(" Hari\n");
        sb.append("------------------------------------------\n");
        sb.append("DAFTAR ALAT DISEWA:\n");

        for (AlatSewa alat : transaksi.getDaftarAlat()) {
            double subtotalAlat = alat.hitungBiayaSewa(transaksi.getDurasiHari());
            sb.append(String.format("- %s (%s)\n  Subtotal: %s\n",
                    alat.getNamaAlat(),
                    alat.getKodeAlat(),
                    rupiah.format(subtotalAlat)));
        }

        sb.append("------------------------------------------\n");
        sb.append("Asuransi       : ").append(transaksi.isPakaiAsuransi() ? "Ya" : "Tidak").append("\n");
        sb.append("Total Tagihan  : ").append(rupiah.format(transaksi.getTotalBiaya())).append("\n");
        sb.append("Metode Bayar   : QRIS (").append(this.namaPenyedia).append(")\n");
        sb.append("No. Referensi  : ").append(this.kodeReferensi).append("\n");
        sb.append("Status Bayar   : LUNAS\n");
        sb.append("==========================================\n");
        sb.append("  Terima kasih telah menyewa di toko kami \n");
        sb.append("==========================================\n");

        return sb.toString();
    }
}
