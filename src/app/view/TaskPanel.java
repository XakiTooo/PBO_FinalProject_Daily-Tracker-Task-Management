package app.view;

import app.controller.TaskController;
import app.model.Task;
import app.util.DateUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class TaskPanel extends JPanel {
    private static final Color PRIMARY = new Color(74, 108, 247);
    private static final Color PRIMARY_DARK = new Color(58, 86, 198);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private final TaskController taskController;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, dateFilterField;
    private JComboBox<String> statusFilter, priorityFilter;
    private List<Task> currentTasks;

    public TaskPanel() {
        taskController = new TaskController();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Tasks");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_DARK);

        JLabel subtitleLabel = new JLabel("Kelola semua tugas Anda");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BG_COLOR);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        searchField = new JTextField(15);
        searchField.setFont(FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        searchField.setToolTipText("Cari berdasarkan judul...");

        statusFilter = new JComboBox<>(new String[]{"All", "Pending", "In Progress", "Done"});
        statusFilter.setFont(FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(120, 34));

        priorityFilter = new JComboBox<>(new String[]{"All", "Low", "Medium", "High"});
        priorityFilter.setFont(FONT_BODY);
        priorityFilter.setPreferredSize(new Dimension(110, 34));

        dateFilterField = new JTextField(10);
        dateFilterField.setFont(FONT_BODY);
        dateFilterField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        dateFilterField.setToolTipText("Filter tanggal (yyyy-MM-dd)");

        JButton searchBtn = createSmallButton("Cari", PRIMARY);
        searchBtn.addActionListener(e -> handleSearch());

        JButton resetBtn = createSmallButton("Reset", new Color(100, 116, 139));
        resetBtn.addActionListener(e -> handleReset());

        filterPanel.add(new JLabel("Cari: "));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Status: "));
        filterPanel.add(statusFilter);
        filterPanel.add(new JLabel("Priority: "));
        filterPanel.add(priorityFilter);
        filterPanel.add(new JLabel("Tanggal: "));
        filterPanel.add(dateFilterField);
        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionPanel.setBackground(BG_COLOR);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JButton addBtn = createSmallButton("+ Tambah Task", PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton editBtn = createSmallButton("Edit", new Color(100, 116, 139));
        editBtn.addActionListener(e -> showEditDialog());

        JButton deleteBtn = createSmallButton("Hapus", DANGER);
        deleteBtn.addActionListener(e -> handleDelete());

        JButton doneBtn = createSmallButton("Tandai Selesai", SUCCESS);
        doneBtn.addActionListener(e -> handleMarkStatus("Done"));

        JButton undoneBtn = createSmallButton("Tandai Belum", WARNING);
        undoneBtn.addActionListener(e -> handleMarkStatus("Pending"));

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(doneBtn);
        actionPanel.add(undoneBtn);

        String[] columns = {"No", "Title", "Category", "Priority", "Status", "Due Date", "Created"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setFont(FONT_BODY);
        taskTable.setRowHeight(36);
        taskTable.setSelectionBackground(new Color(224, 231, 255));
        taskTable.setSelectionForeground(TEXT_DARK);
        taskTable.setGridColor(new Color(226, 232, 240));
        taskTable.setShowVerticalLines(false);
        taskTable.setIntercellSpacing(new Dimension(0, 1));
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        taskTable.getTableHeader().setBackground(new Color(248, 250, 252));
        taskTable.getTableHeader().setForeground(TEXT_DARK);
        taskTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        taskTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        taskTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        taskTable.getColumnModel().getColumn(0).setMaxWidth(50);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        taskTable.getColumnModel().getColumn(6).setPreferredWidth(130);

        taskTable.getColumnModel().getColumn(3).setCellRenderer(new PriorityCellRenderer());
        taskTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        taskTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(BG_COLOR);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(headerPanel);
        topPanel.add(filterPanel);
        topPanel.add(actionPanel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        currentTasks = taskController.getAllTasks();
        loadTable(currentTasks);
    }

    private void loadTable(List<Task> tasks) {
        tableModel.setRowCount(0);
        int no = 1;
        for (Task task : tasks) {
            tableModel.addRow(new Object[]{
                    no++,
                    task.getTitle(),
                    task.getCategory() != null ? task.getCategory() : "-",
                    task.getPriority(),
                    task.getStatus(),
                    task.getDueDate() != null ? DateUtil.formatDate(task.getDueDate()) : "-",
                    task.getCreatedAt() != null ? DateUtil.formatDateTime(task.getCreatedAt()) : "-"
            });
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        String status = (String) statusFilter.getSelectedItem();
        String priority = (String) priorityFilter.getSelectedItem();
        LocalDate dateFilter = DateUtil.parseDate(dateFilterField.getText());

        currentTasks = taskController.searchTasks(keyword, status, priority, dateFilter);
        loadTable(currentTasks);
    }

    private void handleReset() {
        searchField.setText("");
        statusFilter.setSelectedIndex(0);
        priorityFilter.setSelectedIndex(0);
        dateFilterField.setText("");
        refreshData();
    }

    private void showAddDialog() {
        JPanel formPanel = createTaskForm(null);
        int result = JOptionPane.showConfirmDialog(this, formPanel, "Tambah Task Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            JTextField titleField = (JTextField) formPanel.getClientProperty("titleField");
            JTextArea descField = (JTextArea) formPanel.getClientProperty("descField");
            JComboBox<String> categoryBox = (JComboBox<String>) formPanel.getClientProperty("categoryBox");
            JComboBox<String> priorityBox = (JComboBox<String>) formPanel.getClientProperty("priorityBox");
            JComboBox<String> statusBox = (JComboBox<String>) formPanel.getClientProperty("statusBox");
            JTextField dueDateField = (JTextField) formPanel.getClientProperty("dueDateField");

            String dateStr = dueDateField.getText();
            if (dateStr.equals("Contoh: 22/10/2026")) dateStr = "";

            String msg = taskController.addTask(
                    titleField.getText(),
                    descField.getText(),
                    (String) categoryBox.getSelectedItem(),
                    (String) priorityBox.getSelectedItem(),
                    (String) statusBox.getSelectedItem(),
                    DateUtil.parseDate(dateStr)
            );

            if ("SUCCESS".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Task berhasil ditambahkan!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task yang ingin diedit!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task selectedTask = currentTasks.get(selectedRow);
        JPanel formPanel = createTaskForm(selectedTask);

        int result = JOptionPane.showConfirmDialog(this, formPanel, "Edit Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            JTextField titleField = (JTextField) formPanel.getClientProperty("titleField");
            JTextArea descField = (JTextArea) formPanel.getClientProperty("descField");
            JComboBox<String> categoryBox = (JComboBox<String>) formPanel.getClientProperty("categoryBox");
            JComboBox<String> priorityBox = (JComboBox<String>) formPanel.getClientProperty("priorityBox");
            JComboBox<String> statusBox = (JComboBox<String>) formPanel.getClientProperty("statusBox");
            JTextField dueDateField = (JTextField) formPanel.getClientProperty("dueDateField");

            String dateStr = dueDateField.getText();
            if (dateStr.equals("Contoh: 22/10/2026")) dateStr = "";

            String msg = taskController.updateTask(
                    selectedTask.getId(),
                    titleField.getText(),
                    descField.getText(),
                    (String) categoryBox.getSelectedItem(),
                    (String) priorityBox.getSelectedItem(),
                    (String) statusBox.getSelectedItem(),
                    DateUtil.parseDate(dateStr)
            );

            if ("SUCCESS".equals(msg)) {
                JOptionPane.showMessageDialog(this, "Task berhasil diupdate!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDelete() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task yang ingin dihapus!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task selectedTask = currentTasks.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus task '" + selectedTask.getTitle() + "'?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (taskController.deleteTask(selectedTask.getId())) {
                JOptionPane.showMessageDialog(this, "Task berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus task!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleMarkStatus(String status) {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Task selectedTask = currentTasks.get(selectedRow);
        if (taskController.updateStatus(selectedTask.getId(), status)) {
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status task!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createTaskForm(Task task) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(450, 350));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lbl1 = new JLabel("Judul *");
        lbl1.setFont(labelFont);
        form.add(lbl1, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField titleField = new JTextField(task != null ? task.getTitle() : "");
        titleField.setFont(inputFont);
        form.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lbl2 = new JLabel("Deskripsi");
        lbl2.setFont(labelFont);
        form.add(lbl2, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextArea descField = new JTextArea(task != null ? task.getDescription() : "", 3, 20);
        descField.setFont(inputFont);
        descField.setLineWrap(true);
        descField.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descField);
        form.add(descScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel lbl3 = new JLabel("Kategori");
        lbl3.setFont(labelFont);
        form.add(lbl3, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        
        List<String> categories = taskController.getAllCategories();
        JComboBox<String> categoryBox = new JComboBox<>(categories.toArray(new String[0]));
        categoryBox.setFont(inputFont);
        if (task != null && task.getCategory() != null) {
            categoryBox.setSelectedItem(task.getCategory());
        }
        
        JButton addCategoryBtn = new JButton("+");
        addCategoryBtn.setToolTipText("Tambah Kategori Baru");
        addCategoryBtn.addActionListener(e -> {
            String newCat = JOptionPane.showInputDialog(form, "Nama Kategori Baru:", "Tambah Kategori", JOptionPane.PLAIN_MESSAGE);
            if (newCat != null && !newCat.trim().isEmpty()) {
                categoryBox.addItem(newCat.trim());
                categoryBox.setSelectedItem(newCat.trim());
            }
        });
        
        JPanel catPanel = new JPanel(new BorderLayout(5, 0));
        catPanel.add(categoryBox, BorderLayout.CENTER);
        catPanel.add(addCategoryBtn, BorderLayout.EAST);
        form.add(catPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel lbl4 = new JLabel("Priority *");
        lbl4.setFont(labelFont);
        form.add(lbl4, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        priorityBox.setFont(inputFont);
        if (task != null) priorityBox.setSelectedItem(task.getPriority());
        form.add(priorityBox, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        JLabel lbl5 = new JLabel("Status *");
        lbl5.setFont(labelFont);
        form.add(lbl5, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "In Progress", "Done"});
        statusBox.setFont(inputFont);
        if (task != null) statusBox.setSelectedItem(task.getStatus());
        form.add(statusBox, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        JLabel lbl6 = new JLabel("Due Date");
        lbl6.setFont(labelFont);
        form.add(lbl6, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField dueDateField = new JTextField(
                task != null && task.getDueDate() != null ? DateUtil.formatDate(task.getDueDate()) : "");
        dueDateField.setFont(inputFont);
        if (dueDateField.getText().isEmpty()) {
            dueDateField.setForeground(Color.GRAY);
            dueDateField.setText("Contoh: 22/10/2026");
        }
        dueDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (dueDateField.getText().equals("Contoh: 22/10/2026")) {
                    dueDateField.setText("");
                    dueDateField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (dueDateField.getText().isEmpty()) {
                    dueDateField.setForeground(Color.GRAY);
                    dueDateField.setText("Contoh: 22/10/2026");
                }
            }
        });
        form.add(dueDateField, gbc);

        form.putClientProperty("titleField", titleField);
        form.putClientProperty("descField", descField);
        form.putClientProperty("categoryBox", categoryBox);
        form.putClientProperty("priorityBox", priorityBox);
        form.putClientProperty("statusBox", statusBox);
        form.putClientProperty("dueDateField", dueDateField);

        return form;
    }

    private JButton createSmallButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 34));
        return button;
    }

    private static class PriorityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

            if (!isSelected) {
                String priority = value != null ? value.toString() : "";
                switch (priority) {
                    case "High" -> {
                        label.setForeground(new Color(239, 68, 68));
                        label.setBackground(new Color(254, 226, 226));
                    }
                    case "Medium" -> {
                        label.setForeground(new Color(245, 158, 11));
                        label.setBackground(new Color(254, 243, 199));
                    }
                    case "Low" -> {
                        label.setForeground(new Color(34, 197, 94));
                        label.setBackground(new Color(220, 252, 231));
                    }
                    default -> {
                        label.setForeground(TEXT_DARK);
                        label.setBackground(Color.WHITE);
                    }
                }
            }
            label.setOpaque(true);
            return label;
        }
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

            if (!isSelected) {
                String status = value != null ? value.toString() : "";
                switch (status) {
                    case "Done" -> {
                        label.setForeground(new Color(34, 197, 94));
                        label.setBackground(new Color(220, 252, 231));
                    }
                    case "In Progress" -> {
                        label.setForeground(new Color(74, 108, 247));
                        label.setBackground(new Color(224, 231, 255));
                    }
                    case "Pending" -> {
                        label.setForeground(new Color(245, 158, 11));
                        label.setBackground(new Color(254, 243, 199));
                    }
                    default -> {
                        label.setForeground(new Color(30, 41, 59));
                        label.setBackground(Color.WHITE);
                    }
                }
            }
            label.setOpaque(true);
            return label;
        }
    }
}
