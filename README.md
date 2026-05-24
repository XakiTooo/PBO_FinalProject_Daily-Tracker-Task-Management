# Daily Tracker + Task Management

Sebuah aplikasi berbasis Java Desktop (Java Swing) yang dirancang untuk membantu pengguna mengelola produktivitas harian melalui fitur pencatatan tugas (Task Management) dan pelacakan kebiasaan harian (Habit Tracker). Aplikasi ini dibangun sebagai Final Project Praktikum Pemrograman Berorientasi Objek (PBO).

---

## 1. Deskripsi Aplikasi
**Daily Tracker + Task Management** adalah aplikasi yang memudahkan pengguna untuk:
- Mencatat tugas (Tugas Kuliah, Pekerjaan, dll) dengan kategori, prioritas, dan tenggat waktu (due date).
- Memantau kebiasaan harian (Habit Tracker) yang harus dilakukan setiap hari, seperti membaca buku atau olahraga ringan.
- Melihat ringkasan produktivitas harian di halaman Dasbor.
Aplikasi ini ditujukan untuk meningkatkan kedisiplinan dan membantu melacak progres pengerjaan tugas secara *real-time*.

---

## 2. Fitur Utama
- **Autentikasi Pengguna**: Login dan Register akun pengguna. Data setiap pengguna bersifat privat dan terisolasi.
- **Dashboard Cerdas**: Menampilkan ringkasan progres harian, deadline tugas terdekat, dan daftar kebiasaan hari ini. Dilengkapi dengan "Mesin Waktu" untuk simulasi ganti hari.
- **Manajemen Tugas (Tasks)**:
  - Tambah, Edit, dan Hapus tugas.
  - Kategorisasi dengan *dropdown* cerdas yang mendeteksi histori kategori.
  - Pengurutan dan filter berdasarkan kata kunci, prioritas (Low, Medium, High), status (Pending, In Progress, Done), dan tanggal.
- **Habit Tracker**:
  - Daftar kebiasaan yang harus dilakukan setiap hari.
  - Status kebiasaan (*Selesai/Belum*) yang akan otomatis di-*reset* saat berganti hari.
  - Statistik pencapaian kebiasaan selama 7 hari dan 30 hari terakhir.

---

## 3. Penerapan Konsep OOP
Aplikasi ini secara ketat menerapkan 4 pilar utama Pemrograman Berorientasi Objek (OOP):
- **Encapsulation (Enkapsulasi)**: Semua atribut dalam kelas Model (seperti `User`, `Task`, `Habit`) dideklarasikan sebagai `private` dan hanya bisa diakses atau diubah melalui *Getter* dan *Setter*.
- **Inheritance (Pewarisan)**: Hampir semua tampilan GUI mewarisi (extends) komponen bawaan Java Swing seperti `JFrame` (untuk `MainFrame`, `LoginView`) dan `JPanel` (untuk `DashboardPanel`, `TaskPanel`).
- **Polymorphism (Polimorfisme)**: Penggunaan *Overriding* pada model tabel abstrak (`DefaultTableModel`) serta teknik perenderan sel khusus (`DefaultTableCellRenderer`) yang di-override menyesuaikan komponen (warna, status).
- **Abstraction (Abstraksi)**: (Tersirat melalui pemisahan logika) Interaksi antar layar diabstraksi melalui *controller*, sehingga tampilan tidak perlu tahu bagaimana *query database* dieksekusi secara spesifik.

---

## 4. Penerapan Arsitektur MVC
Project ini memisahkan kode menjadi 3 lapisan (Model - View - Controller) agar terstruktur rapi:
- **Model (`app.model`)**: Berisi cetak biru objek entitas seperti `Task.java`, `User.java`, dan `Habit.java`. Tidak ada logika tampilan di sini.
- **View (`app.view`)**: Berisi antarmuka pengguna berbasis Java Swing (`MainFrame.java`, `TaskPanel.java`, dll). Tugasnya hanya untuk menangani *input* pengguna dan menampilkan data.
- **Controller (`app.controller`)**: Penghubung antara *View* dan basis data (lewat *DAO*). Di sinilah logika bisnis (seperti validasi input dan pengecekan otentikasi) diproses.

