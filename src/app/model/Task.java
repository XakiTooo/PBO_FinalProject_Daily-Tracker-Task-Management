package app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Model class untuk entitas Task. Merepresentasikan data tugas/task pengguna.
public class Task {
    private int id;
    private int userId;
    private String title;
    private String description;
    private String category;
    private String priority;   // Low, Medium, High
    private String status;     // Pending, In Progress, Done
    private LocalDate dueDate;
    private LocalDateTime createdAt;

    // Constructor kosong
    public Task() {}

    // Constructor lengkap
    public Task(int id, int userId, String title, String description, String category,
                String priority, String status, LocalDate dueDate, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
    }

    // Getter dan Setter (Encapsulation)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Task{id=" + id + ", title='" + title + "', status='" + status + "'}";
    }
}
