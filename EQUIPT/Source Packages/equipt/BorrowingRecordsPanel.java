
package equipt;

import database.BorrowingDAO;
import database.BorrowingDAO.BorrowingEntry;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import java.util.regex.Pattern;

public class BorrowingRecordsPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private final BorrowingDAO borrowingDAO = new BorrowingDAO();

    private DefaultTableModel model;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    public BorrowingRecordsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Borrowing Records");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Monitor released equipment and returned items."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "Borrowing ID", "Student ID", "Student Name",
            "Equipment", "Quantity", "Borrow Date",
            "Expected Return", "Actual Return", "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // APPLY STATUS COLORS
        applyStatusColors();

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout(10, 15));
        center.setOpaque(false);

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );
        searchPanel.setOpaque(false);

        JTextField searchField = new JTextField(25);
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> {

            String keyword = searchField.getText().trim();

            if (keyword.isEmpty()) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(
                    RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(keyword)
                    )
                );
            }
        });

        clearButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
        });

        refreshButton.addActionListener(e -> refreshRecords());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(refreshButton);

        center.add(searchPanel, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        buttons.setOpaque(false);

        JButton returnButton = new JButton("Mark as Returned");
        returnButton.setBackground(MAROON);
        returnButton.setForeground(Color.WHITE);
        returnButton.setFocusPainted(false);
        returnButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        returnButton.addActionListener(e -> markAsReturned());

        buttons.add(returnButton);

        add(buttons, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentShown(ComponentEvent e) {
                refreshRecords();
            }
        });

        refreshRecords();
    }

    // STATUS FONT COLORS
    private void applyStatusColors() {

        table.getColumnModel()
            .getColumn(8)
            .setCellRenderer(new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
                ) {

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
                    setHorizontalAlignment(SwingConstants.CENTER);

                    if (!isSelected) {

                        switch (status) {

                            case "borrowed":
                                component.setForeground(
                                    new Color(0, 90, 180)
                                );
                                break;

                            case "returned":
                                component.setForeground(
                                    new Color(0, 128, 0)
                                );
                                break;

                            case "overdue":
                                component.setForeground(
                                    new Color(200, 0, 0)
                                );
                                break;

                            default:
                                component.setForeground(Color.BLACK);
                                break;
                        }

                    } else {
                        component.setForeground(
                            table.getSelectionForeground()
                        );
                    }

                    return component;
                }
            });
    }

    // REFRESH TABLE
    public void refreshRecords() {

        model.setRowCount(0);

        for (BorrowingEntry record : borrowingDAO.getAllRecords()) {

            Object[] row = {
                record.getBorrowingID(),
                record.getStudentID(),
                record.getStudentName(),
                record.getEquipment(),
                record.getQuantity(),
                record.getBorrowDate(),
                record.getExpectedReturn(),
                record.getActualReturn() == null
                    ? "-"
                    : record.getActualReturn(),
                record.getStatus()
            };

            model.addRow(row);
        }

        table.clearSelection();
    }

    // MARK AS RETURNED
    private void markAsReturned() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a borrowing record first.",
                "No Record Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String borrowingID =
            model.getValueAt(modelRow, 0).toString();

        String status =
            model.getValueAt(modelRow, 8).toString();

        if (!status.equals("Borrowed")) {

            JOptionPane.showMessageDialog(
                this,
                "Only borrowed equipment can be marked as returned.",
                "Invalid Action",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Mark this equipment as returned?",
            "Confirm Return",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean returned = borrowingDAO.returnEquipment(borrowingID);

        if (!returned) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to process the return. Please refresh and try again.",
                "Return Failed",
                JOptionPane.ERROR_MESSAGE
            );

            refreshRecords();
            return;
        }

        refreshRecords();

        JOptionPane.showMessageDialog(
            this,
            "Equipment returned successfully! Stock has been restored.",
            "Return Successful",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}
