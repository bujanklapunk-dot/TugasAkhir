package view;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class DialogStruk extends JDialog {
    private JTextArea areaStruk;

    public DialogStruk(JFrame parent, String isiStruk) {
        super(parent, "Nota Transaksi Penyewaan", true);
        setSize(420, 520);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        areaStruk = new JTextArea(isiStruk);
        areaStruk.setEditable(false);
        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JButton btnTutup = new JButton("Tutup Struk");
        btnTutup.addActionListener(e -> dispose());

        JPanel panelBawah = new JPanel();
        panelBawah.add(btnTutup);

        add(new JScrollPane(areaStruk), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }
}
