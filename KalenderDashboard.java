import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class KalenderDashboard extends JPanel {

    private enum Status { BIASA, HAID, PERKIRAAN, FOLIKULAR, OVULASI, LUTEAL }

    private static final Color MERAH_MUDA = new Color(248, 215, 222);
    private static final Color GARIS_MERAH = new Color(236, 180, 195);
    private static final Color KREM = new Color(250, 237, 229);
    private static final Color GARIS_KREM = new Color(205, 165, 145);
    private static final Color HIJAU_MUDA = new Color(225,245,232);
    private static final Color UNGU_MUDA = new Color(238,246,250);
    private static final Color KUNING_MUDA = new Color(254,246,215);
    private static final Color BIRU = new Color(70, 110, 200);
    private static final Color AKSEN = new Color(200, 70, 110);
    private static final Color GARIS_KOTAK = new Color(225, 225, 230);

    private static final String[] NAMA_BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    private static final String[] NAMA_HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static final String[] NAMA_HARI_PENDEK = {"SEN", "SEL", "RAB", "KAM", "JUM", "SAB", "MIN"};

    private final PencatatHaid app;
    private YearMonth bulan = YearMonth.now();
    private LocalDate dipilih = LocalDate.now();
    private LocalDate prediksiMulai;
    private LocalDate prediksiSelesai;
    private LocalDate folikularMulai, folikularSelesai;
    private LocalDate tanggalOvulasi;
    private LocalDate lutealMulai, lutealSelesai;
    private int indeksDipilih = -1;

    private Consumer<LocalDate> aksiTambah;
    private IntConsumer aksiEdit;

    private final JLabel lblBulan = new JLabel();
    private final JPanel panelGrid = new JPanel(new GridLayout(7, 7, 4, 4));
    private final JLabel lblTanggal = new JLabel();
    private final JLabel lblDetail = new JLabel();
    private final JButton btnTambah = new JButton("Tambah catatan");
    private final JButton btnEdit = new JButton("Edit catatan ini");
    private final JLabel lblJumlah = new JLabel();
    private final JLabel lblTerakhir = new JLabel();
    private final JLabel lblRata = new JLabel();
    private final JLabel lblEstimasi = new JLabel();

    public KalenderDashboard(PencatatHaid app) {
        this.app = app;
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(8, 8, 8, 8));

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKartuKalender(), BorderLayout.CENTER);
        add(buatPanelSamping(), BorderLayout.EAST);

        refresh();
    }

    public void setAksiTambah(Consumer<LocalDate> aksi) {
        this.aksiTambah = aksi;
    }
    public void setAksiEdit(IntConsumer aksi) {
        this.aksiEdit = aksi;
    }
    public void refresh() {
        hitungPrediksi();
        isiRingkasan();
        gambarKalender();
        isiDetail();
    }

    private static JPanel kartu(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GARIS_KOTAK, 1, true), new EmptyBorder(12, 12, 12, 12)));
        return p;
    }

    private static <T extends JComponent> T kiri(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JPanel buatHeader() {
        JPanel p = kartu(new BorderLayout());

        JLabel judul = new JLabel("Kalender");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        lblBulan.setForeground(Color.GRAY);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(judul);
        teks.add(lblBulan);

        JButton btnSebelumnya = new JButton("Sebelumnya");
        JButton btnBerikutnya = new JButton("Berikutnya");
        JButton btnHariIni = new JButton("Hari ini");
        btnSebelumnya.addActionListener(e -> { bulan = bulan.minusMonths(1); gambarKalender(); });
        btnBerikutnya.addActionListener(e -> { bulan = bulan.plusMonths(1); gambarKalender(); });
        btnHariIni.addActionListener(e -> { bulan = YearMonth.now(); pilih(LocalDate.now()); });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tombol.setOpaque(false);
        tombol.add(btnSebelumnya);
        tombol.add(btnBerikutnya);
        tombol.add(btnHariIni);

        p.add(teks, BorderLayout.WEST);
        p.add(tombol, BorderLayout.EAST);
        return p;
    }

    private JPanel buatKartuKalender() {
        JPanel p = kartu(new BorderLayout());
        panelGrid.setOpaque(false);
        p.add(panelGrid, BorderLayout.CENTER);
        p.add(buatLegenda(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatLegenda() {
        JPanel p = new JPanel(new GridLayout(2, 4, 8, 6));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 0, 0, 0));

        p.add(itemLegenda(new KotakHari(null, Status.HAID), "Hari Haid"));
        p.add(itemLegenda(new KotakHari(null, Status.PERKIRAAN), "Perkiraan Haid"));
        p.add(itemLegenda(new KotakHari(null, Status.FOLIKULAR),"Fase Folikular"));
        p.add(itemLegenda(new KotakHari(null, Status.OVULASI), "Fase Ovulasi"));
        p.add(itemLegenda(new KotakHari(null, Status.LUTEAL), "Fase Luteal"));

        KotakHari contohHariIni = new KotakHari(null, Status.BIASA);
        contohHariIni.hariIni = true;
        p.add(itemLegenda(contohHariIni, "Hari ini"));

        KotakHari contohDipilih = new KotakHari(null, Status.BIASA);
        contohDipilih.dipilih = true;
        p.add(itemLegenda(contohDipilih, "Tanggal dipilih"));
        return p;
    }

    private JPanel itemLegenda(KotakHari contoh, String teks) {
        contoh.setPreferredSize(new Dimension(22, 22));
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        p.add(contoh);
        p.add(new JLabel(teks));
        return p;
    }

    private JPanel buatPanelSamping() {
        JPanel p = kartu(new BorderLayout());
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(280, 100));

        lblTanggal.setFont(lblTanggal.getFont().deriveFont(Font.BOLD, 15f));
        JLabel sub = new JLabel("Catatan harian");
        sub.setForeground(Color.GRAY);

        btnTambah.addActionListener(e -> {
            if (aksiTambah != null) aksiTambah.accept(dipilih);
        });
        btnEdit.addActionListener(e -> {
            if (aksiEdit != null && indeksDipilih >= 0) aksiEdit.accept(indeksDipilih);
        });

        JLabel judulRingkasan = new JLabel("Ringkasan");
        judulRingkasan.setFont(judulRingkasan.getFont().deriveFont(Font.BOLD, 14f));
        JLabel catatanKaki = new JLabel("<html><body style='width:220px'>"
                + "Estimasi hanya perkiraan berdasarkan data yang dicatat, bukan prediksi medis."
                + "</body></html>");
        catatanKaki.setForeground(Color.GRAY);

        p.add(kiri(lblTanggal));
        p.add(kiri(sub));
        p.add(Box.createVerticalStrut(10));
        p.add(kiri(lblDetail));
        p.add(Box.createVerticalStrut(10));
        p.add(kiri(btnTambah));
        p.add(kiri(btnEdit));
        p.add(Box.createVerticalStrut(20));
        p.add(kiri(judulRingkasan));
        p.add(Box.createVerticalStrut(6));
        p.add(kiri(lblJumlah));
        p.add(kiri(lblTerakhir));
        p.add(kiri(lblRata));
        p.add(kiri(lblEstimasi));
        p.add(Box.createVerticalStrut(10));
        p.add(kiri(catatanKaki));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void hitungPrediksi() {
        prediksiMulai = app.hitungEstimasi();
        if (prediksiMulai == null) {
            prediksiSelesai = null;
            folikularMulai = folikularSelesai = null;
            tanggalOvulasi = null;
            lutealMulai = lutealSelesai = null;
            return;
        }
        long total = 0;
        for (CatatanHaid c : app.getRiwayat()) {
            total += c.getDurasi();
        }
        long rataDurasi = Math.max(1, Math.round((double) total / app.jumlahRiwayat()));
        prediksiSelesai = prediksiMulai.plusDays(rataDurasi - 1);

        CatatanHaid terakhir = app.getRiwayat().get(app.jumlahRiwayat() - 1);

        tanggalOvulasi = prediksiMulai.minusDays(14);

        folikularMulai = terakhir.getTanggalMulai();
        folikularSelesai = tanggalOvulasi.minusDays(1);

        lutealMulai = tanggalOvulasi.plusDays(1);
        lutealSelesai = prediksiMulai.minusDays(1);
    }

    private int cariCatatan(LocalDate d) {
        ArrayList<CatatanHaid> data = app.getRiwayat();
        for (int i = 0; i < data.size(); i++) {
            CatatanHaid c = data.get(i);
            if (!d.isBefore(c.getTanggalMulai()) && !d.isAfter(c.getTanggalSelesai())) {
                return i;
            }
        }
        return -1;
    }

    private Status statusHari(LocalDate d) {
        if (cariCatatan(d) >= 0) return Status.HAID;
        if (prediksiMulai != null && !d.isBefore(prediksiMulai) && !d.isAfter(prediksiSelesai)) {
            return Status.PERKIRAAN;
        }
        if (folikularMulai != null && !d.isBefore(folikularMulai) && !d.isAfter(folikularSelesai)) {
            return Status.FOLIKULAR;
        }
        if (tanggalOvulasi != null && d.equals(tanggalOvulasi)) {
            return Status.OVULASI;
        }
        if (lutealMulai != null && !d.isBefore(lutealMulai) && !d.isAfter(lutealSelesai)) {
            return Status.LUTEAL;
        }
        return Status.BIASA;
    }

    private void pilih(LocalDate tgl) {
        dipilih = tgl;
        bulan = YearMonth.from(tgl);
        gambarKalender();
        isiDetail();
    }

    private void gambarKalender() {
        lblBulan.setText(NAMA_BULAN[bulan.getMonthValue() - 1] + " " + bulan.getYear());
        panelGrid.removeAll();

        for (String h : NAMA_HARI_PENDEK) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
            l.setForeground(Color.GRAY);
            panelGrid.add(l);
        }

        LocalDate pertama = bulan.atDay(1);
        LocalDate awal = pertama.minusDays(pertama.getDayOfWeek().getValue() - 1);
        LocalDate hariIni = LocalDate.now();
        for (int i = 0; i < 42; i++) {
            LocalDate tgl = awal.plusDays(i);
            KotakHari kotak = new KotakHari(tgl, statusHari(tgl));
            kotak.dalamBulan = YearMonth.from(tgl).equals(bulan);
            kotak.dipilih = tgl.equals(dipilih);
            kotak.hariIni = tgl.equals(hariIni);
            kotak.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    pilih(tgl);
                }
            });
            panelGrid.add(kotak);
        }
        panelGrid.revalidate();
        panelGrid.repaint();
    }

    private void isiDetail() {
        lblTanggal.setText(NAMA_HARI[dipilih.getDayOfWeek().getValue() - 1] + ", "
                + dipilih.getDayOfMonth() + " " + NAMA_BULAN[dipilih.getMonthValue() - 1]
                + " " + dipilih.getYear());

        indeksDipilih = cariCatatan(dipilih);
        String teks;
        Status st = statusHari(dipilih);
        if (indeksDipilih >= 0) {
            CatatanHaid c = app.getRiwayat().get(indeksDipilih);
            long hariKe = ChronoUnit.DAYS.between(c.getTanggalMulai(), dipilih) + 1;
            teks = "Hari ke-" + hariKe + " dari " + c.getDurasi() + " hari haid"
                    + "<br><i>(Tumpang tindih dengan fase folikular: hormon FSH merangsang pertumbuhan folikel)</i>"
                    + "<br>Mulai: " + c.getTanggalMulai()
                    + "<br>Selesai: " + c.getTanggalSelesai()
                    + (c.getCatatan().isEmpty() ? "" : "<br>Catatan: " + esc(c.getCatatan()));
        } else if (st == Status.PERKIRAAN) {
            teks = "<b>Perkiraan haid berikutnya.</b><br>Estimasi berdasarkan rata-rata siklus yang dicatat.";
        } else if (st == Status.OVULASI) {
            teks = "<b>Fase Ovulasi (~24 jam).</b><br>Lonjakan hormon LH memicu pelepasan sel telur matang (menandai masa subur).";
        } else if (st == Status.LUTEAL) {
            teks = "<b>Fase Luteal (12–14 hari).</b><br>Fase setelah ovulasi hingga menjelang hari pertama haid berikutnya.";
        } else if (st == Status.FOLIKULAR) {
            teks = "<b>Fase Folikular.</b><br>Hormon FSH merangsang pertumbuhan folikel dan estrogen menebalkan dinding rahim.";
        } else {
            teks = "Belum ada catatan pada tanggal ini.";
        }
        lblDetail.setText("<html><body style='width:220px'>" + teks + "</body></html>");

        btnTambah.setVisible(indeksDipilih < 0);
        btnEdit.setVisible(indeksDipilih >= 0);
    }

    private void isiRingkasan() {
        ArrayList<CatatanHaid> data = app.getRiwayat();
        lblJumlah.setText("Jumlah riwayat: " + data.size());
        lblTerakhir.setText("Mulai terakhir: "
                + (data.isEmpty() ? "-" : data.get(data.size() - 1).getTanggalMulai()));

        double rata = app.hitungRataRataSiklus();
        lblRata.setText("Rata-rata siklus: "
                + (rata < 0 ? "- (butuh min. 2 catatan)" : String.format("%.1f hari", rata)));

        LocalDate est = app.hitungEstimasi();
        lblEstimasi.setText("Estimasi berikutnya: " + (est == null ? "-" : est.toString()));
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class KotakHari extends JComponent {
        private final LocalDate tanggal; // null = hanya contoh untuk legenda
        private final Status status;
        boolean dalamBulan = true;
        boolean dipilih = false;
        boolean hariIni = false;

        KotakHari(LocalDate tanggal, Status status) {
            this.tanggal = tanggal;
            this.status = status;
            setPreferredSize(new Dimension(64, 56));
            if (tanggal != null) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float arc = Math.min(14f, getHeight() / 3f);
            RoundRectangle2D bentuk = new RoundRectangle2D.Float(
                    1.5f, 1.5f, getWidth() - 3f, getHeight() - 3f, arc, arc);

            Color isi = Color.WHITE;
            if (status == Status.HAID) isi = MERAH_MUDA;
            else if (status == Status.PERKIRAAN) isi = KREM;
            else if (status == Status.FOLIKULAR) isi = HIJAU_MUDA;
            else if (status == Status.OVULASI) isi = UNGU_MUDA;
            else if (status == Status.LUTEAL) isi = KUNING_MUDA;
            g2.setColor(isi);
            g2.fill(bentuk);

            if (status == Status.HAID) {
                Shape klipLama = g2.getClip();
                g2.clip(bentuk);
                g2.setColor(GARIS_MERAH);
                g2.setStroke(new BasicStroke(2f));
                for (int y = 4; y < getHeight(); y += 7) {
                    g2.drawLine(0, y, getWidth(), y);
                }
                g2.setClip(klipLama);
            }

            if (dipilih || hariIni) {
                g2.setColor(hariIni ? BIRU : AKSEN);
                g2.setStroke(new BasicStroke(dipilih ? 3f : 2f));
            } else if (status == Status.PERKIRAAN) {
                g2.setColor(GARIS_KREM);
                g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{4f, 3f}, 0f));
            } else {
                g2.setColor(GARIS_KOTAK);
                g2.setStroke(new BasicStroke(1f));
            }
            g2.draw(bentuk);

            if (tanggal != null) {
                g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
                g2.setColor(dalamBulan ? new Color(60, 50, 55) : new Color(185, 180, 185));
                g2.drawString(String.valueOf(tanggal.getDayOfMonth()), 8, 21);

                if (hariIni) {
                    g2.setFont(getFont().deriveFont(Font.BOLD, 9f));
                    g2.setColor(new Color(120, 90, 60));
                    FontMetrics fm = g2.getFontMetrics();
                    String tanda = "HARI INI";
                    g2.drawString(tanda, getWidth() - fm.stringWidth(tanda) - 7, 20);
                }
            }
            g2.dispose();
        }
    }
}