---

## 5. Struktur Folder
```text
Final_Project/
├── src/
│   └── app/
│       ├── config/        # Konfigurasi Database (DatabaseConnection.java)
│       ├── controller/    # Logika Bisnis (AuthController, TaskController, dll)
│       ├── dao/           # Akses Data ke MySQL (UserDAO, TaskDAO, HabitDAO)
│       ├── model/         # Entitas Data (User, Task, Habit)
│       ├── util/          # Utility (DateUtil, Session)
│       ├── view/          # Antarmuka Pengguna (LoginView, MainFrame, dll)
│       └── Main.java      # Entry Point Aplikasi
├── database.sql           # Script Pembuatan Database MySQL
├── pom.xml                # (Opsional) File konfigurasi Maven (Jika menggunakan Maven)
└── README.md              # Dokumentasi ini
```

---

## 6. Desain Database
Aplikasi ini menggunakan MySQL (melalui XAMPP) dengan nama database `daily_tracker_db`.
Struktur Tabel:
1. **`users`**: Menyimpan data pengguna (id, username, password, name).
2. **`tasks`**: Menyimpan daftar tugas dengan relasi *Foreign Key* `user_id` merujuk ke tabel `users`.
3. **`habits`**: Menyimpan daftar/master kebiasaan per pengguna.
4. **`habit_logs`**: Menyimpan catatan tanggal kapan sebuah kebiasaan (habit_id) ditandai selesai (*completed*). Tabel ini menggunakan skema `UNIQUE(habit_id, log_date)` untuk mencegah duplikasi centang di hari yang sama.

---

## 7. Cara Menjalankan Aplikasi
1. Nyalakan modul **Apache** dan **MySQL** pada panel XAMPP.
2. Buka [http://localhost/phpmyadmin/](http://localhost/phpmyadmin/).
3. Buat database baru bernama `daily_tracker_db` (atau *Import* langsung `database.sql` ke phpMyAdmin).
4. Pastikan file `mysql-connector-j` (MySQL JDBC Driver) sudah terpasang di *Libraries* proyek NetBeans/IDE Anda.
5. Buka proyek ini di **NetBeans** atau IDE Java lainnya.
6. Jalankan (*Run*) file `src/app/Main.java`.
7. Gunakan akun demo (Username: `demo`, Password: `demo123`) atau buat akun baru di menu Register.

---

## 8. Screenshot Aplikasi

*(Ganti tag gambar di bawah ini dengan screenshot aplikasi Anda untuk keperluan laporan)*

- **Halaman Login & Register**
  ![Login Screen Placeholder]()
- **Halaman Dashboard**
  ![Dashboard Placeholder]()
- **Halaman Task Management**
  ![Task Management Placeholder]()
- **Halaman Habit Tracker**
  ![Habit Tracker Placeholder]()

---

## 9. Pembagian Tugas Anggota Kelompok
*(Sesuaikan dengan anggota kelompok Anda)*

- **Anggota 1 (NIM - Nama)**: 
  - Mendesain struktur Database & Relasi (DAO Layer).
  - Mengimplementasikan fitur Autentikasi (Login/Register).
- **Anggota 2 (NIM - Nama)**: 
  - Membangun antarmuka pengguna (View) menggunakan Java Swing.
  - Menyusun logika bisnis di TaskController.
- **Anggota 3 (NIM - Nama)**: 
  - Mengintegrasikan fungsi Habit Tracker dan fitur "Mesin Waktu".
  - Merapikan struktur Model dan dokumentasi proyek.

---

## 10. Catatan Keamanan Penting
> **Perhatian:**
> Pada versi tugas akhir PBO ini, penyimpanan kata sandi (`password`) di tabel `users` dilakukan menggunakan *Plain-Text* (teks biasa) guna mempermudah proses demonstrasi dan penilaian (*grading*). 
> 
> Pada aplikasi tingkat produksi di dunia nyata (*real-world applications*), **dilarang keras** menyimpan password dalam bentuk plain-text. Aplikasi wajib menggunakan algoritma *hashing* yang aman (seperti **BCrypt** atau **Argon2**) untuk mengenkripsi kata sandi sebelum masuk ke basis data.
