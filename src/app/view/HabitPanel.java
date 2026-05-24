package app.view;

import app.controller.HabitController;
import app.model.Habit;
import app.util.DateUtil;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Panel untuk mengelola Habit Tracker.
public class HabitPanel extends JPanel {
    private static final Color PRIMARY = new Color(74, 108, 247);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color DANGER = new Color(239, 68, 68);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    private final HabitController habitController;
    private JTable habitTable;
    private DefaultTableModel tableModel;
    private List<Habit> currentHabits;
    private JLabel dateLabel;

    public HabitPanel() {
        habitController = new HabitController();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Habit Tracker");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_DARK);

        String todayStr = DateUtil.getToday().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
        dateLabel = new JLabel("Kebiasaan untuk Hari Ini: " + todayStr);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        dateLabel.setForeground(TEXT_MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BG_COLOR);
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(dateLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        // ACTION BUTTONS
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionPanel.setBackground(BG_COLOR);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JButton addBtn = createSmallButton("+ Tambah Habit", PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton toggleBtn = createSmallButton("Centang / Batal", SUCCESS);
        toggleBtn.addActionListener(e -> handleToggle());

        JButton editBtn = createSmallButton("Edit Habit", new Color(100, 116, 139));
        editBtn.addActionListener(e -> showEditDialog());

        JButton deleteBtn = createSmallButton("Hapus Habit", DANGER);
        deleteBtn.addActionListener(e -> handleDelete());

        actionPanel.add(addBtn);
        actionPanel.add(toggleBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);

        // TABLE
        String[] columns = {"No", "Nama Habit", "Deskripsi", "Status Hari Ini", "7 Hari", "30 Hari"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        habitTable = new JTable(tableModel);
        habitTable.setFont(FONT_BODY);
        habitTable.setRowHeight(40);
        habitTable.setSelectionBackground(new Color(224, 231, 255));
        habitTable.setSelectionForeground(TEXT_DARK);
        habitTable.setGridColor(new Color(226, 232, 240));
        habitTable.setShowVerticalLines(false);
        habitTable.setIntercellSpacing(new Dimension(0, 1));
        habitTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        habitTable.getTableHeader().setBackground(new Color(248, 250, 252));
        habitTable.getTableHeader().setForeground(TEXT_DARK);
        habitTable.getTableHeader().setPreferredSize(new Dimension(0, 45));
        habitTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        habitTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        habitTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        habitTable.getColumnModel().getColumn(0).setMaxWidth(50);
        habitTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        habitTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        habitTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        habitTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        habitTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        habitTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        habitTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        habitTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        habitTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(habitTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(BG_COLOR);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(headerPanel);
        topPanel.add(actionPanel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        String todayStr = DateUtil.getToday().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
        dateLabel.setText("Kebiasaan untuk Hari Ini: " + todayStr);
        
        currentHabits = habitController.getHabitsToday();
        loadTable(currentHabits);
    }

    private void loadTable(List<Habit> habits) {
        tableModel.setRowCount(0);
        int no = 1;
        for (Habit habit : habits) {
            tableModel.addRow(new Object[]{
                    no++,
                    habit.getName(),
                    habit.getDescription() != null ? habit.getDescription() : "-",
                    habit.isCompletedToday() ? "Selesai" : "Belum",
                    habit.getCompletedLast7Days() + "/7",
                    habit.getCompletedLast30Days() + "/30"
            });
        }
    }

    private void showAddDialog() {
        JPanel formPanel = createHabitForm(null);
        int result = JOptionPane.showConfirmDialog(this, formPanel, "Tambah Habit Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
            JTextArea descField = (JTextArea) formPanel.getClientProperty("descField");

            String msg = habitController.addHabit(nameField.getText(), descField.getText());
            if ("SUCCESS".equals(msg)) {
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        int selectedRow = habitTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih habit yang ingin diedit!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit selected = currentHabits.get(selectedRow);
        JPanel formPanel = createHabitForm(selected);

        int result = JOptionPane.showConfirmDialog(this, formPanel, "Edit Habit",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            JTextField nameField = (JTextField) formPanel.getClientProperty("nameField");
            JTextArea descField = (JTextArea) formPanel.getClientProperty("descField");

            String msg = habitController.updateHabit(selected.getId(), nameField.getText(), descField.getText());
            if ("SUCCESS".equals(msg)) {
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDelete() {
        int selectedRow = habitTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih habit yang ingin dihapus!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit selected = currentHabits.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus habit '" + selected.getName() + "'?\nCatatan riwayat habit ini juga akan terhapus.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (habitController.deleteHabit(selected.getId())) {
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus habit!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleToggle() {
        int selectedRow = habitTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih habit untuk ditandai!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Habit selected = currentHabits.get(selectedRow);
        if (habitController.toggleHabitCompletion(selected.getId(), selected.isCompletedToday())) {
            refreshData();
            // Reselect the row for better UX
            habitTable.setRowSelectionInterval(selectedRow, selectedRow);
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status habit!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createHabitForm(Habit habit) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setPreferredSize(new Dimension(400, 200));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 13);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lbl1 = new JLabel("Nama Habit *");
        lbl1.setFont(labelFont);
        form.add(lbl1, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextField nameField = new JTextField(habit != null ? habit.getName() : "");
        nameField.setFont(inputFont);
        form.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lbl2 = new JLabel("Deskripsi");
        lbl2.setFont(labelFont);
        form.add(lbl2, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JTextArea descField = new JTextArea(habit != null ? habit.getDescription() : "", 4, 20);
        descField.setFont(inputFont);
        descField.setLineWrap(true);
        descField.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descField);
        form.add(descScroll, gbc);

        form.putClientProperty("nameField", nameField);
        form.putClientProperty("descField", descField);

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
        button.setPreferredSize(new Dimension(150, 36));
        return button;
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

            String status = value != null ? value.toString() : "";
            if (!isSelected) {
                if (status != null && status.equals("Selesai")) {
                    label.setText("Selesai");
                    label.setForeground(new Color(34, 197, 94));
                    label.setBackground(new Color(220, 252, 231));
                } else {
                    label.setText("Belum");
                    label.setForeground(new Color(245, 158, 11));
                    label.setBackground(new Color(254, 243, 199));
                }
            } else {
                if (status.equals("Selesai")) {
                    label.setText("Selesai");
                } else {
                    label.setText("Belum");
                }
            }
            label.setOpaque(true);
            return label;
        }
    }
}
