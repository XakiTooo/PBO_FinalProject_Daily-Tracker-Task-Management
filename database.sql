-- ============================================
-- Daily Tracker & Habit Tracker Database
-- Jalankan file ini di phpMyAdmin (XAMPP)
-- ============================================

CREATE DATABASE IF NOT EXISTS daily_tracker_db;
USE daily_tracker_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    priority ENUM('Low', 'Medium', 'High') DEFAULT 'Medium',
    status ENUM('Pending', 'In Progress', 'Done') DEFAULT 'Pending',
    due_date DATE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS habits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_habits_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS habit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    habit_id INT NOT NULL,
    log_date DATE NOT NULL,
    CONSTRAINT fk_habit_logs_habit
        FOREIGN KEY (habit_id)
        REFERENCES habits(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    UNIQUE KEY unique_habit_log (habit_id, log_date)
);

-- ============================================
-- Data demo untuk testing
-- ============================================
INSERT INTO users (username, password, name)
VALUES
('demo', 'demo123', 'User Demo');

INSERT INTO tasks (user_id, title, description, category, priority, status, due_date)
VALUES
(1, 'Belajar PBO', 'Mengerjakan project akhir PBO Java Swing', 'Kuliah', 'High', 'In Progress', CURDATE()),
(1, 'Olahraga ringan', 'Jogging 20 menit', 'Kesehatan', 'Medium', 'Pending', CURDATE()),
(1, 'Review materi MVC', 'Mempelajari ulang konsep Model View Controller', 'Kuliah', 'High', 'Done', CURDATE());

INSERT INTO habits (user_id, name, description)
VALUES
(1, 'Membaca Buku', 'Baca minimal 10 halaman buku setiap hari'),
(1, 'Olahraga Pagi', 'Olahraga ringan selama 15 menit setelah bangun'),
(1, 'Minum Air', 'Minum minimal 8 gelas air');

INSERT INTO habit_logs (habit_id, log_date)
VALUES
(1, CURDATE()),
(3, CURDATE());
