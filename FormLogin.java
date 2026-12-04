import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class FormLogin extends JFrame {

    private final ManajemenAkun akun = new ManajemenAkun("akun.txt");

    private final JTabbedPane tab = new JTabbedPane();

    private final JTextField txtUserLogin = new JTextField(16);
    private final JPasswordField txtPassLogin = new JPasswordField(16);

    private final JTextField txtNamaDaftar = new JTextField(16);
    private final JTextField txtUserDaftar = new JTextField(16);
    private final JPasswordField txtPassDaftar = new JPasswordField(16);
    private final JPasswordField txtKonfirmasi = new JPasswordField(16);

    public FormLogin() {
        setTitle("Menstrual Cycle Tracker - Masuk");
        setSize(440, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        try {
            akun.bacaData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca data akun: " + ex.getMessage());
        }

        JLabel judul = new JLabel("Menstrual Cycle Tracker", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        judul.setBorder(BorderFactory.createEmptyBorder(16, 10, 10, 10));
        add(judul, BorderLayout.NORTH);

        tab.addTab("Login", buatPanelLogin());
        tab.addTab("Daftar", buatPanelDaftar());
        add(tab, BorderLayout.CENTER);
    }

    private JPanel buatPanelLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tambahBaris(p, 0, "Username", txtUserLogin);
        tambahBaris(p, 1, "Password", txtPassLogin);
        tambahBaris(p, 2, "", buatCheckTampil(txtPassLogin));

        JButton btnLogin = new JButton("Login");
        tambahBaris(p, 3, "", btnLogin);

        btnLogin.addActionListener(e -> aksiLogin());
        txtPassLogin.addActionListener(e -> aksiLogin());
        return p;
    }

    private JPanel buatPanelDaftar() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tambahBaris(p, 0, "Nama Lengkap", txtNamaDaftar);
        tambahBaris(p, 1, "Username", txtUserDaftar);
        tambahBaris(p, 2, "Password", txtPassDaftar);
        tambahBaris(p, 3, "Konfirmasi password", txtKonfirmasi);
        tambahBaris(p, 4, "", buatCheckTampil(txtPassDaftar, txtKonfirmasi));

        JButton btnDaftar = new JButton("Daftar");
        tambahBaris(p, 5, "", btnDaftar);

        btnDaftar.addActionListener(e -> aksiDaftar());
        txtKonfirmasi.addActionListener(e -> aksiDaftar());
        return p;
    }

    private void tambahBaris(JPanel p, int baris, String teks, JComponent isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = baris;
        p.add(new JLabel(teks), g);
        g.gridx = 1;
        p.add(isi, g);
    }

    private JCheckBox buatCheckTampil(JPasswordField... kolom) {
        JCheckBox chk = new JCheckBox("Tampilkan password");
        char bawaan = kolom[0].getEchoChar();
        chk.addActionListener(e -> {
            for (JPasswordField k : kolom) {
                k.setEchoChar(chk.isSelected() ? (char) 0 : bawaan);
            }
        });
        return chk;
    }

    private void aksiLogin() {
        String user = ManajemenAkun.normalisasi(txtUserLogin.getText());
        String pass = new String(txtPassLogin.getPassword());

        if (akun.login(user, pass)) {
            dispose();
            new FormUtama(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Username atau password salah.",
                    "Login gagal", JOptionPane.WARNING_MESSAGE);
            txtPassLogin.setText("");
        }
    }

    private void aksiDaftar() {
        String nama = txtNamaDaftar.getText();
        String user = ManajemenAkun.normalisasi(txtUserDaftar.getText());
        String pass = new String(txtPassDaftar.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        try {
            akun.daftar(nama, user, pass, konfirmasi);
            JOptionPane.showMessageDialog(this, "Akun berhasil dibuat. Silakan login.");

            txtNamaDaftar.setText("");
            txtUserDaftar.setText("");
            txtPassDaftar.setText("");
            txtKonfirmasi.setText("");
            txtUserLogin.setText(user);
            txtPassLogin.setText("");
            tab.setSelectedIndex(0);
            txtPassLogin.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pendaftaran gagal",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan akun: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}