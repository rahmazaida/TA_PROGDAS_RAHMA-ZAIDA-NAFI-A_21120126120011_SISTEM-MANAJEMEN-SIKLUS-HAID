import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

public class FormUtama extends JFrame {

    private String username;
    private final ManajemenAkun manajemenAkun = new ManajemenAkun("akun.txt");
    private final PencatatHaid app;
    private int indeksEdit = -1;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelUtama = new JPanel(cardLayout);

    private KalenderDashboard kalender;

    private final PemilihTanggal txtMulai = new PemilihTanggal();
    private final PemilihTanggal txtSelesai = new PemilihTanggal();
    private final JTextField txtCatatan = new JTextField(25);
    private final JButton btnSimpan = new JButton("Simpan");
    private final JLabel lblJudulForm = new JLabel("Tambah Catatan");

    private final JLabel lblUserFooter = new JLabel();

    private final JTextField txtProfilNama = new JTextField(20);
    private final JTextField txtProfilUser = new JTextField(20);
    private final JPasswordField txtProfilPass = new JPasswordField(20);
    private final JCheckBox chkTampilPassProfil = new JCheckBox("Tampilkan password");
    private final JButton btnEditProfil = new JButton("Edit Profil");
    private final JButton btnSimpanProfil = new JButton("Simpan Perubahan");
    private final JButton btnBatalProfil = new JButton("Batal");

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[]{"No", "Mulai", "Selesai", "Durasi", "Catatan"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tblRiwayat = new JTable(modelTabel);

    public FormUtama(String username) {
        this.username = username;
        try {
            manajemenAkun.bacaData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca data akun: " + ex.getMessage());
        }

        this.app = new PencatatHaid(ManajemenAkun.namaFileData(username));
        perbaruiInfoUserUI();
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatMenu(), BorderLayout.WEST);
        add(panelUtama, BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);

        panelUtama.add(buatPanelDashboard(), "dashboard");
        panelUtama.add(buatPanelForm(), "form");
        panelUtama.add(buatPanelRiwayat(), "riwayat");
        panelUtama.add(buatPanelProfil(), "profil");

        try {
            app.bacaData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file: " + ex.getMessage());
        }
        refresh();
        cardLayout.show(panelUtama, "dashboard");
    }

    private void perbaruiInfoUserUI() {
        String nama = manajemenAkun.getNama(username);
        setTitle("Menstrual Cycle Tracker - " + nama);
        lblUserFooter.setText("Masuk sebagai: " + nama + " (@" + username + ")");
    }

    private JPanel buatHeader() {
        JPanel p = new JPanel();
        p.setBackground(new Color(243, 173, 195));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel judul = new JLabel("Menstrual Cycle Tracker");
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setForeground(Color.WHITE);
        p.add(judul);
        return p;
    }

    private JPanel buatMenu() {
        JPanel kotak = new JPanel(new GridLayout(4, 1, 0, 8));
        kotak.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnDashboard = new JButton("Dashboard");
        JButton btnTambah = new JButton("Tambah Catatan");
        JButton btnRiwayat = new JButton("Riwayat");
        JButton btnProfil = new JButton("Profil");

        btnDashboard.addActionListener(e -> {
            refresh();
            cardLayout.show(panelUtama, "dashboard");
        });
        btnTambah.addActionListener(e -> {
            resetForm();
            cardLayout.show(panelUtama, "form");
        });
        btnRiwayat.addActionListener(e -> {
            refresh();
            cardLayout.show(panelUtama, "riwayat");
        });
        btnProfil.addActionListener(e -> {
            muatDataProfil();
            setModeEditProfil(false);
            cardLayout.show(panelUtama, "profil");
        });

        kotak.add(btnDashboard);
        kotak.add(btnTambah);
        kotak.add(btnRiwayat);
        kotak.add(btnProfil);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.add(kotak, BorderLayout.NORTH);
        return pembungkus;
    }

