
package equipt;

import database.DatabaseConnection;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private int loggedInUserId;

    private JLabel availableLabel;
    private JLabel pendingLabel;
    private JLabel borrowedLabel;
    private JLabel completedLabel;

    private DefaultTableModel equipmentModel;

    public DashboardPanel(int userId) {

        loggedInUserId = userId;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BACKGROUND);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Welcome to your EQUIPT student dashboard."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(5));
        add(subtitle);
        add(Box.createVerticalStrut(25));

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(BACKGROUND);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        availableLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        borrowedLabel = new JLabel("0");
        completedLabel = new JLabel("0");

        cards.add(createStatCard("Available Equipment", availableLabel));
        cards.add(createStatCard("Pending Requests", pendingLabel));
        cards.add(createStatCard("Currently Borrowed", borrowedLabel));
        cards.add(createStatCard("Completed Requests", completedLabel));

        add(cards);
        add(Box.createVerticalStrut(30));

        JLabel equipmentTitle = new JLabel("Available Equipment");
        equipmentTitle.setFont(new Font("Arial", Font.BOLD, 20));
        equipmentTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(equipmentTitle);
        add(Box.createVerticalStrut(12));

        String[] columns = {
            "Equipment ID",
            "Equipment Name",
            "Category",
            "Quantity",
            "Status"
        };

        equipmentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(equipmentModel);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(MAROON);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(1100, 300));
        scrollPane.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 300)
        );

        add(scrollPane);

        refreshDashboard();
    }

    private JPanel createStatCard(String label, JLabel number) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel name = new JLabel(label);
        name.setFont(new Font("Arial", Font.PLAIN, 13));
        name.setForeground(Color.GRAY);

        number.setFont(new Font("Arial", Font.BOLD, 26));
        number.setForeground(MAROON);

        card.add(name, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);

        return card;
    }

    public void refreshDashboard() {

        loadStatistics();
        loadEquipment();
    }

    private void loadStatistics() {

        String availableSQL =
            "SELECT COALESCE(SUM(available_quantity),0) FROM equipment";

        String pendingSQL =
            "SELECT COUNT(*) FROM reservations "
            + "WHERE user_id = ? AND status = 'Pending'";

        String borrowedSQL =
            "SELECT COUNT(*) FROM borrowing_records b "
            + "JOIN reservations r ON b.reservation_id = r.reservation_id "
            + "WHERE r.user_id = ? AND b.status = 'Borrowed'";

        String completedSQL =
            "SELECT COUNT(*) FROM borrowing_records b "
            + "JOIN reservations r ON b.reservation_id = r.reservation_id "
            + "WHERE r.user_id = ? AND b.status = 'Returned'";

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement stmt =
                    conn.prepareStatement(availableSQL);
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    availableLabel.setText(rs.getString(1));
                }
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(pendingSQL)) {

                stmt.setInt(1, loggedInUserId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        pendingLabel.setText(rs.getString(1));
                    }
                }
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(borrowedSQL)) {

                stmt.setInt(1, loggedInUserId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        borrowedLabel.setText(rs.getString(1));
                    }
                }
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(completedSQL)) {

                stmt.setInt(1, loggedInUserId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        completedLabel.setText(rs.getString(1));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Unable to load dashboard statistics.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadEquipment() {

        equipmentModel.setRowCount(0);

        String sql =
            "SELECT equipment_code, equipment_name, category, "
            + "available_quantity, status "
            + "FROM equipment ORDER BY equipment_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                equipmentModel.addRow(new Object[] {
                    rs.getString("equipment_code"),
                    rs.getString("equipment_name"),
                    rs.getString("category"),
                    rs.getInt("available_quantity"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
