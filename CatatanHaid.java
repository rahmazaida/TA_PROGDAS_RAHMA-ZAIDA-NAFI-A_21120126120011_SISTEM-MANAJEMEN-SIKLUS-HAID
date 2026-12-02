import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class CatatanHaid {
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private String catatan;

    public CatatanHaid(LocalDate tanggalMulai, LocalDate tanggalSelesai, String catatan) {
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.catatan = (catatan == null) ? "" : catatan.replace("|", " ").trim();
    }

    public LocalDate getTanggalMulai()   { return tanggalMulai; }
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public String getCatatan()           { return catatan; }

    public void setTanggalMulai(LocalDate t)   { this.tanggalMulai = t; }
    public void setTanggalSelesai(LocalDate t) { this.tanggalSelesai = t; }
    public void setCatatan(String c)           { this.catatan = (c == null) ? "" : c.replace("|", " ").trim(); }

    public long getDurasi() {
        return ChronoUnit.DAYS.between(tanggalMulai, tanggalSelesai) + 1;
    }

    public String keBaris() {
        return tanggalMulai + "|" + tanggalSelesai + "|" + catatan;
    }

    public static CatatanHaid dariBaris(String baris) {
        String[] bagian = baris.split("\\|", -1);
        if (bagian.length < 2) {
            throw new IllegalArgumentException("Format baris salah: " + baris);
        }
        LocalDate mulai = LocalDate.parse(bagian[0].trim());
        LocalDate selesai = LocalDate.parse(bagian[1].trim());
        String catatan = (bagian.length >= 3) ? bagian[2] : "";
        return new CatatanHaid(mulai, selesai, catatan);
    }

    @Override
    public String toString() {
        return tanggalMulai + " s/d " + tanggalSelesai + " (" + getDurasi() + " hari)"
                + (catatan.isEmpty() ? "" : " - " + catatan);
    }
}