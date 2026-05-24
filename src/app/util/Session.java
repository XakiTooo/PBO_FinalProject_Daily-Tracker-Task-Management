package app.util;

import app.model.User;

// Utility class untuk menyimpan sesi user yang sedang login. Menggunakan pattern Singleton sederhana.
public class Session {
    private static User currentUser;

    // Set user yang sedang login.
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Ambil user yang sedang login.
    public static User getCurrentUser() {
        return currentUser;
    }

    // Hapus sesi (logout).
    public static void clear() {
        currentUser = null;
    }

    // Cek apakah ada user yang sedang login.
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
