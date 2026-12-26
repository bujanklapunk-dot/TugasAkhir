package view;

import Controller.RentalManager;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {
    private RentalManager manager;
    private JTabbedPane tabbedPane;
    private PanelInventaris panelInventaris;
    private PanelTransaksi panelTransaksi;

    public MainFrame() {
        this.manager = new RentalManager();
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistem Penyewaan Kamera & Lensa - Studio Rental");
        setSize(820, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        panelInventaris = new PanelInventaris(manager);
        panelTransaksi = new PanelTransaksi(manager, panelInventaris);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == panelTransaksi) {
                panelTransaksi.refreshComboAlat();
            }
        });

        tabbedPane.addTab("Kasir & Transaksi Sewa", panelTransaksi);
        tabbedPane.addTab("Manajemen Inventaris Alat", panelInventaris);

        add(tabbedPane);
    }
}
