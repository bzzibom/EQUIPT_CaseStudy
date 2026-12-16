
package equipt;

import database.BorrowingDAO;
import database.BorrowingDAO.BorrowingEntry;

import java.awt.*;
import java.sql.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class BorrowingHistoryPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private final int loggedInUserId;
    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    private DefaultTableModel model;

    public BorrowingHistoryPanel(int userId) {

        this.loggedInUserId = userId;

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        // PAGE HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(
            headerPanel, BoxLayout.Y_AXIS
        ));
        headerPanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Borrowing History");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "View your previous and current equipment borrowings."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // TABLE
        String[] columns = {
            "Borrowing ID",
            "Equipment",
            "Quantity",
            "Date Borrowed",
            "Expected Return",
            "Actual Return",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable borrowingTable = new JTable(model);

        borrowingTable.setRowHeight(40);
        borrowingTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        borrowingTable.setShowGrid(true);
        borrowingTable.setGridColor(
            new Color(210, 210, 210)
        );

        borrowingTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        borrowingTable.getTableHeader().setBackground(MAROON);
        borrowingTable.getTableHeader().setForeground(Color.WHITE);
        borrowingTable.getTableHeader().setOpaque(true);

        borrowingTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(borrowingTable);
        add(scrollPane, BorderLayout.CENTER);

        // BOTTOM PANEL
        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        bottomPanel.setBackground(BACKGROUND);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> refreshHistory());

        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // LOAD DATABASE RECORDS
        refreshHistory();
    }

    public void refreshHistory() {

        model.setRowCount(0);

        List<BorrowingEntry> records =
            borrowingDAO.getRecordsByUserId(loggedInUserId);

        for (BorrowingEntry record : records) {

            model.addRow(new Object[] {
                record.getBorrowingID(),
                record.getEquipment(),
                record.getQuantity(),
                record.getBorrowDate(),
                record.getExpectedReturn(),
                record.getActualReturn() == null
                    ? "-"
                    : record.getActualReturn(),
                record.getStatus()
            });
        }
    }
}
