package app.controller;

import app.dao.UserDAO;
import app.model.User;
import app.util.Session;

// Controller untuk menangani autentikasi user. Menjadi penghubung antara View (Login/Register) dan DAO.
public class AuthController {
    private final UserDAO userDAO;

    public AuthController() {
        this.userDAO = new UserDAO();
    }

    // Proses login user. @return User jika berhasil, null jika gagal
    public User login(String username, String password) {
        // Validasi input
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.trim().isEmpty()) {
            return null;
        }

        // Cari user di database
        User user = userDAO.login(username.trim(), password);
        if (user != null) {
            // Simpan sesi user yang login
            Session.setCurrentUser(user);
        }
        return user;
    }

    // Proses registrasi user baru. @return pesan hasil registrasi
    public String register(String username, String password, String name) {
        // Validasi input
        if (username == null || username.trim().isEmpty()) {
            return "Username tidak boleh kosong!";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Password tidak boleh kosong!";
        }
        if (name == null || name.trim().isEmpty()) {
            return "Nama tidak boleh kosong!";
        }

        // Cek apakah username sudah ada
        if (userDAO.isUsernameExists(username.trim())) {
            return "Username sudah terdaftar!";
        }

        // Buat user baru dan simpan ke database
        User newUser = new User(username.trim(), password, name.trim());
        boolean success = userDAO.register(newUser);
        return success ? "SUCCESS" : "Registrasi gagal. Silakan coba lagi.";
    }

    // Proses logout user.
    public void logout() {
        Session.clear();
    }
}
