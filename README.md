# Sistem Manajemen Siklus Haid: Aplikasi Pencatatan dan Prediksi Siklus
### Nama : Rahma Zaida Nafi'a
### NIM  : 21120126120011
##
### Fitur
* Sistem autentikasi (Daftar dan Login) dan riwayat pengguna dengan penyimpanan data akun ke file teks (.txt)
* Pencatatan siklus menstruasi (tanggal mulai, tanggal selesai, durasi otomatis, dan catatan opsional)
* Kalender yang memvisualisasikan fase siklus: Hari Haid, Perkiraan Haid, Fase Folikular, Fase Ovulasi, dan Fase Luteal
* Estimasi otomatis jadwal haid berikutnya dan masa ovulasi berdasarkan rata-rata riwayat siklus
* Riwayat haid lengkap dengan fitur Edit, Hapus, serta Undo Hapus

### Penerapan Modul
| Modul | Penerapan | Lokasi |
| :--- | :--- | :--- |
| 1 - Variabel, Tipe Data, Array | Konstanta (`DURASI_MAKS`), tipe data (`LocalDate`, `String`, `long`, `double`), array nama bulan/hari, `HashMap` untuk data akun, dan `ArrayList` untuk riwayat | `CatatanHaid.java`, `PencatatHaid.java`, `FormLogin.java`, `KalenderDashboard.java` |
| 2 - Pengkondisian | Validasi input registrasi/login, validasi durasi & tabrakan jadwal haid, serta penentuan warna fase siklus pada kalender (`if-else if`) | `PencatatHaid.java`, `FormLogin.java`, `KalenderDashboard.java` |
| 3 - Perulangan | Perulangan `for` / `for-each` / `while` untuk merender tombol tanggal kalender, mengisi tabel riwayat, menghitung rata-rata siklus, dan membaca file `.txt` | `KalenderDashboard.java`, `FormUtama.java`, `PencatatHaid.java`, `FormLogin.java` |
| 4 - Function & Method | `tambahCatatan()`, `editCatatan()`, `hapusCatatan()`, `undoHapus()`, `hitungRataRataSiklus()`, `hitungEstimasi()`, `aksiDaftar()`, `aksiLogin()`, dll. | `PencatatHaid.java`, `FormLogin.java`, `FormUtama.java` |
| 5 & 6 - OOP I & II | Pemisahan tanggung jawab per *class* (`CatatanHaid`, `PencatatHaid`, `FormLogin`, `FormUtama`, `KalenderDashboard`), enkapsulasi (`private` atribut, `getter`/`setter`), dan *method overriding* (`toString()`, `isCellEditable()`) | `CatatanHaid.java`, `PencatatHaid.java`, `FormUtama.java` |
| 7 - Stack & Queue | Implementasi **Stack (LIFO)** (`Stack<CatatanHaid> tempatSampah`) untuk fitur **Undo Hapus** catatan riwayat menstruasi | `PencatatHaid.java`, `FormUtama.java` |
| 8 - GUI | Antarmuka grafis Java Swing (`JFrame`, `JTabbedPane`, `CardLayout`, `JTable`, `JSpinner`, `JPasswordField`, dan grid `JButton` kalender) | `FormLogin.java`, `FormUtama.java`, `KalenderDashboard.java` |
