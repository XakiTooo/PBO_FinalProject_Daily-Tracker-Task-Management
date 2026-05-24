package app.controller;

import app.dao.TaskDAO;
import app.model.Task;
import app.util.Session;

import java.time.LocalDate;
import java.util.List;

// Controller untuk menangani operasi task. Menjadi penghubung antara View (TaskPanel) dan DAO.
public class TaskController {
    private final TaskDAO taskDAO;

    public TaskController() {
        this.taskDAO = new TaskDAO();
    }

    // Ambil semua task user yang sedang login.
    public List<Task> getAllTasks() {
        int userId = Session.getCurrentUser().getId();
        return taskDAO.getAllByUserId(userId);
    }

    // Ambil task hari ini.
    public List<Task> getTodayTasks() {
        int userId = Session.getCurrentUser().getId();
        return taskDAO.getTodayTasks(userId);
    }

    // Hitung total task hari ini.
    public int countTodayTasks() {
        return taskDAO.countTodayTasks(Session.getCurrentUser().getId());
    }

    // Hitung task selesai hari ini.
    public int countTodayDoneTasks() {
        return taskDAO.countTodayDoneTasks(Session.getCurrentUser().getId());
    }

    // Hitung task belum selesai hari ini.
    public int countTodayPendingTasks() {
        return taskDAO.countTodayPendingTasks(Session.getCurrentUser().getId());
    }

    // Ambil task deadline terdekat.
    public List<Task> getUpcomingTasks(int limit) {
        return taskDAO.getUpcomingTasks(Session.getCurrentUser().getId(), limit);
    }

    // Ambil daftar kategori unik.
    public List<String> getAllCategories() {
        return taskDAO.getAllCategories(Session.getCurrentUser().getId());
    }

    // Tambah task baru dengan validasi.
    public String addTask(String title, String description, String category,
                          String priority, String status, LocalDate dueDate) {
        // Validasi
        if (title == null || title.trim().isEmpty()) {
            return "Judul task tidak boleh kosong!";
        }
        if (!isValidPriority(priority)) {
            return "Priority harus Low, Medium, atau High!";
        }
        if (!isValidStatus(status)) {
            return "Status harus Pending, In Progress, atau Done!";
        }

        Task task = new Task();
        task.setUserId(Session.getCurrentUser().getId());
        task.setTitle(title.trim());
        task.setDescription(description != null ? description.trim() : "");
        task.setCategory(category != null ? category.trim() : "");
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(dueDate);

        boolean success = taskDAO.insert(task);
        return success ? "SUCCESS" : "Gagal menambahkan task!";
    }

    // Update task dengan validasi.
    public String updateTask(int taskId, String title, String description, String category,
                             String priority, String status, LocalDate dueDate) {
        // Validasi
        if (title == null || title.trim().isEmpty()) {
            return "Judul task tidak boleh kosong!";
        }
        if (!isValidPriority(priority)) {
            return "Priority harus Low, Medium, atau High!";
        }
        if (!isValidStatus(status)) {
            return "Status harus Pending, In Progress, atau Done!";
        }

        Task task = new Task();
        task.setId(taskId);
        task.setUserId(Session.getCurrentUser().getId());
        task.setTitle(title.trim());
        task.setDescription(description != null ? description.trim() : "");
        task.setCategory(category != null ? category.trim() : "");
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(dueDate);

        boolean success = taskDAO.update(task);
        return success ? "SUCCESS" : "Gagal mengupdate task!";
    }

    // Hapus task.
    public boolean deleteTask(int taskId) {
        return taskDAO.delete(taskId, Session.getCurrentUser().getId());
    }

    // Update status task.
    public boolean updateStatus(int taskId, String status) {
        return taskDAO.updateStatus(taskId, Session.getCurrentUser().getId(), status);
    }

    // Cari dan filter task.
    public List<Task> searchTasks(String keyword, String statusFilter, String priorityFilter, LocalDate dateFilter) {
        return taskDAO.search(Session.getCurrentUser().getId(), keyword, statusFilter, priorityFilter, dateFilter);
    }

    // Validasi priority
    private boolean isValidPriority(String priority) {
        return "Low".equals(priority) || "Medium".equals(priority) || "High".equals(priority);
    }

    // Validasi status
    private boolean isValidStatus(String status) {
        return "Pending".equals(status) || "In Progress".equals(status) || "Done".equals(status);
    }
}