    private JPanel buatFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            int jawab = JOptionPane.showConfirmDialog(this, "Logout dari akun ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                dispose();
                new FormLogin().setVisible(true);
            }
        });
        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.addActionListener(e -> {
            int jawab = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        p.add(lblUserFooter);
        p.add(btnLogout);
        p.add(btnKeluar);
        return p;
    }

    private JPanel buatPanelDashboard() {
        kalender = new KalenderDashboard(app);
        kalender.setAksiTambah(tgl -> {
            resetForm();
            txtMulai.setTanggal(tgl);
            cardLayout.show(panelUtama, "form");
        });
        kalender.setAksiEdit(indeks -> mulaiEdit(indeks));
        return kalender;
    }

    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        txtSelesai.setPetunjuk(() -> txtMulai.getTanggal());
        lblJudulForm.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(lblJudulForm, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("Tanggal mulai"), g);
        g.gridx = 1;
        p.add(txtMulai, g);

        g.gridx = 0; g.gridy = 2;
        p.add(new JLabel("Tanggal selesai"), g);
        g.gridx = 1;
        p.add(txtSelesai, g);

        g.gridx = 0; g.gridy = 3;
        p.add(new JLabel("Catatan (opsional)"), g);
        g.gridx = 1;
        p.add(txtCatatan, g);

        JButton btnBatal = new JButton("Batal");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.add(btnSimpan);
        tombol.add(Box.createHorizontalStrut(8));
        tombol.add(btnBatal);
        g.gridx = 1; g.gridy = 4;
        p.add(tombol, g);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnBatal.addActionListener(e -> {
            resetForm();
            cardLayout.show(panelUtama, "riwayat");
        });
        return p;
    }

    private JPanel buatPanelRiwayat() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel judul = new JLabel("Riwayat Menstruasi");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        p.add(judul, BorderLayout.NORTH);

        tblRiwayat.setRowHeight(24);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnUndo = new JButton("Undo Hapus");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnEdit);
        tombol.add(btnHapus);
        tombol.add(btnUndo);
        p.add(tombol, BorderLayout.SOUTH);

        btnEdit.addActionListener(e -> aksiEdit());
        btnHapus.addActionListener(e -> aksiHapus());
        btnUndo.addActionListener(e -> aksiUndo());
        return p;
    }

    private JPanel buatPanelProfil() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;

        JLabel judul = new JLabel("Profil Pengguna");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(judul, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 1;
        p.add(new JLabel("Nama Lengkap"), g);
        g.gridx = 1;
        p.add(txtProfilNama, g);

        g.gridx = 0; g.gridy = 2;
        p.add(new JLabel("Username"), g);
        g.gridx = 1;
        p.add(txtProfilUser, g);

        g.gridx = 0; g.gridy = 3;
        p.add(new JLabel("Password"), g);
        g.gridx = 1;
        p.add(txtProfilPass, g);

        char echoBawaan = txtProfilPass.getEchoChar();
        chkTampilPassProfil.addActionListener(e ->
                txtProfilPass.setEchoChar(chkTampilPassProfil.isSelected() ? (char) 0 : echoBawaan));
        g.gridx = 1; g.gridy = 4;
        p.add(chkTampilPassProfil, g);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTombol.add(btnEditProfil);
        panelTombol.add(btnSimpanProfil);
        panelTombol.add(Box.createHorizontalStrut(8));
        panelTombol.add(btnBatalProfil);
        g.gridx = 1; g.gridy = 5;
        p.add(panelTombol, g);

        btnEditProfil.addActionListener(e -> setModeEditProfil(true));
        btnBatalProfil.addActionListener(e -> {
            muatDataProfil();
            setModeEditProfil(false);
        });
        btnSimpanProfil.addActionListener(e -> aksiSimpanProfil());

        muatDataProfil();
        setModeEditProfil(false);
        return p;
    }

    private void muatDataProfil() {
        txtProfilNama.setText(manajemenAkun.getNama(username));
        txtProfilUser.setText(username);
        txtProfilPass.setText(manajemenAkun.getPassword(username));
        chkTampilPassProfil.setSelected(false);
        txtProfilPass.setEchoChar('•');
    }

    private void setModeEditProfil(boolean edit) {
        txtProfilNama.setEditable(edit);
        txtProfilUser.setEditable(edit);
        txtProfilPass.setEditable(edit);

        btnEditProfil.setVisible(!edit);
        btnSimpanProfil.setVisible(edit);
        btnBatalProfil.setVisible(edit);
    }

    private void aksiSimpanProfil() {
        String namaBaru = txtProfilNama.getText();
        String userBaru = txtProfilUser.getText();
        String passBaru = new String(txtProfilPass.getPassword());

        try {
            String usernameTerbaru = manajemenAkun.updateProfil(username, namaBaru, userBaru, passBaru);
            this.username = usernameTerbaru;
            app.setNamaFile(ManajemenAkun.namaFileData(usernameTerbaru));
            perbaruiInfoUserUI();
            setModeEditProfil(false);
            JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Profil",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan profil: " + ex.getMessage());
        }
    }

    private void aksiSimpan() {
        try {
            LocalDate mulai = txtMulai.getTanggal();
            LocalDate selesai = txtSelesai.getTanggal();

            if (indeksEdit == -1) {
                app.tambahCatatan(mulai, selesai, txtCatatan.getText());
            } else {
                app.editCatatan(indeksEdit, mulai, selesai, txtCatatan.getText());
            }
            app.simpanData();

            resetForm();
            refresh();
            cardLayout.show(panelUtama, "riwayat");
        } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void aksiEdit() {
        int baris = tblRiwayat.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris dulu.");
            return;
        }
        mulaiEdit(baris);
    }

    private void mulaiEdit(int baris) {
        CatatanHaid c = app.getRiwayat().get(baris);
        txtMulai.setTanggal(c.getTanggalMulai());
        txtSelesai.setTanggal(c.getTanggalSelesai());
        txtCatatan.setText(c.getCatatan());
        indeksEdit = baris;
        lblJudulForm.setText("Edit Catatan");
        btnSimpan.setText("Simpan Perubahan");
        cardLayout.show(panelUtama, "form");
    }

    private void aksiHapus() {
        int baris = tblRiwayat.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris dulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus catatan ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            app.hapusCatatan(baris);
            app.simpanData();
            refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void aksiUndo() {
        try {
            if (app.undoHapus()) {
                app.simpanData();
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Tidak ada yang bisa di-undo.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtMulai.setTanggal(null);
        txtSelesai.setTanggal(null);
        txtCatatan.setText("");
        indeksEdit = -1;
        lblJudulForm.setText("Tambah Catatan");
        btnSimpan.setText("Simpan");
    }

    private void refresh() {
        ArrayList<CatatanHaid> data = app.getRiwayat();

        kalender.refresh();

        modelTabel.setRowCount(0);
        for (int i = 0; i < data.size(); i++) {
            CatatanHaid c = data.get(i);
            modelTabel.addRow(new Object[]{
                    i + 1, c.getTanggalMulai(), c.getTanggalSelesai(),
                    c.getDurasi() + " hari", c.getCatatan()});
        }
    }
}