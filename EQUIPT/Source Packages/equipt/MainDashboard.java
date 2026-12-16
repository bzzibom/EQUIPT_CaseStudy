
package equipt;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class MainDashboard extends JFrame {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color DARK_MAROON = new Color(100, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private EquipmentPanel equipmentPanel;
    private BorrowingHistoryPanel borrowingHistoryPanel;
    private ReservationsPanel reservationsPanel;
    private DashboardPanel dashboardPanel;

    private int loggedInUserId;
    private String loggedInStudentID;
    private String loggedInStudentName;

    public MainDashboard(int userId, String studentID, String studentName) {

        loggedInUserId = userId;
        loggedInStudentID = studentID;
        loggedInStudentName = studentName;

        setTitle("EQUIPT - Equipment Reservation, Borrowing, and Tracking System");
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

        JLabel logo = new JLabel("EQUIPT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 24));

        header.add(logo, BorderLayout.WEST);

        JLabel user = new JLabel("Student Account");
        user.setForeground(Color.WHITE);
        user.setFont(new Font("Arial", Font.BOLD, 13));

        header.add(user, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ==============================
        // SIDEBAR
        // ==============================

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(230, 830));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        addNavigationButton(sidebar, "\u2302", "Dashboard", "DASHBOARD");
        addNavigationButton(sidebar, "\u25A3", "Equipment", "EQUIPMENT");
        addNavigationButton(sidebar, "\u2637", "Reservations", "RESERVATIONS");
        addNavigationButton(sidebar, "\u21BB", "Borrowing History", "HISTORY");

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
                logout.setBackground(DARK_MAROON);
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

        dashboardPanel = new DashboardPanel(loggedInUserId);

        equipmentPanel = new EquipmentPanel(this::openReservationForm);

        reservationsPanel = new ReservationsPanel(loggedInUserId);

        borrowingHistoryPanel = new BorrowingHistoryPanel(loggedInUserId);

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(equipmentPanel, "EQUIPMENT");
        contentPanel.add(reservationsPanel, "RESERVATIONS");
        contentPanel.add(borrowingHistoryPanel, "HISTORY");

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

            // Refresh panels when navigating
            equipmentPanel.refreshEquipment();
            borrowingHistoryPanel.refreshHistory();
            reservationsPanel.refreshReservations();
            dashboardPanel.refreshDashboard();

            cardLayout.show(contentPanel, page);
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    // ==============================
    // OPEN RESERVATION FORM
    // ==============================

    private void openReservationForm(
        String equipmentName, int availableQuantity
    ) {

        ReservationDialog dialog = new ReservationDialog(
            this,
            equipmentName,
            availableQuantity,
            loggedInStudentID,
            loggedInStudentName
        );

        dialog.setVisible(true);
    }

    // ==============================
    // MAIN METHOD
    // ==============================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new equiptLOGIN().setVisible(true);
        });
    }
}
