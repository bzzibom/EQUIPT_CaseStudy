
package equipt;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.regex.Pattern;
import database.ReservationDAO;

public class ManageRequestsPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private final ReservationDAO reservationDAO = new ReservationDAO();

    private JTable requestTable;
    private DefaultTableModel model;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;

    public ManageRequestsPanel() {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        // PAGE HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(
                headerPanel, BoxLayout.Y_AXIS
        ));
        headerPanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Manage Requests");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Review, approve, or reject student equipment requests."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // REQUEST TABLE
        String[] columns = {
            "Request ID",
            "Student ID",
            "Student Name",
            "Equipment",
            "Quantity",
            "Reservation Date",
            "Return Date",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        requestTable = new JTable(model);

        requestTable.setRowHeight(40);
        requestTable.setFont(new Font("Arial", Font.PLAIN, 12));
        requestTable.setShowGrid(true);
        requestTable.setGridColor(new Color(210, 210, 210));

        requestTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        requestTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        requestTable.getTableHeader().setBackground(MAROON);
        requestTable.getTableHeader().setForeground(Color.WHITE);
        requestTable.getTableHeader().setOpaque(true);

        // STATUS FONT COLORS
        applyStatusRenderer();

        JScrollPane scrollPane = new JScrollPane(requestTable);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        searchPanel.setBackground(BACKGROUND);

        JLabel searchLabel = new JLabel("Search Requests:");

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        sorter = new TableRowSorter<>(model);
        requestTable.setRowSorter(sorter);

        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(
                        javax.swing.RowFilter.regexFilter(
                                "(?i)" + Pattern.quote(keyword)
                        )
                );
            }
        });

        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
        });

        refreshButton.addActionListener(e -> refreshRequests());

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(refreshButton);

        // CENTER PANEL
        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(BACKGROUND);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ACTION BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(BACKGROUND);

        JButton approveButton = createButton("Approve");
        JButton rejectButton = createButton("Reject");

        approveButton.addActionListener(e -> updateStatus("Approved"));
        rejectButton.addActionListener(e -> updateStatus("Rejected"));

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // REFRESH WHEN PAGE BECOMES VISIBLE
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshRequests();
            }
        });

        refreshRequests();
    }

    // STATUS FONT COLOR RENDERER
    private void applyStatusRenderer() {

        requestTable.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                String status = value == null
                        ? ""
                        : value.toString().trim().toLowerCase();

                setFont(new Font("Arial", Font.BOLD, 12));

                if (!isSelected) {

                    switch (status) {

                        case "pending":
                            component.setForeground(
                                    new Color(220, 140, 0)
                            );
                            break;

                        case "approved":
                            component.setForeground(
                                    new Color(0, 128, 0)
                            );
                            break;

                        case "rejected":
                            component.setForeground(
                                    new Color(200, 0, 0)
                            );
                            break;

                        default:
                            component.setForeground(Color.BLACK);
                            break;
                    }

                } else {
                    component.setForeground(table.getSelectionForeground());
                }

                setHorizontalAlignment(SwingConstants.CENTER);

                return component;
            }
        });
    }

    // REFRESH REQUEST TABLE
    public void refreshRequests() {

        model.setRowCount(0);

        for (Reservation reservation
                : reservationDAO.getAllReservations()) {

            Object[] row = {
                reservation.getRequestID(),
                reservation.getStudentID(),
                reservation.getStudentName(),
                reservation.getEquipment(),
                reservation.getQuantity(),
                reservation.getReservationDate(),
                reservation.getReturnDate(),
                reservation.getStatus()
            };

            model.addRow(row);
        }

        requestTable.clearSelection();
    }

    // BUTTON DESIGN
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(MAROON);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(130, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // APPROVE / REJECT REQUEST
    private void updateStatus(String newStatus) {

        int selectedRow = requestTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a reservation request first.",
                    "No Request Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int row = requestTable.convertRowIndexToModel(selectedRow);

        String requestID = model.getValueAt(row, 0).toString();

        Reservation selectedReservation = null;

        for (Reservation reservation
                : reservationDAO.getAllReservations()) {

            if (reservation.getRequestID().equals(requestID)) {
                selectedReservation = reservation;
                break;
            }
        }

        if (selectedReservation == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Reservation request could not be found.",
                    "Request Not Found",
                    JOptionPane.ERROR_MESSAGE
            );

            refreshRequests();
            return;
        }

        if (!selectedReservation.getStatus().equals("Pending")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only pending requests can be approved or rejected.",
                    "Invalid Action",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to "
                + newStatus.toLowerCase() + " this request?",
                "Confirm Action",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            boolean updated;

            if (newStatus.equals("Approved")) {

                updated = reservationDAO.approveReservation(requestID);

            } else {

                updated = reservationDAO.updateReservationStatus(
                        requestID,
                        "Rejected"
                );
            }

            if (!updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to update request. It may no longer be pending, "
                        + "or there may be insufficient stock.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                refreshRequests();
                return;
            }

            refreshRequests();

            JOptionPane.showMessageDialog(
                    this,
                    "Request " + newStatus.toLowerCase() + " successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
