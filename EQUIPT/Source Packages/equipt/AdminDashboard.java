
package equipt;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class AdminDashboard extends JFrame {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private AdminDashboardPanel adminDashboardPanel;
    private UserManagementPanel userManagementPanel;

    private CardLayout cardLayout;
    private JPanel contentPanel;

    public AdminDashboard() {

        setTitle("EQUIPT - Admin Dashboard");
        setSize(1440, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ==============================
        // HEADER
        // ==============================

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MAROON);
        header.setPreferredSize(new Dimension(1440, 70));
        header.setBorder(new EmptyBorder(10, 25, 10, 25));

        JLabel logo = new JLabel(
            "<html><b>EQUIPT</b><br>" +
            "<font size='2'>Equipment Reservation, Borrowing, and Tracking System</font></html>"
        );

        logo.setForeground(Color.WHITE);
        header.add(logo, BorderLayout.WEST);

        JLabel user = new JLabel("Admin User");
        user.setForeground(Color.WHITE);
        user.setFont(new Font("Arial", Font.BOLD, 13));

        header.add(user, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ==============================
        // SIDEBAR
        // ==============================

        JPanel sidebar = new JPanel();

        sidebar.setLayout(new BoxLayout(
            sidebar, BoxLayout.Y_AXIS
        ));

        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(230, 830));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        addNavigationButton(sidebar, "\u2302", "Dashboard", "DASHBOARD");
        addNavigationButton(sidebar, "\u25A3", "Manage Equipment", "EQUIPMENT");
        addNavigationButton(sidebar, "\u2637", "Manage Requests", "REQUESTS");
        addNavigationButton(sidebar, "\u21BB", "Borrowing Records", "BORROWING");
        addNavigationButton(sidebar, "\u2659", "User Management", "USERS");

        sidebar.add(Box.createVerticalGlue());

        // ==============================
        // LOGOUT BUTTON
        // ==============================

        JButton logout = new JButton("Logout");

        logout.setFont(new Font("Arial", Font.BOLD, 14));
        logout.setForeground(Color.WHITE);
        logout.setBackground(MAROON);
        logout.setMaximumSize(new Dimension(200, 42));
        logout.setPreferredSize(new Dimension(200, 42));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setHorizontalAlignment(SwingConstants.CENTER);
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(10, 15, 10, 10));
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.setOpaque(true);

        logout.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                logout.setBackground(new Color(100, 0, 0));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                logout.setBackground(MAROON);
            }
        });

        logout.addActionListener(e -> {
            dispose();
            new equiptLOGIN().setVisible(true);
        });

        sidebar.add(logout);

        add(sidebar, BorderLayout.WEST);

        // ==============================
        // CONTENT AREA
        // ==============================

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);
        contentPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Dashboard
        adminDashboardPanel = new AdminDashboardPanel();

        contentPanel.add(
            adminDashboardPanel,
            "DASHBOARD"
        );

        // Manage Equipment
        contentPanel.add(
            new ManageEquipmentPanel(),
            "EQUIPMENT"
        );

        // Manage Requests
        contentPanel.add(
            new ManageRequestsPanel(),
            "REQUESTS"
        );

        // Borrowing Records
        contentPanel.add(
            new BorrowingRecordsPanel(),
            "BORROWING"
        );

        // User Management
        userManagementPanel = new UserManagementPanel();

        contentPanel.add(
            userManagementPanel,
            "USERS"
        );

        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "DASHBOARD");
    }

    // ==============================
    // NAVIGATION BUTTON
    // ==============================

    private void addNavigationButton(
        JPanel sidebar, String icon, String title, String page
    ) {

        JButton button = new JButton(icon + "   " + title);

        button.setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
        button.setForeground(new Color(50, 50, 50));
        button.setBackground(new Color(235, 242, 250));

        button.setMaximumSize(new Dimension(200, 42));
        button.setPreferredSize(new Dimension(200, 42));

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setContentAreaFilled(true);
        button.setOpaque(true);

        button.setBorder(new CompoundBorder(
            new LineBorder(new Color(180, 195, 210)),
            new EmptyBorder(8, 15, 8, 10)
        ));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {

            cardLayout.show(contentPanel, page);

            // Refresh dashboard data
            if (page.equals("DASHBOARD")) {
                adminDashboardPanel.refreshDashboard();
            }

            // Refresh user records from database
            if (page.equals("USERS")) {
                userManagementPanel.loadUsers();
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    // ==============================
    // MAIN METHOD
    // ==============================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AdminDashboard().setVisible(true);
        });
    }
}
