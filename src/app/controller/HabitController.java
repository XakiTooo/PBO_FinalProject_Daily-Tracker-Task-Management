package app.controller;

import app.dao.HabitDAO;
import app.model.Habit;
import app.util.DateUtil;
import app.util.Session;

import java.time.LocalDate;
import java.util.List;

// Controller untuk menangani logika Habit Tracker.
public class HabitController {
    private final HabitDAO habitDAO;

    public HabitController() {
        this.habitDAO = new HabitDAO();
    }

    // Ambil semua habit beserta statusnya untuk hari ini.
    public List<Habit> getHabitsToday() {
        return habitDAO.getAllByUserIdWithStatus(Session.getCurrentUser().getId(), DateUtil.getToday());
    }

    // Tambah habit baru.
    public String addHabit(String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            return "Nama habit tidak boleh kosong!";
        }

        Habit habit = new Habit();
        habit.setUserId(Session.getCurrentUser().getId());
        habit.setName(name.trim());
        habit.setDescription(description != null ? description.trim() : "");

        boolean success = habitDAO.insertHabit(habit);
        return success ? "SUCCESS" : "Gagal menambahkan habit!";
    }

    // Update habit.
    public String updateHabit(int habitId, String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            return "Nama habit tidak boleh kosong!";
        }

        Habit habit = new Habit();
        habit.setId(habitId);
        habit.setUserId(Session.getCurrentUser().getId());
        habit.setName(name.trim());
        habit.setDescription(description != null ? description.trim() : "");

        boolean success = habitDAO.updateHabit(habit);
        return success ? "SUCCESS" : "Gagal mengupdate habit!";
    }

    // Hapus habit.
    public boolean deleteHabit(int habitId) {
        return habitDAO.deleteHabit(habitId, Session.getCurrentUser().getId());
    }

    // Toggle status habit untuk hari ini.
    public boolean toggleHabitCompletion(int habitId, boolean currentStatus) {
        if (currentStatus) {
            // Jika saat ini selesai, maka batalkan
            return habitDAO.markHabitUncompleted(habitId, DateUtil.getToday());
        } else {
            // Jika saat ini belum selesai, maka tandai selesai
            return habitDAO.markHabitCompleted(habitId, DateUtil.getToday());
        }
    }

    // Hitung ringkasan untuk dashboard.
    public int countTotalHabits() {
        return habitDAO.countTotalHabits(Session.getCurrentUser().getId());
    }

    public int countCompletedHabitsToday() {
        return habitDAO.countCompletedHabitsToday(Session.getCurrentUser().getId(), DateUtil.getToday());
    }
}
