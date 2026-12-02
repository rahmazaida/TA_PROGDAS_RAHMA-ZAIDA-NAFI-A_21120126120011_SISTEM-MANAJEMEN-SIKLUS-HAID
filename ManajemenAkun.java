import java.io.*;
import java.util.ArrayList;

public class ManajemenAkun {

    private static class Akun {
        String username;
        String password;

        Akun(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    private static final int PASSWORD_MIN = 6;

    private final ArrayList<Akun> daftarAkun = new ArrayList<>();
    private final String namaFile;

    public ManajemenAkun(String namaFile) {
        this.namaFile = namaFile;
    }

    public static String normalisasi(String username) {
        return (username == null) ? "" : username.trim().toLowerCase();
    }

    public static String namaFileData(String username) {
        return "riwayat_" + normalisasi(username) + ".txt";
    }

    private Akun cariAkun(String username) {
        for (Akun a : daftarAkun) {
            if (a.username.equals(username)) return a;
        }
        return null;
    }

    public void daftar(String username, String password, String konfirmasi) throws IOException {
        username = normalisasi(username);

        if (!username.matches("[a-z0-9_]{3,20}")) {
            throw new IllegalArgumentException(
                    "Username 3-20 karakter, hanya huruf, angka, dan underscore (_).");
        }
        if (cariAkun(username) != null) {
            throw new IllegalArgumentException("Username sudah dipakai, pilih yang lain.");
        }
        if (password == null || password.length() < PASSWORD_MIN) {
            throw new IllegalArgumentException("Password minimal " + PASSWORD_MIN + " karakter.");
        }
        if (!password.equals(konfirmasi)) {
            throw new IllegalArgumentException("Konfirmasi password tidak sama.");
        }

        Akun baru = new Akun(username, password);
        daftarAkun.add(baru);
        try {
            simpanData();
        } catch (IOException e) {
            daftarAkun.remove(baru);
            throw e;
        }
    }

    public boolean login(String username, String password) {
        Akun a = cariAkun(normalisasi(username));
        if (a == null || password == null) return false;
        return a.password.equals(password);
    }

    public void simpanData() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            for (Akun a : daftarAkun) {
                bw.write(a.username + "|" + a.password);
                bw.newLine();
            }
        }
    }

    public void bacaData() throws IOException {
        daftarAkun.clear();
        File file = new File(namaFile);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) continue;
                String[] bagian = baris.split("\\|");
                if (bagian.length == 2) {
                    daftarAkun.add(new Akun(bagian[0], bagian[1]));
                }
            }
        }
    }
}