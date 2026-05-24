package app.model;

import java.time.LocalDateTime;

// Model class untuk entitas Habit. Menyimpan informasi habit dan status penyelesaiannya untuk hari yang sedang dilihat.
public class Habit {
    private int id;
    private int userId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    
    // Status penyelesaian khusus untuk tampilan saat ini
    private boolean isCompletedToday;
    
    // Statistik
    private int completedLast7Days;
    private int completedLast30Days;

    public Habit() {}

    public Habit(int id, int userId, String name, String description, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.isCompletedToday = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isCompletedToday() { return isCompletedToday; }
    public void setCompletedToday(boolean completedToday) { isCompletedToday = completedToday; }

    public int getCompletedLast7Days() { return completedLast7Days; }
    public void setCompletedLast7Days(int completedLast7Days) { this.completedLast7Days = completedLast7Days; }

    public int getCompletedLast30Days() { return completedLast30Days; }
    public void setCompletedLast30Days(int completedLast30Days) { this.completedLast30Days = completedLast30Days; }

    @Override
    public String toString() {
        return "Habit{id=" + id + ", name='" + name + "', completed=" + isCompletedToday + "}";
    }
}
