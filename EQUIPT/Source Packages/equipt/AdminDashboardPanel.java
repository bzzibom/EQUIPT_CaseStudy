
package equipt;

import database.DatabaseConnection;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);
    private final Color TEXT = new Color(45, 45, 45);

    private JLabel totalEquipmentLabel;
    private JLabel pendingLabel;
    private JLabel borrowedLabel;
    private JLabel availableLabel;

    private DefaultTableModel requestModel;
    private DefaultTableModel equipmentModel;

    public AdminDashboardPanel() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND);

        // HEADER

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BACKGROUND);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Monitor equipment reservations and borrowing activities."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        mainPanel.add(headerPanel);
        mainPanel.add(Box.createVerticalStrut(25));

        // STATISTICS CARDS

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(BACKGROUND);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalEquipmentLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        borrowedLabel = new JLabel("0");
        availableLabel = new JLabel("0");

        statsPanel.add(createStatCard(
            "Total Equipment", totalEquipmentLabel, new Color(200, 80, 80)
        ));

        statsPanel.add(createStatCard(
            "Pending Requests", pendingLabel, new Color(240, 173, 78)
        ));

        statsPanel.add(createStatCard(
            "Currently Borrowed", borrowedLabel, new Color(190, 80, 80)
        ));

        statsPanel.add(createStatCard(
            "Available Equipment", availableLabel, new Color(60, 160, 120)
        ));

        mainPanel.add(statsPanel);
        mainPanel.add(Box.createVerticalStrut(25));

        // PENDING REQUESTS TABLE

        String[] requestColumns = {
            "Request ID",
            "Student Name",
            "Equipment",
            "Quantity",
            "Date",
            "Status"
        };

        requestModel = createModel(requestColumns);

        JTable requestTable = createTable(requestModel);

        JPanel requestPanel = createTablePanel(
            "Pending Requests", requestTable
        );

        mainPanel.add(requestPanel);
        mainPanel.add(Box.createVerticalStrut(25));

        // EQUIPMENT OVERVIEW TABLE

        String[] equipmentColumns = {
            "Equipment ID",
            "Equipment Name",
            "Category",
            "Total Quantity",
            "Available Quantity",
            "Status"
        };

        equipmentModel = createModel(equipmentColumns);

        JTable equipmentTable = createTable(equipmentModel);

        JPanel equipmentPanel = createTablePanel(
            "Equipment Overview", equipmentTable
        );

        mainPanel.add(equipmentPanel);

        // SCROLL PANE

        JScrollPane mainScroll = new JScrollPane(mainPanel);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        mainScroll.setBackground(BACKGROUND);

        add(mainScroll, BorderLayout.CENTER);

        refreshDashboard();
    }

    // STATISTICS CARD

    private JPanel createStatCard(
        String label, JLabel cardValue, Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 12));

        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel cardLabel = new JLabel(label);
        cardLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        cardLabel.setForeground(Color.GRAY);

        cardValue.setFont(new Font("Arial", Font.BOLD, 26));
        cardValue.setForeground(accent);

        card.add(cardLabel, BorderLayout.NORTH);
        card.add(cardValue, BorderLayout.CENTER);

        return card;
    }

    // NON-EDITABLE TABLE MODEL

    private DefaultTableModel createModel(String[] columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // TABLE DESIGN

    private JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setShowGrid(true);
        table.setGridColor(new Color(210, 210, 210));
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        table.getTableHeader().setBackground(MAROON);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setOpaque(true);

        return table;
    }

    // TABLE PANEL

    private JPanel createTablePanel(String title, JTable table) {

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BACKGROUND);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setForeground(TEXT);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(900, 190));
        scrollPane.setBorder(
            new LineBorder(new Color(210, 210, 210))
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // REFRESH DASHBOARD

    public void refreshDashboard() {

        loadStatistics();
        loadPendingRequests();
        loadEquipmentOverview();
    }

    // LOAD STATISTICS FROM DATABASE

    private void loadStatistics() {

        String sql =
            "SELECT "
            + "(SELECT COUNT(*) FROM equipment) AS total_equipment, "
            + "(SELECT COUNT(*) FROM reservations "
            + " WHERE status = 'Pending') AS pending_requests, "
            + "(SELECT COUNT(*) FROM borrowing_records "
            + " WHERE status = 'Borrowed') AS currently_borrowed, "
            + "(SELECT COALESCE(SUM(available_quantity),0) "
            + " FROM equipment) AS available_equipment";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                totalEquipmentLabel.setText(
                    rs.getString("total_equipment")
                );

                pendingLabel.setText(
                    rs.getString("pending_requests")
                );

                borrowedLabel.setText(
                    rs.getString("currently_borrowed")
                );

                availableLabel.setText(
                    rs.getString("available_equipment")
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Unable to load admin dashboard statistics.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOAD PENDING RESERVATIONS

    private void loadPendingRequests() {

        requestModel.setRowCount(0);

        String sql =
            "SELECT r.request_code, u.full_name, e.equipment_name, "
            + "r.quantity, r.reservation_date, r.status "
            + "FROM reservations r "
            + "JOIN users u ON r.user_id = u.user_id "
            + "JOIN equipment e ON r.equipment_id = e.equipment_id "
            + "WHERE r.status = 'Pending' "
            + "ORDER BY r.reservation_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                requestModel.addRow(new Object[] {
                    rs.getString("request_code"),
                    rs.getString("full_name"),
                    rs.getString("equipment_name"),
                    rs.getInt("quantity"),
                    rs.getString("reservation_date"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // LOAD EQUIPMENT OVERVIEW

    private void loadEquipmentOverview() {

        equipmentModel.setRowCount(0);

        String sql =
            "SELECT equipment_code, equipment_name, category, "
            + "total_quantity, available_quantity, status "
            + "FROM equipment ORDER BY equipment_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                equipmentModel.addRow(new Object[] {
                    rs.getString("equipment_code"),
                    rs.getString("equipment_name"),
                    rs.getString("category"),
                    rs.getInt("total_quantity"),
                    rs.getInt("available_quantity"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
