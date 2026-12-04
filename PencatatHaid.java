import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Stack;

public class PencatatHaid {
    private static final int DURASI_MAKS = 15;

    private final ArrayList<CatatanHaid> riwayat = new ArrayList<>();
    private final Stack<CatatanHaid> tempatSampah = new Stack<>();
    private String namaFile;

    public PencatatHaid(String namaFile) {
        this.namaFile = namaFile;
    }

    public void setNamaFile(String namaFile) {
        this.namaFile = namaFile;
    }

    public ArrayList<CatatanHaid> getRiwayat() { return riwayat; }
    public int jumlahRiwayat()                  { return riwayat.size(); }

    public String validasiData(LocalDate mulai, LocalDate selesai, int indeksDiabaikan) {
        if (mulai == null || selesai == null) {
            return "Tanggal mulai dan selesai wajib diisi.";
        }
        if (selesai.isBefore(mulai)) {
            return "Tanggal selesai tidak boleh sebelum tanggal mulai.";
        }
        long durasi = ChronoUnit.DAYS.between(mulai, selesai) + 1;
        if (durasi > DURASI_MAKS) {
            return "Durasi " + durasi + " hari terlalu panjang (maks " + DURASI_MAKS + " hari).";
        }
        for (int i = 0; i < riwayat.size(); i++) {
            if (i == indeksDiabaikan) continue;
            CatatanHaid c = riwayat.get(i);
            boolean bertabrakan = !mulai.isAfter(c.getTanggalSelesai()) && !selesai.isBefore(c.getTanggalMulai());
            if (bertabrakan) {
                return "Rentang tanggal bertabrakan dengan catatan lain: " + c;
            }
        }
        return null;
    }

    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh 2026-11-27.");
        }
    }

    public void tambahCatatan(LocalDate mulai, LocalDate selesai, String catatan) {
        String error = validasiData(mulai, selesai, -1);
        if (error != null) throw new IllegalArgumentException(error);
        riwayat.add(new CatatanHaid(mulai, selesai, catatan));
        urutkan();
    }

    public void editCatatan(int indeks, LocalDate mulai, LocalDate selesai, String catatan) {
        cekIndeks(indeks);
        String error = validasiData(mulai, selesai, indeks);
        if (error != null) throw new IllegalArgumentException(error);
        CatatanHaid c = riwayat.get(indeks);
        c.setTanggalMulai(mulai);
        c.setTanggalSelesai(selesai);
        c.setCatatan(catatan);
        urutkan();
    }

    public void hapusCatatan(int indeks) {
        cekIndeks(indeks);
        tempatSampah.push(riwayat.remove(indeks));
    }

    public boolean undoHapus() {
        if (tempatSampah.isEmpty()) return false;
        riwayat.add(tempatSampah.pop());
        urutkan();
        return true;
    }

    private void cekIndeks(int indeks) {
        if (indeks < 0 || indeks >= riwayat.size()) {
            throw new IndexOutOfBoundsException("Nomor catatan tidak valid.");
        }
    }

    private void urutkan() {
        riwayat.sort(Comparator.comparing(CatatanHaid::getTanggalMulai));
    }

    public ArrayList<Long> hitungSiklus() {
        ArrayList<Long> hasil = new ArrayList<>();
        for (int i = 1; i < riwayat.size(); i++) {
            LocalDate sebelumnya = riwayat.get(i - 1).getTanggalMulai();
            LocalDate berikutnya = riwayat.get(i).getTanggalMulai();
            hasil.add(ChronoUnit.DAYS.between(sebelumnya, berikutnya));
        }
        return hasil;
    }

    public double hitungRataRataSiklus() {
        ArrayList<Long> siklus = hitungSiklus();
        if (siklus.isEmpty()) return -1;
        long total = 0;
        for (long s : siklus) total += s;
        return (double) total / siklus.size();
    }

    public LocalDate hitungEstimasi() {
        double rata = hitungRataRataSiklus();
        if (rata < 0) return null;
        LocalDate terakhir = riwayat.get(riwayat.size() - 1).getTanggalMulai();
        return terakhir.plusDays(Math.round(rata));
    }

    public LocalDate hitungEstimasiOvulasi() {
        LocalDate haidBerikutnya = hitungEstimasi();
        if (haidBerikutnya == null) return null;
        return haidBerikutnya.minusDays(14);
    }

    public void simpanData() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            for (CatatanHaid c : riwayat) {
                bw.write(c.keBaris());
                bw.newLine();
            }
        }
    }

    public void bacaData() throws IOException {
        riwayat.clear();
        File file = new File(namaFile);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) continue;
                try {
                    riwayat.add(CatatanHaid.dariBaris(baris));
                } catch (Exception e) {
                    System.out.println("Baris dilewati (format salah): " + baris);
                }
            }
        }
        urutkan();
    }
}