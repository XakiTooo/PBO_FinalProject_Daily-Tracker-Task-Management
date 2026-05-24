package app.view;

import app.controller.AuthController;
import app.util.DateUtil;
import app.util.Session;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

// Frame utama aplikasi setelah login. Menampilkan sidebar navigasi dan content area dengan CardLayout.
public class MainFrame extends JFrame {
    private static final Color PRIMARY = new Color(74, 108, 247);
    private static final Color SIDEBAR_BG = new Color(30, 41, 59);
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    private static final Color SIDEBAR_TEXT = new Color(203, 213, 225);
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Font FONT_MENU = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font FONT_MENU_ACTIVE = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_USER = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_USER_SUB = new Font("Segoe UI", Font.PLAIN, 12);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private DashboardPanel dashboardPanel;
    private TaskPanel taskPanel;
    private HabitPanel habitPanel;
    private final List<JPanel> menuItems = new ArrayList<>();
    private int activeIndex = 0;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Daily Tracker - " + Session.getCurrentUser().getName());
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // === SIDEBAR ===
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BorderLayout());

        // User info at top
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel userIcon = new JLabel("Daily Tracker");
        userIcon.setFont(new Font("Segoe UI", Font.BOLD, 18));
        userIcon.setForeground(Color.WHITE);
        userIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userName = new JLabel(Session.getCurrentUser().getName());
        userName.setFont(FONT_USER);
        userName.setForeground(Color.WHITE);
        userName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userRole = new JLabel("@" + Session.getCurrentUser().getUsername());
        userRole.setFont(FONT_USER_SUB);
        userRole.setForeground(SIDEBAR_TEXT);
        userRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        userPanel.add(userIcon);
        userPanel.add(Box.createVerticalStrut(15));
        // Separator line
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        userPanel.add(sep);
        userPanel.add(Box.createVerticalStrut(15));
        userPanel.add(userName);
        userPanel.add(Box.createVerticalStrut(4));
        userPanel.add(userRole);

        // Menu items
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] menuLabels = {"Dashboard", "Tasks", "Habit Tracker"};
        for (int i = 0; i < menuLabels.length; i++) {
            JPanel menuItem = createMenuItem(menuLabels[i], i);
            menuItems.add(menuItem);
            menuPanel.add(menuItem);
            menuPanel.add(Box.createVerticalStrut(4));
        }

        // Logout at bottom
        JPanel logoutPanel = new JPanel();
        logoutPanel.setBackground(SIDEBAR_BG);
        logoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        logoutPanel.setLayout(new BoxLayout(logoutPanel, BoxLayout.Y_AXIS));

        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(51, 65, 85));
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep2.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutPanel.add(sep2);
        logoutPanel.add(Box.createVerticalStrut(10));

        JPanel simulateItem = createMenuItem("Simulasi +1 Hari", -2);
        logoutPanel.add(simulateItem);
        logoutPanel.add(Box.createVerticalStrut(5));

        JPanel logoutItem = createMenuItem("Logout", -1);
        logoutPanel.add(logoutItem);

        sidebar.add(userPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);

        // === CONTENT AREA ===
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_COLOR);

        dashboardPanel = new DashboardPanel();
        taskPanel = new TaskPanel();
        habitPanel = new HabitPanel();

        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(taskPanel, "tasks");
        contentPanel.add(habitPanel, "tracker");

        // Set initial active
        updateActiveMenu(0);
        cardLayout.show(contentPanel, "dashboard");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    // Buat item menu sidebar.
    private JPanel createMenuItem(String text, int index) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(SIDEBAR_BG);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        item.setPreferredSize(new Dimension(200, 44));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JLabel label = new JLabel(text);
        label.setFont(FONT_MENU);
        label.setForeground(SIDEBAR_TEXT);
        item.add(label, BorderLayout.CENTER);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (index == -1) {
                    // Logout
                    int confirm = JOptionPane.showConfirmDialog(
                            MainFrame.this,
                            "Apakah Anda yakin ingin logout?",
                            "Konfirmasi Logout",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        new AuthController().logout();
                        dispose();
                        new LoginView().setVisible(true);
                    }
                } else if (index == -2) {
                    // Simulasi hari
                    DateUtil.addSimulatedDays(1);
                    JOptionPane.showMessageDialog(MainFrame.this, 
                        "Simulasi waktu maju 1 hari!\nTanggal sekarang: " + DateUtil.getToday().toString(), 
                        "Mesin Waktu", JOptionPane.INFORMATION_MESSAGE);
                    // Refresh current view
                    if (activeIndex == 0) dashboardPanel.refreshData();
                    if (activeIndex == 1) taskPanel.refreshData();
                    if (activeIndex == 2) habitPanel.refreshData();
                } else {
                    updateActiveMenu(index);
                    switch (index) {
                        case 0:
                            dashboardPanel.refreshData();
                            cardLayout.show(contentPanel, "dashboard");
                            break;
                        case 1:
                            taskPanel.refreshData();
                            cardLayout.show(contentPanel, "tasks");
                            break;
                        case 2:
                            habitPanel.refreshData();
                            cardLayout.show(contentPanel, "tracker");
                            break;
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (index != activeIndex) {
                    item.setBackground(SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (index != activeIndex) {
                    item.setBackground(SIDEBAR_BG);
                }
            }
        });

        return item;
    }

    // Update tampilan menu yang aktif.
    private void updateActiveMenu(int index) {
        activeIndex = index;
        for (int i = 0; i < menuItems.size(); i++) {
            JPanel item = menuItems.get(i);
            if (i == index) {
                item.setBackground(PRIMARY);
                Component[] components = item.getComponents();
                if (components.length > 0 && components[0] instanceof JLabel) {
                    ((JLabel) components[0]).setForeground(Color.WHITE);
                    ((JLabel) components[0]).setFont(FONT_MENU_ACTIVE);
                }
            } else {
                item.setBackground(SIDEBAR_BG);
                Component[] components = item.getComponents();
                if (components.length > 0 && components[0] instanceof JLabel) {
                    ((JLabel) components[0]).setForeground(SIDEBAR_TEXT);
                    ((JLabel) components[0]).setFont(FONT_MENU);
                }
            }
        }
    }
}
