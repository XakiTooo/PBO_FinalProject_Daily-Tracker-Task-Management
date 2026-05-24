package app.dao;

import app.config.DatabaseConnection;
import app.model.Habit;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO class untuk operasi database tabel habits dan habit_logs.
public class HabitDAO {

    // Mengambil semua habit user beserta status penyelesaiannya untuk tanggal tertentu (biasanya hari ini).
    public List<Habit> getAllByUserIdWithStatus(int userId, LocalDate date) {
        List<Habit> habits = new ArrayList<>();
        // Menggunakan LEFT JOIN untuk mengetahui apakah habit tersebut ada di habit_logs pada tanggal yang diberikan
        String sql = "SELECT h.*, " +
                     "CASE WHEN l.id IS NOT NULL THEN 1 ELSE 0 END as is_completed, " +
                     "(SELECT COUNT(*) FROM habit_logs hl WHERE hl.habit_id = h.id AND hl.log_date > DATE_SUB(?, INTERVAL 7 DAY) AND hl.log_date <= ?) as count_7, " +
                     "(SELECT COUNT(*) FROM habit_logs hl WHERE hl.habit_id = h.id AND hl.log_date > DATE_SUB(?, INTERVAL 30 DAY) AND hl.log_date <= ?) as count_30 " +
                     "FROM habits h " +
                     "LEFT JOIN habit_logs l ON h.id = l.habit_id AND l.log_date = ? " +
                     "WHERE h.user_id = ? " +
                     "ORDER BY h.created_at ASC";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            Date sqlDate = Date.valueOf(date);
            stmt.setDate(1, sqlDate); // Untuk count_7 start
            stmt.setDate(2, sqlDate); // Untuk count_7 end
            stmt.setDate(3, sqlDate); // Untuk count_30 start
            stmt.setDate(4, sqlDate); // Untuk count_30 end
            stmt.setDate(5, sqlDate); // Untuk is_completed
            stmt.setInt(6, userId);   // Untuk user_id
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Habit habit = new Habit();
                habit.setId(rs.getInt("id"));
                habit.setUserId(rs.getInt("user_id"));
                habit.setName(rs.getString("name"));
                habit.setDescription(rs.getString("description"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                habit.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
                
                // Status selesai
                habit.setCompletedToday(rs.getInt("is_completed") == 1);
                
                // Statistik
                habit.setCompletedLast7Days(rs.getInt("count_7"));
                habit.setCompletedLast30Days(rs.getInt("count_30"));
                
                habits.add(habit);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return habits;
    }

    // Tambah habit baru.
    public boolean insertHabit(Habit habit) {
        String sql = "INSERT INTO habits (user_id, name, description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, habit.getUserId());
            stmt.setString(2, habit.getName());
            stmt.setString(3, habit.getDescription());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Edit habit.
    public boolean updateHabit(Habit habit) {
        String sql = "UPDATE habits SET name=?, description=? WHERE id=? AND user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, habit.getName());
            stmt.setString(2, habit.getDescription());
            stmt.setInt(3, habit.getId());
            stmt.setInt(4, habit.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hapus habit (habit_logs akan ikut terhapus karena ON DELETE CASCADE).
    public boolean deleteHabit(int habitId, int userId) {
        String sql = "DELETE FROM habits WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, habitId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tandai habit sebagai selesai pada tanggal tertentu.
    public boolean markHabitCompleted(int habitId, LocalDate date) {
        String sql = "INSERT IGNORE INTO habit_logs (habit_id, log_date) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, habitId);
            stmt.setDate(2, Date.valueOf(date));
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tandai habit sebagai belum selesai pada tanggal tertentu.
    public boolean markHabitUncompleted(int habitId, LocalDate date) {
        String sql = "DELETE FROM habit_logs WHERE habit_id = ? AND log_date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, habitId);
            stmt.setDate(2, Date.valueOf(date));
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Menghitung total habit untuk dashboard.
    public int countTotalHabits(int userId) {
        String sql = "SELECT COUNT(*) FROM habits WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Menghitung total habit yang diselesaikan hari ini.
    public int countCompletedHabitsToday(int userId, LocalDate date) {
        String sql = "SELECT COUNT(*) FROM habit_logs l " +
                     "JOIN habits h ON l.habit_id = h.id " +
                     "WHERE h.user_id = ? AND l.log_date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
