package view;

import Controller.RentalManager;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Model.Aksesoris;
import Model.AlatSewa;
import Model.Kamera;
import Model.Lensa;

public class PanelInventaris extends JPanel {
    private RentalManager manager;
    private JTable tabelAlat;
    private DefaultTableModel tableModel;

    private JComboBox<String> comboJenis;
    private JTextField txtKode, txtNama, txtHarga, txtSpec1, txtSpec2;
    private JLabel lblSpec1, lblSpec2;

    public PanelInventaris(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initFormTambah();
        initTabel();
        refreshTabel();
    }

    private void initFormTambah() {
        JPanel panelForm = new JPanel(new GridLayout(4, 4, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Tambah Stok Alat Baru"));

        comboJenis = new JComboBox<>(new String[]{"Kamera", "Lensa", "Aksesoris"});
        txtKode = new JTextField();
        txtNama = new JTextField();
        txtHarga = new JTextField();
        txtSpec1 = new JTextField();
        txtSpec2 = new JTextField();

        lblSpec1 = new JLabel("Resolusi (MP):");
        lblSpec2 = new JLabel("Tipe Sensor:");

        comboJenis.addActionListener(e -> ubahLabelSpesifikasi());

        JButton btnTambah = new JButton("Simpan ke Inventaris");
        btnTambah.addActionListener(e -> simpanAlatBaru());

        panelForm.add(new JLabel("Jenis Alat:"));
        panelForm.add(comboJenis);
        panelForm.add(new JLabel("Kode Alat:"));
        panelForm.add(txtKode);

        panelForm.add(new JLabel("Nama Alat:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Harga / Hari (Rp):"));
        panelForm.add(txtHarga);

        panelForm.add(lblSpec1);
        panelForm.add(txtSpec1);
        panelForm.add(lblSpec2);
        panelForm.add(txtSpec2);

        panelForm.add(new JLabel(""));
        panelForm.add(new JLabel(""));
        panelForm.add(new JLabel(""));
        panelForm.add(btnTambah);

        add(panelForm, BorderLayout.NORTH);
    }

    private void ubahLabelSpesifikasi() {
        String jenis = (String) comboJenis.getSelectedItem();
        if ("Kamera".equals(jenis)) {
            lblSpec1.setText("Resolusi (MP):");
            lblSpec2.setText("Tipe Sensor:");
        } else if ("Lensa".equals(jenis)) {
            lblSpec1.setText("Focal Length:");
            lblSpec2.setText("Aperture:");
        } else {
            lblSpec1.setText("Kategori:");
            lblSpec2.setText("Berat (gram):");
        }
    }

    private void simpanAlatBaru() {
        try {
            String jenis = (String) comboJenis.getSelectedItem();
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            double harga = Double.parseDouble(txtHarga.getText().trim());
            String spec1 = txtSpec1.getText().trim();
            String spec2 = txtSpec2.getText().trim();

            if (kode.isEmpty() || nama.isEmpty()) {
                throw new IllegalArgumentException("Kode dan Nama alat wajib diisi.");
            }

            AlatSewa alatBaru;
            if ("Kamera".equals(jenis)) {
                int mp = Integer.parseInt(spec1);
                alatBaru = new Kamera(kode, nama, harga, mp, spec2);
            } else if ("Lensa".equals(jenis)) {
                alatBaru = new Lensa(kode, nama, harga, spec1, spec2);
            } else {
                double berat = Double.parseDouble(spec2);
                alatBaru = new Aksesoris(kode, nama, harga, spec1, berat);
            }

            manager.tambahAlatKeInventaris(alatBaru);
            refreshTabel();
            kosongkanForm();
            JOptionPane.showMessageDialog(this, "Alat berhasil ditambahkan ke MySQL!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kosongkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtSpec1.setText("");
        txtSpec2.setText("");
    }

    private void initTabel() {
        String[] kolom = {"Kode", "Nama Alat", "Tarif / Hari", "Detail Spesifikasi", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelAlat = new JTable(tableModel);
        add(new JScrollPane(tabelAlat), BorderLayout.CENTER);
    }

    public void refreshTabel() {
        tableModel.setRowCount(0);
        try {
            for (AlatSewa alat : manager.getSemuaInventaris()) {
                Object[] baris = {
                    alat.getKodeAlat(),
                    alat.getNamaAlat(),
                    "Rp " + (long) alat.getHargaSewaPerHari(),
                    alat.getDeskripsiDetail(),
                    alat.isStatusTersedia() ? "Tersedia" : "Sedang Disewa"
                };
                tableModel.addRow(baris);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data MySQL: " + ex.getMessage(),
                    "Koneksi Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
