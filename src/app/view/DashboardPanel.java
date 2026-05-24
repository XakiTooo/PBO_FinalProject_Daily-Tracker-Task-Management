package app.view;

import app.controller.HabitController;
import app.controller.TaskController;
import app.model.Habit;
import app.model.Task;
import app.util.DateUtil;
import app.util.Session;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Panel Dashboard. Menampilkan ringkasan progres harian, statistik task, dan deadline terdekat.
public class DashboardPanel extends JPanel {
    private static final Color PRIMARY = new Color(74, 108, 247);
    private static final Color ACCENT = new Color(108, 99, 255);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color DANGER = new Color(239, 68, 68);

    private final TaskController taskController;
    private final HabitController habitController;

    private JLabel totalTaskLabel, doneTaskLabel, pendingTaskLabel, progressLabel;
    private JProgressBar progressBar;
    private JPanel upcomingPanel;
    private JPanel habitListPanel;

    public DashboardPanel() {
        taskController = new TaskController();
        habitController = new HabitController();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // === HEADER ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_DARK);

        String todayStr = DateUtil.getToday().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        JLabel dateLabel = new JLabel(todayStr);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(TEXT_MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BG_COLOR);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(dateLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        // === STATS CARDS ===
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(BG_COLOR);
        statsPanel.setPreferredSize(new Dimension(0, 110));

        totalTaskLabel = new JLabel("0");
        doneTaskLabel = new JLabel("0");
        pendingTaskLabel = new JLabel("0");
        progressLabel = new JLabel("0%");

        statsPanel.add(createStatCard("", "Total Task Hari Ini", totalTaskLabel, PRIMARY));
        statsPanel.add(createStatCard("", "Task Selesai", doneTaskLabel, SUCCESS));
        statsPanel.add(createStatCard("", "Belum Selesai", pendingTaskLabel, WARNING));
        statsPanel.add(createStatCard("", "Progres Harian", progressLabel, ACCENT));

        // === PROGRESS BAR ===
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel progressTitle = new JLabel("Progres Penyelesaian Hari Ini");
        progressTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        progressTitle.setForeground(TEXT_DARK);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        progressBar.setForeground(PRIMARY);
        progressBar.setBackground(new Color(226, 232, 240));
        progressBar.setPreferredSize(new Dimension(0, 28));
        progressBar.setBorderPainted(false);

        progressPanel.add(progressTitle, BorderLayout.NORTH);
        progressPanel.add(Box.createVerticalStrut(12), BorderLayout.CENTER);
        JPanel progressBarWrapper = new JPanel(new BorderLayout());
        progressBarWrapper.setBackground(Color.WHITE);
        progressBarWrapper.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        progressBarWrapper.add(progressBar);
        progressPanel.add(progressBarWrapper, BorderLayout.SOUTH);

        // === BOTTOM: Upcoming Tasks + Mood ===
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        bottomPanel.setBackground(BG_COLOR);

        // Upcoming tasks
        JPanel upcomingCard = new JPanel(new BorderLayout());
        upcomingCard.setBackground(Color.WHITE);
        upcomingCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel upcomingTitle = new JLabel("Deadline Terdekat");
        upcomingTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        upcomingTitle.setForeground(TEXT_DARK);

        upcomingPanel = new JPanel();
        upcomingPanel.setLayout(new BoxLayout(upcomingPanel, BoxLayout.Y_AXIS));
        upcomingPanel.setBackground(Color.WHITE);

        JScrollPane upcomingScroll = new JScrollPane(upcomingPanel);
        upcomingScroll.setBorder(BorderFactory.createEmptyBorder());
        upcomingScroll.getViewport().setBackground(Color.WHITE);

        upcomingCard.add(upcomingTitle, BorderLayout.NORTH);
        upcomingCard.add(upcomingScroll, BorderLayout.CENTER);

        // Habit card (Interactive List)
        JPanel habitCard = new JPanel(new BorderLayout());
        habitCard.setBackground(Color.WHITE);
        habitCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        JLabel habitTitle = new JLabel("Habit Hari Ini");
        habitTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        habitTitle.setForeground(TEXT_DARK);

        habitListPanel = new JPanel();
        habitListPanel.setLayout(new BoxLayout(habitListPanel, BoxLayout.Y_AXIS));
        habitListPanel.setBackground(Color.WHITE);

        JScrollPane habitScroll = new JScrollPane(habitListPanel);
        habitScroll.setBorder(BorderFactory.createEmptyBorder());
        habitScroll.getViewport().setBackground(Color.WHITE);

        habitCard.add(habitTitle, BorderLayout.NORTH);
        habitCard.add(habitScroll, BorderLayout.CENTER);

        bottomPanel.add(upcomingCard);
        bottomPanel.add(habitCard);

        // === ASSEMBLE ===
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(BG_COLOR);
        topSection.add(headerPanel);
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(statsPanel);
        topSection.add(Box.createVerticalStrut(20));
        progressPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(progressPanel);
        topSection.add(Box.createVerticalStrut(20));

        add(topSection, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);
    }

    // Buat kartu statistik.
    private JPanel createStatCard(String icon, String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Left accent bar
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 5, getHeight(), 5, 5);
            }
        };
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 15)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel(label);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_MUTED);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(valueLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(descLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(Box.createHorizontalStrut(12), BorderLayout.CENTER);
        // Wrapper untuk menampung textPanel dengan benar
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(Color.WHITE);
        rightWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        rightWrapper.add(textPanel, BorderLayout.CENTER);
        card.add(rightWrapper, BorderLayout.CENTER);

        return card;
    }

    // Refresh semua data dashboard.
    public void refreshData() {
        int totalToday = taskController.countTodayTasks();
        int doneToday = taskController.countTodayDoneTasks();
        int pendingToday = taskController.countTodayPendingTasks();
        int percentage = totalToday > 0 ? (doneToday * 100 / totalToday) : 0;

        totalTaskLabel.setText(String.valueOf(totalToday));
        doneTaskLabel.setText(String.valueOf(doneToday));
        pendingTaskLabel.setText(String.valueOf(pendingToday));
        progressLabel.setText(percentage + "%");
        progressBar.setValue(percentage);
        progressBar.setString(percentage + "% selesai");

        // Upcoming tasks
        upcomingPanel.removeAll();
        List<Task> upcoming = taskController.getUpcomingTasks(5);
        if (upcoming.isEmpty()) {
            JLabel emptyLabel = new JLabel("Tidak ada task dengan deadline mendatang");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            emptyLabel.setForeground(TEXT_MUTED);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            upcomingPanel.add(emptyLabel);
        } else {
            upcomingPanel.add(Box.createVerticalStrut(10));
            for (Task task : upcoming) {
                upcomingPanel.add(createUpcomingTaskRow(task));
                upcomingPanel.add(Box.createVerticalStrut(6));
            }
        }
        upcomingPanel.revalidate();
        upcomingPanel.repaint();

        // Habit hari ini
        habitListPanel.removeAll();
        List<Habit> habitsToday = habitController.getHabitsToday();
        if (habitsToday.isEmpty()) {
            JLabel emptyLabel = new JLabel("Belum ada habit yang ditambahkan.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            emptyLabel.setForeground(TEXT_MUTED);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            habitListPanel.add(emptyLabel);
        } else {
            habitListPanel.add(Box.createVerticalStrut(10));
            for (Habit habit : habitsToday) {
                habitListPanel.add(createHabitRow(habit));
                habitListPanel.add(Box.createVerticalStrut(6));
            }
        }
        habitListPanel.revalidate();
        habitListPanel.repaint();
    }

    // Buat baris task upcoming.
    private JPanel createUpcomingTaskRow(Task task) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(248, 250, 252));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_DARK);

        // Priority badge dengan warna sesuai level
        JLabel priorityBadge = new JLabel(" " + task.getPriority() + " ");
        priorityBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        priorityBadge.setOpaque(true);
        Color badgeColor = switch (task.getPriority()) {
            case "High" -> DANGER;
            case "Medium" -> WARNING;
            default -> SUCCESS;
        };
        priorityBadge.setBackground(badgeColor);
        priorityBadge.setForeground(Color.WHITE);

        JLabel dateLabel = new JLabel(DateUtil.formatDisplayDate(task.getDueDate()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(TEXT_MUTED);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.add(priorityBadge);
        rightPanel.add(dateLabel);

        row.add(titleLabel, BorderLayout.CENTER);
        row.add(rightPanel, BorderLayout.EAST);

        return row;
    }

    // Buat baris habit untuk dashboard.
    private JPanel createHabitRow(Habit habit) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(248, 250, 252));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(habit.getName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_DARK);

        JButton toggleBtn = new JButton();
        toggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        toggleBtn.setFocusPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (habit.isCompletedToday()) {
            toggleBtn.setText("Selesai");
            toggleBtn.setBackground(new Color(220, 252, 231));
            toggleBtn.setForeground(SUCCESS);
        } else {
            toggleBtn.setText("Belum");
            toggleBtn.setBackground(new Color(254, 243, 199));
            toggleBtn.setForeground(WARNING);
        }

        toggleBtn.addActionListener(e -> {
            if (habitController.toggleHabitCompletion(habit.getId(), habit.isCompletedToday())) {
                refreshData(); // Render ulang setelah diklik
            }
        });

        row.add(titleLabel, BorderLayout.CENTER);
        row.add(toggleBtn, BorderLayout.EAST);

        return row;
    }
}
