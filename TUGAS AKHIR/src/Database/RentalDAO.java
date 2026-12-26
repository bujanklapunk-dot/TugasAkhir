package Database;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import Model.*;

public class RentalDAO {

    public void insertAlat(AlatSewa alat) throws SQLException {
        String sql = "INSERT INTO alat_sewa VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDb.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, alat.getKodeAlat());
            ps.setString(3, alat.getNamaAlat());
            ps.setDouble(4, alat.getHargaSewaPerHari());
            ps.setBoolean(5, alat.isStatusTersedia());

            if (alat instanceof Kamera k) {
                ps.setString(2, "Kamera");
                ps.setString(6, String.valueOf(k.getResolusiMP()));
                ps.setString(7, k.getTipeSensor());
            } else if (alat instanceof Lensa l) {
                ps.setString(2, "Lensa");
                ps.setString(6, l.getFocalLength());
                ps.setString(7, l.getAperture());
            } else if (alat instanceof Aksesoris a) {
                ps.setString(2, "Aksesoris");
                ps.setString(6, a.getKategori());
                ps.setString(7, String.valueOf(a.getBeratGram()));
            }
            ps.executeUpdate();
        }
    }

    public List<AlatSewa> getAllAlat() throws SQLException {
        List<AlatSewa> list = new ArrayList<>();
        String sql = "SELECT * FROM alat_sewa";

        try (Connection conn = KoneksiDb.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String kode = rs.getString("kode_alat");
                String jenis = rs.getString("jenis_alat");
                String nama = rs.getString("nama_alat");
                double harga = rs.getDouble("harga_sewa_per_hari");
                boolean tersedia = rs.getBoolean("status_tersedia");
                String spec1 = rs.getString("spec_1");
                String spec2 = rs.getString("spec_2");

                AlatSewa alat = switch (jenis) {
                    case "Kamera" -> new Kamera(kode, nama, harga, Integer.parseInt(spec1), spec2);
                    case "Lensa" -> new Lensa(kode, nama, harga, spec1, spec2);
                    default -> new Aksesoris(kode, nama, harga, spec1, Double.parseDouble(spec2));
                };
                alat.setStatusTersedia(tersedia);
                list.add(alat);
            }
        }
        return list;
    }

    public void simpanTransaksi(TransaksiSewa trx) throws SQLException {
        String sqlPelanggan = "INSERT INTO pelanggan VALUES (?, ?, ?, ?)";
        String sqlTrx = "INSERT INTO transaksi_sewa VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, kode_alat, subtotal) VALUES (?, ?, ?)";
        String sqlUpdateAlat = "UPDATE alat_sewa SET status_tersedia = FALSE WHERE kode_alat = ?";

        Connection conn = KoneksiDb.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psPlg = conn.prepareStatement(sqlPelanggan)) {
                Pelanggan p = trx.getPelanggan();
                psPlg.setString(1, p.getIdPelanggan());
                psPlg.setString(2, p.getNama());
                psPlg.setString(3, p.getNoKTP());
                psPlg.setString(4, p.getNoTelepon());
                psPlg.executeUpdate();
            }

            try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                psTrx.setString(1, trx.getIdTransaksi());
                psTrx.setString(2, trx.getPelanggan().getIdPelanggan());
                psTrx.setDate(3, Date.valueOf(trx.getTanggalPinjam()));
                psTrx.setDate(4, Date.valueOf(trx.getTanggalKembaliRencana()));
                psTrx.setInt(5, trx.getDurasiHari());
                psTrx.setBoolean(6, trx.isPakaiAsuransi());
                psTrx.setDouble(7, trx.getTotalBiaya());
                psTrx.setDouble(8, 0.0);
                psTrx.setBoolean(9, false);
                psTrx.executeUpdate();
            }

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdateAlat)) {
                for (AlatSewa alat : trx.getDaftarAlat()) {
                    psDet.setString(1, trx.getIdTransaksi());
                    psDet.setString(2, alat.getKodeAlat());
                    psDet.setDouble(3, alat.hitungBiayaSewa(trx.getDurasiHari()));
                    psDet.addBatch();

                    psUpd.setString(1, alat.getKodeAlat());
                    psUpd.addBatch();
                }
                psDet.executeBatch();
                psUpd.executeBatch();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public double prosesPengembalianDB(String idTransaksi, LocalDate tanggalAktualKembali) throws SQLException {
        String sqlCekTrx = "SELECT tanggal_kembali_rencana, status_selesai FROM transaksi_sewa WHERE id_transaksi = ?";
        String sqlTarifHarian = """
            SELECT SUM(a.harga_sewa_per_hari) AS total_harian 
            FROM detail_transaksi d 
            JOIN alat_sewa a ON d.kode_alat = a.kode_alat 
            WHERE d.id_transaksi = ?
            """;
        String sqlUpdateTrx = "UPDATE transaksi_sewa SET denda = ?, status_selesai = TRUE WHERE id_transaksi = ?";
        String sqlPulihkanAlat = """
            UPDATE alat_sewa SET status_tersedia = TRUE 
            WHERE kode_alat IN (SELECT kode_alat FROM detail_transaksi WHERE id_transaksi = ?)
            """;

        Connection conn = KoneksiDb.getConnection();
        try {
            conn.setAutoCommit(false);

            LocalDate tglKembaliRencana;
            try (PreparedStatement psCek = conn.prepareStatement(sqlCekTrx)) {
                psCek.setString(1, idTransaksi);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("ID Transaksi tidak ditemukan di database.");
                    }
                    if (rs.getBoolean("status_selesai")) {
                        throw new IllegalStateException("Transaksi ini sudah diselesaikan sebelumnya.");
                    }
                    tglKembaliRencana = rs.getDate("tanggal_kembali_rencana").toLocalDate();
                }
            }

            double denda = 0.0;
            if (tanggalAktualKembali.isAfter(tglKembaliRencana)) {
                long hariTelat = ChronoUnit.DAYS.between(tglKembaliRencana, tanggalAktualKembali);
                double totalTarifHarian = 0.0;

                try (PreparedStatement psTarif = conn.prepareStatement(sqlTarifHarian)) {
                    psTarif.setString(1, idTransaksi);
                    try (ResultSet rsTarif = psTarif.executeQuery()) {
                        if (rsTarif.next()) {
                            totalTarifHarian = rsTarif.getDouble("total_harian");
                        }
                    }
                }
                denda = hariTelat * (totalTarifHarian * 0.25);
            }

            try (PreparedStatement psUpdTrx = conn.prepareStatement(sqlUpdateTrx)) {
                psUpdTrx.setDouble(1, denda);
                psUpdTrx.setString(2, idTransaksi);
                psUpdTrx.executeUpdate();
            }

            try (PreparedStatement psUpdAlat = conn.prepareStatement(sqlPulihkanAlat)) {
                psUpdAlat.setString(1, idTransaksi);
                psUpdAlat.executeUpdate();
            }

            conn.commit();
            return denda;

        } catch (Exception e) {
            conn.rollback();
            if (e instanceof SQLException sqlEx) throw sqlEx;
            throw new SQLException(e.getMessage(), e);
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
}
