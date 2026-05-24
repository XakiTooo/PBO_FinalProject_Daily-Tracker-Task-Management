package app.dao;

import app.config.DatabaseConnection;
import app.model.Task;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO class untuk operasi database tabel tasks. Menangani CRUD task pengguna.
public class TaskDAO {

    // Ambil semua task berdasarkan user_id.
    public List<Task> getAllByUserId(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY due_date ASC, priority DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    // Ambil task hari ini berdasarkan user_id.
    public List<Task> getTodayTasks(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND due_date = CURDATE() ORDER BY priority DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    // Mengambil daftar kategori unik dari task user.
    public List<String> getAllCategories(int userId) {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM tasks WHERE user_id = ? AND category IS NOT NULL AND category != ''";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    // Hitung jumlah task hari ini.
    public int countTodayTasks(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND due_date = CURDATE()";
        return countQuery(sql, userId);
    }

    // Hitung jumlah task selesai hari ini.
    public int countTodayDoneTasks(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND due_date = CURDATE() AND status = 'Done'";
        return countQuery(sql, userId);
    }

    // Hitung jumlah task belum selesai hari ini.
    public int countTodayPendingTasks(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND due_date = CURDATE() AND status != 'Done'";
        return countQuery(sql, userId);
    }

    // Ambil task dengan deadline terdekat (belum selesai).
    public List<Task> getUpcomingTasks(int userId, int limit) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? AND status != 'Done' AND due_date >= CURDATE() ORDER BY due_date ASC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    // Tambah task baru.
    public boolean insert(Task task) {
        String sql = "INSERT INTO tasks (user_id, title, description, category, priority, status, due_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, task.getUserId());
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            stmt.setString(4, task.getCategory());
            stmt.setString(5, task.getPriority());
            stmt.setString(6, task.getStatus());
            stmt.setDate(7, task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update task yang sudah ada.
    public boolean update(Task task) {
        String sql = "UPDATE tasks SET title=?, description=?, category=?, priority=?, status=?, due_date=? WHERE id=? AND user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getCategory());
            stmt.setString(4, task.getPriority());
            stmt.setString(5, task.getStatus());
            stmt.setDate(6, task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null);
            stmt.setInt(7, task.getId());
            stmt.setInt(8, task.getUserId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hapus task berdasarkan id.
    public boolean delete(int taskId, int userId) {
        String sql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update status task (toggle selesai/belum).
    public boolean updateStatus(int taskId, int userId, String status) {
        String sql = "UPDATE tasks SET status = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, taskId);
            stmt.setInt(3, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cari task berdasarkan title, filter status, priority, dan due_date.
    public List<Task> search(int userId, String keyword, String statusFilter, String priorityFilter, LocalDate dateFilter) {
        List<Task> tasks = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tasks WHERE user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }
        if (statusFilter != null && !statusFilter.equals("All")) {
            sql.append(" AND status = ?");
            params.add(statusFilter);
        }
        if (priorityFilter != null && !priorityFilter.equals("All")) {
            sql.append(" AND priority = ?");
            params.add(priorityFilter);
        }
        if (dateFilter != null) {
            sql.append(" AND due_date = ?");
            params.add(Date.valueOf(dateFilter));
        }
        sql.append(" ORDER BY due_date ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) param);
                } else if (param instanceof String) {
                    stmt.setString(i + 1, (String) param);
                } else if (param instanceof Date) {
                    stmt.setDate(i + 1, (Date) param);
                }
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    // Helper: menjalankan query COUNT.
    private int countQuery(String sql, int userId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Mapping ResultSet ke objek Task.
    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setUserId(rs.getInt("user_id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setCategory(rs.getString("category"));
        task.setPriority(rs.getString("priority"));
        task.setStatus(rs.getString("status"));
        Date dueDate = rs.getDate("due_date");
        task.setDueDate(dueDate != null ? dueDate.toLocalDate() : null);
        Timestamp createdAt = rs.getTimestamp("created_at");
        task.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
        return task;
    }
}
