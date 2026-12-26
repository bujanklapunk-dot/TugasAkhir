package Controller;

import Contract.Pembayaran;
import Database.RentalDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import Model.AlatSewa;
import Model.TransaksiSewa;

public class RentalManager {
    private RentalDAO dao;

    public RentalManager() {
        this.dao = new RentalDAO();
    }

    public void tambahAlatKeInventaris(AlatSewa alat) {
        try {
            dao.insertAlat(alat);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan alat ke MySQL: " + e.getMessage(), e);
        }
    }

    public List<AlatSewa> getSemuaInventaris() {
        try {
            return dao.getAllAlat();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat inventaris dari MySQL: " + e.getMessage(), e);
        }
    }

    public List<AlatSewa> cariAlatTersedia() {
        List<AlatSewa> tersedia = new ArrayList<>();
        for (AlatSewa alat : getSemuaInventaris()) {
            if (alat.isStatusTersedia()) {
                tersedia.add(alat);
            }
        }
        return tersedia;
    }

    public String buatTransaksi(TransaksiSewa trx, Pembayaran metodeBayar) {
        if (trx.getDaftarAlat().isEmpty()) {
            throw new IllegalStateException("Pilih minimal 1 alat sebelum checkout.");
        }

        double totalTagihan = trx.hitungTotalTagihan();
        if (!metodeBayar.prosesBayar(totalTagihan)) {
            throw new IllegalArgumentException("Pembayaran gagal! Periksa nominal uang atau kode referensi.");
        }

        try {
            dao.simpanTransaksi(trx);
            for (AlatSewa alat : trx.getDaftarAlat()) {
                alat.setStatusTersedia(false);
            }
            return metodeBayar.cetakStruk(trx);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan transaksi ke MySQL: " + e.getMessage(), e);
        }
    }

    public double prosesPengembalian(String idTransaksi, LocalDate tanggalAktualKembali) {
        try {
            return dao.prosesPengembalianDB(idTransaksi, tanggalAktualKembali);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses pengembalian di MySQL: " + e.getMessage(), e);
        }
    }
}
