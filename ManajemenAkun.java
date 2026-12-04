import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;

public class ManajemenAkun {

    private static class Akun {
        String username;
        String password;
        String nama;

        Akun(String username, String password, String nama) {
            this.username = username;
            this.password = password;
            this.nama = nama;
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

    public String getNama(String username) {
        Akun a = cariAkun(normalisasi(username));
        return (a == null || a.nama.isEmpty()) ? username : a.nama;
    }

    public String getPassword(String username) {
        Akun a = cariAkun(normalisasi(username));
        return (a == null) ? "" : a.password;
    }

    public void daftar(String nama, String username, String password, String konfirmasi) throws IOException {
        username = normalisasi(username);
        nama = (nama == null) ? "" : nama.replace("|", " ").trim();

        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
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

        Akun baru = new Akun(username, password, nama);
        daftarAkun.add(baru);
        try {
            simpanData();
        } catch (IOException e) {
            daftarAkun.remove(baru);
            throw e;
        }
    }

    public String updateProfil(String usernameLama, String namaBaru, String usernameBaru, String passwordBaru) throws IOException {
        usernameLama = normalisasi(usernameLama);
        usernameBaru = normalisasi(usernameBaru);
        namaBaru = (namaBaru == null) ? "" : namaBaru.replace("|", " ").trim();

        Akun a = cariAkun(usernameLama);
        if (a == null) {
            throw new IllegalArgumentException("Akun tidak ditemukan.");
        }
        if (namaBaru.isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        if (!usernameBaru.matches("[a-z0-9_]{3,20}")) {
            throw new IllegalArgumentException(
                    "Username 3-20 karakter, hanya huruf, angka, dan underscore (_).");
        }
        if (!usernameBaru.equals(usernameLama) && cariAkun(usernameBaru) != null) {
            throw new IllegalArgumentException("Username sudah dipakai akun lain.");
        }
        if (passwordBaru == null || passwordBaru.length() < PASSWORD_MIN) {
            throw new IllegalArgumentException("Password minimal " + PASSWORD_MIN + " karakter.");
        }

        String namaLama = a.nama;
        String passLama = a.password;

        a.nama = namaBaru;
        a.username = usernameBaru;
        a.password = passwordBaru;

        try {
            simpanData();
            if (!usernameBaru.equals(usernameLama)) {
                Path fileLama = Paths.get(namaFileData(usernameLama));
                Path fileBaru = Paths.get(namaFileData(usernameBaru));
                if (Files.exists(fileLama)) {
                    Files.move(fileLama, fileBaru, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            a.nama = namaLama;
            a.username = usernameLama;
            a.password = passLama;
            throw e;
        }

        return usernameBaru;
    }

    public boolean login(String username, String password) {
        Akun a = cariAkun(normalisasi(username));
        if (a == null || password == null) return false;
        return a.password.equals(password);
    }

    public void simpanData() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(namaFile))) {
            for (Akun a : daftarAkun) {
                bw.write(a.username + "|" + a.password + "|" + a.nama);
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
                String[] bagian = baris.split("\\|", -1);
                if (bagian.length >= 2) {
                    String nama = (bagian.length >= 3 && !bagian[2].isEmpty()) ? bagian[2] : bagian[0];
                    daftarAkun.add(new Akun(bagian[0], bagian[1], nama));
                }
            }
        }
    }
}