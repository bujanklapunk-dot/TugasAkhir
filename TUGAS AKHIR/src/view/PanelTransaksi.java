package view;

import Contract.Pembayaran;
import Contract.PembayaranQRIS;
import Contract.PembayaranTunai;
import Controller.RentalManager;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import Model.AlatSewa;
import Model.Pelanggan;
import Model.TransaksiSewa;

public class PanelTransaksi extends JPanel {
    private RentalManager manager;
    private PanelInventaris panelInventaris;

    private JTextField txtNama, txtKTP, txtTelp, txtDurasi, txtNominalOrRef;
    private JComboBox<AlatSewa> comboAlat;
    private JComboBox<String> comboMetodeBayar;
    private JCheckBox chkAsuransi;
    private JLabel lblTotalEstimasi, lblInputBayar;

    private DefaultListModel<AlatSewa> keranjangModel;
    private JList<AlatSewa> listKeranjang;
    private List<AlatSewa> keranjangSementara;

    public PanelTransaksi(RentalManager manager, PanelInventaris panelInventaris) {
        this.manager = manager;
        this.panelInventaris = panelInventaris;
        this.keranjangSementara = new ArrayList<>();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initUI();
        refreshComboAlat();
    }

    private void initUI() {
        JPanel panelAtas = new JPanel(new GridLayout(6, 2, 8, 8));
        panelAtas.setBorder(BorderFactory.createTitledBorder("Data Penyewaan Baru"));

        txtNama = new JTextField();
        txtKTP = new JTextField();
        txtTelp = new JTextField();
        txtDurasi = new JTextField("1");
        chkAsuransi = new JCheckBox("Sertakan Asuransi Kerusakan (Kamera/Lensa)");

        comboAlat = new JComboBox<>();
        JButton btnTambahKeranjang = new JButton("+ Tambah Alat ke Keranjang");
        btnTambahKeranjang.addActionListener(e -> tambahKeKeranjang());

        panelAtas.add(new JLabel("Nama Penyewa:"));
        panelAtas.add(txtNama);
        panelAtas.add(new JLabel("No. KTP (16 digit):"));
        panelAtas.add(txtKTP);
        panelAtas.add(new JLabel("No. Telepon:"));
        panelAtas.add(txtTelp);
        panelAtas.add(new JLabel("Durasi Sewa (Hari):"));
        panelAtas.add(txtDurasi);
        panelAtas.add(new JLabel("Pilih Alat Tersedia:"));
        panelAtas.add(comboAlat);
        panelAtas.add(chkAsuransi);
        panelAtas.add(btnTambahKeranjang);

        keranjangModel = new DefaultListModel<>();
        listKeranjang = new JList<>(keranjangModel);
        JScrollPane scrollKeranjang = new JScrollPane(listKeranjang);
        scrollKeranjang.setBorder(BorderFactory.createTitledBorder("Keranjang Sewa Saat Ini"));

        JPanel panelBawah = new JPanel(new GridLayout(4, 2, 8, 8));
        panelBawah.setBorder(BorderFactory.createTitledBorder("Pembayaran & Pengembalian"));

        lblTotalEstimasi = new JLabel("Rp 0");
        comboMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS"});
        lblInputBayar = new JLabel("Uang Tunai Diterima (Rp):");
        txtNominalOrRef = new JTextField();

        comboMetodeBayar.addActionListener(e -> {
            if ("Tunai".equals(comboMetodeBayar.getSelectedItem())) {
                lblInputBayar.setText("Uang Tunai Diterima (Rp):");
            } else {
                lblInputBayar.setText("Kode Referensi QRIS:");
            }
        });

        JButton btnCheckout = new JButton("Proses Checkout & Cetak Struk");
        btnCheckout.addActionListener(e -> prosesCheckout());

        JButton btnPengembalian = new JButton("Proses Pengembalian Alat");
        btnPengembalian.addActionListener(e -> dialogPengembalian());

        panelBawah.add(new JLabel("Total Estimasi Tagihan:"));
        panelBawah.add(lblTotalEstimasi);
        panelBawah.add(new JLabel("Metode Pembayaran:"));
        panelBawah.add(comboMetodeBayar);
        panelBawah.add(lblInputBayar);
        panelBawah.add(txtNominalOrRef);
        panelBawah.add(btnPengembalian);
        panelBawah.add(btnCheckout);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollKeranjang, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    public void refreshComboAlat() {
        comboAlat.removeAllItems();
        try {
            for (AlatSewa alat : manager.cariAlatTersedia()) {
                boolean sudahDiKeranjang = keranjangSementara.stream()
                        .anyMatch(a -> a.getKodeAlat().equals(alat.getKodeAlat()));
                if (!sudahDiKeranjang) {
                    comboAlat.addItem(alat);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void tambahKeKeranjang() {
        AlatSewa terpilih = (AlatSewa) comboAlat.getSelectedItem();
        if (terpilih != null) {
            keranjangSementara.add(terpilih);
            keranjangModel.addElement(terpilih);
            refreshComboAlat();
            updateEstimasiTotal();
        }
    }

    private void updateEstimasiTotal() {
        try {
            int durasi = Integer.parseInt(txtDurasi.getText().trim());
            Pelanggan dummy = new Pelanggan("Temp", "1234567890123456", "08123");
            TransaksiSewa sim = new TransaksiSewa(dummy, durasi, chkAsuransi.isSelected());
            for (AlatSewa alat : keranjangSementara) {
                sim.tambahAlat(alat);
            }
            lblTotalEstimasi.setText("Rp " + (long) sim.hitungTotalTagihan());
        } catch (Exception e) {
            lblTotalEstimasi.setText("Rp 0");
        }
    }

    private void prosesCheckout() {
        try {
            Pelanggan pelanggan = new Pelanggan(
                txtNama.getText().trim(),
                txtKTP.getText().trim(),
                txtTelp.getText().trim()
            );
            int durasi = Integer.parseInt(txtDurasi.getText().trim());

            TransaksiSewa transaksi = new TransaksiSewa(pelanggan, durasi, chkAsuransi.isSelected());
            for (AlatSewa alat : keranjangSementara) {
                transaksi.tambahAlat(alat);
            }

            Pembayaran metodeBayar;
            if ("Tunai".equals(comboMetodeBayar.getSelectedItem())) {
                double uang = Double.parseDouble(txtNominalOrRef.getText().trim());
                metodeBayar = new PembayaranTunai(uang);
            } else {
                String ref = txtNominalOrRef.getText().trim();
                metodeBayar = new PembayaranQRIS(ref, "QRIS All Payment");
            }

            String struk = manager.buatTransaksi(transaksi, metodeBayar);

            keranjangSementara.clear();
            keranjangModel.clear();
            txtNominalOrRef.setText("");
            lblTotalEstimasi.setText("Rp 0");
            refreshComboAlat();
            panelInventaris.refreshTabel();

            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            new DialogStruk(parentFrame, struk).setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal Checkout: " + ex.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void dialogPengembalian() {
        String idTrx = JOptionPane.showInputDialog(this, "Masukkan ID Transaksi (contoh: TRX-123456):");
        if (idTrx == null || idTrx.trim().isEmpty()) return;

        String telatStr = JOptionPane.showInputDialog(this, "Simulasi keterlambatan (hari, isi 0 jika tepat waktu):", "0");
        if (telatStr == null) return;

        try {
            int hariTelat = Integer.parseInt(telatStr.trim());
            LocalDate tglAktual = LocalDate.now().plusDays(hariTelat);
            double denda = manager.prosesPengembalian(idTrx.trim(), tglAktual);

            refreshComboAlat();
            panelInventaris.refreshTabel();

            JOptionPane.showMessageDialog(this,
                    "Pengembalian berhasil diproses!\nDenda keterlambatan: Rp " + (long) denda);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
