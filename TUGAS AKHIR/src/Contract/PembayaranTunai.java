package Contract;

import java.text.NumberFormat;
import java.util.Locale;
import Model.AlatSewa;
import Model.TransaksiSewa;

public class PembayaranTunai implements Pembayaran {
    private double uangDiterima;
    private double kembalian;

    public PembayaranTunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
        this.kembalian = 0.0;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public void setUangDiterima(double uangDiterima) {
        this.uangDiterima = uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public boolean prosesBayar(double nominal) {
        if (nominal <= 0) {
            return false;
        }
        if (this.uangDiterima >= nominal) {
            this.kembalian = this.uangDiterima - nominal;
            return true;
        }
        return false;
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
        sb.append("Metode Bayar   : TUNAI (CASH)\n");
        sb.append("Uang Diterima  : ").append(rupiah.format(this.uangDiterima)).append("\n");
        sb.append("Kembalian      : ").append(rupiah.format(this.kembalian)).append("\n");
        sb.append("==========================================\n");
        sb.append("  Terima kasih telah menyewa di toko kami \n");
        sb.append("==========================================\n");

        return sb.toString();
    }
}
