import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Supplier;

public class PemilihTanggal extends JPanel {

    private final JTextField txtTampil = new JTextField(10);
    private LocalDate tanggal;
    private Supplier<LocalDate> petunjuk;

    public PemilihTanggal() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
        txtTampil.setEditable(false);
        JButton btnPilih = new JButton("Pilih tanggal");
        btnPilih.addActionListener(e -> bukaKalender());
        add(txtTampil);
        add(btnPilih);
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate t) {
        this.tanggal = t;
        txtTampil.setText(t == null ? "" : t.toString());
    }

    public void setPetunjuk(Supplier<LocalDate> petunjuk) {
        this.petunjuk = petunjuk;
    }

    private void bukaKalender() {
        LocalDate tampil = tanggal;
        if (tampil == null && petunjuk != null) tampil = petunjuk.get();
        if (tampil == null) tampil = LocalDate.now();

        KalenderDialog dialog = new KalenderDialog(SwingUtilities.getWindowAncestor(this), tanggal, tampil);
        dialog.setVisible(true);
        if (dialog.getHasil() != null) {
            setTanggal(dialog.getHasil());
        }
    }

    private static class KalenderDialog extends JDialog {
        private static final String[] NAMA_BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
        private static final String[] NAMA_HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        private static final Color WARNA = new Color(255, 198, 217);

        private YearMonth bulan;
        private final LocalDate terpilihAwal;
        private LocalDate hasil;
        private final JLabel lblBulan = new JLabel("", SwingConstants.CENTER);
        private final JPanel panelHari = new JPanel(new GridLayout(0, 7, 3, 3));

        KalenderDialog(Window pemilik, LocalDate awal, LocalDate tampilkan) {
            super(pemilik, "Pilih Tanggal", Dialog.ModalityType.APPLICATION_MODAL);
            this.terpilihAwal = awal;
            this.bulan = YearMonth.from(tampilkan);

            setLayout(new BorderLayout(6, 6));
            ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton btnTahunMin = new JButton("<<");
            JButton btnBulanMin = new JButton("<");
            JButton btnBulanPlus = new JButton(">");
            JButton btnTahunPlus = new JButton(">>");
            btnTahunMin.addActionListener(e -> { bulan = bulan.minusYears(1); isi(); });
            btnBulanMin.addActionListener(e -> { bulan = bulan.minusMonths(1); isi(); });
            btnBulanPlus.addActionListener(e -> { bulan = bulan.plusMonths(1); isi(); });
            btnTahunPlus.addActionListener(e -> { bulan = bulan.plusYears(1); isi(); });

            JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
            kiri.add(btnTahunMin);
            kiri.add(btnBulanMin);
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
            kanan.add(btnBulanPlus);
            kanan.add(btnTahunPlus);
            lblBulan.setFont(new Font("SansSerif", Font.BOLD, 15));

            JPanel atas = new JPanel(new BorderLayout());
            atas.add(kiri, BorderLayout.WEST);
            atas.add(lblBulan, BorderLayout.CENTER);
            atas.add(kanan, BorderLayout.EAST);

            JButton btnHariIni = new JButton("Hari ini");
            JButton btnBatal = new JButton("Batal");
            btnHariIni.addActionListener(e -> { hasil = LocalDate.now(); dispose(); });
            btnBatal.addActionListener(e -> dispose());
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bawah.add(btnHariIni);
            bawah.add(btnBatal);

            add(atas, BorderLayout.NORTH);
            add(panelHari, BorderLayout.CENTER);
            add(bawah, BorderLayout.SOUTH);

            isi();
            setResizable(false);
            setLocationRelativeTo(pemilik);
        }

        LocalDate getHasil() {
            return hasil;
        }

        private void isi() {
            lblBulan.setText(NAMA_BULAN[bulan.getMonthValue() - 1] + " " + bulan.getYear());
            panelHari.removeAll();

            for (String h : NAMA_HARI) {
                JLabel l = new JLabel(h, SwingConstants.CENTER);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                panelHari.add(l);
            }

            int kosong = bulan.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < kosong; i++) {
                panelHari.add(new JLabel());
            }

            LocalDate hariIni = LocalDate.now();
            for (int d = 1; d <= bulan.lengthOfMonth(); d++) {
                LocalDate tgl = bulan.atDay(d);
                JButton b = new JButton(String.valueOf(d));
                b.setPreferredSize(new Dimension(46, 30));
                b.setMargin(new Insets(2, 2, 2, 2));
                if (tgl.equals(terpilihAwal)) {
                    b.setOpaque(true);
                    b.setBorderPainted(false);
                    b.setBackground(WARNA);
                    b.setForeground(Color.WHITE);
                } else if (tgl.equals(hariIni)) {
                    b.setBorder(BorderFactory.createLineBorder(WARNA, 2));
                }
                b.addActionListener(e -> { hasil = tgl; dispose(); });
                panelHari.add(b);
            }

            panelHari.revalidate();
            panelHari.repaint();
            pack();
        }
    }
}