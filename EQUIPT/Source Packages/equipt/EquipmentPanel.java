
package equipt;

import java.awt.*;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import database.EquipmentDAO;

public class EquipmentPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private DefaultTableModel model;
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    public EquipmentPanel(
        BiConsumer<String, Integer> reservationOpener
    ) {

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        // ==============================
        // PAGE HEADER
        // ==============================

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(new BoxLayout(
            headerPanel, BoxLayout.Y_AXIS
        ));

        headerPanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Equipment");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "View and search available school equipment."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // ==============================
        // EQUIPMENT TABLE
        // ==============================

        String[] columns = {
            "Equipment ID",
            "Equipment Name",
            "Category",
            "Total Quantity",
            "Available Quantity",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Load equipment from database
        refreshEquipment();

        JTable equipmentTable = new JTable(model);

        equipmentTable.setRowHeight(40);
        equipmentTable.setShowGrid(true);
        equipmentTable.setGridColor(new Color(210, 210, 210));
        equipmentTable.setIntercellSpacing(new Dimension(1, 1));
        equipmentTable.setFillsViewportHeight(false);
        equipmentTable.setFont(new Font("Arial", Font.PLAIN, 13));

        equipmentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        equipmentTable.getTableHeader().setBackground(MAROON);
        equipmentTable.getTableHeader().setForeground(Color.WHITE);
        equipmentTable.getTableHeader().setOpaque(true);

        equipmentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // ==============================
        // STATUS COLOR RENDERER
        // ==============================

        DefaultTableCellRenderer statusRenderer =
            new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
            ) {

                super.getTableCellRendererComponent(
                    table,
                    value,
                    isSelected,
                    hasFocus,
                    row,
                    column
                );

                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("Arial", Font.BOLD, 13));

                if (isSelected) {

                    setForeground(table.getSelectionForeground());
                    setBackground(table.getSelectionBackground());

                } else {

                    setBackground(Color.WHITE);

                    if (value != null) {

                        String status = value.toString()
                                             .trim()
                                             .toLowerCase();

                        switch (status) {

                            case "available":
                                setForeground(new Color(0, 128, 0));
                                break;

                            case "low stock":
                                setForeground(new Color(220, 140, 0));
                                break;

                            case "unavailable":
                            case "out of stock":
                                setForeground(new Color(200, 0, 0));
                                break;

                            default:
                                setForeground(Color.BLACK);
                                break;
                        }

                    } else {
                        setForeground(Color.BLACK);
                    }
                }

                return this;
            }
        };

        equipmentTable.getColumnModel()
            .getColumn(5)
            .setCellRenderer(statusRenderer);

        JScrollPane scrollPane = new JScrollPane(equipmentTable);

        // ==============================
        // SEARCH PANEL
        // ==============================

        JPanel searchPanel = new JPanel(new FlowLayout(
            FlowLayout.LEFT, 10, 10
        ));

        searchPanel.setBackground(BACKGROUND);

        JLabel searchLabel = new JLabel("Search Equipment:");

        JTextField searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

        equipmentTable.setRowSorter(sorter);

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

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        // ==============================
        // CENTER CONTENT
        // ==============================

        JPanel centerPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        centerPanel.setBackground(BACKGROUND);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ==============================
        // REQUEST EQUIPMENT BUTTON
        // ==============================

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.setBackground(BACKGROUND);

        JButton requestButton = new JButton("Request Equipment");

        requestButton.setFont(new Font("Arial", Font.BOLD, 14));
        requestButton.setForeground(Color.WHITE);
        requestButton.setBackground(MAROON);
        requestButton.setFocusPainted(false);
        requestButton.setBorderPainted(false);
        requestButton.setPreferredSize(new Dimension(190, 42));
        requestButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        requestButton.addActionListener(e -> {

            int selectedRow = equipmentTable.getSelectedRow();

            if (selectedRow == -1) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please select an equipment first.",
                    "No Equipment Selected",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int modelRow = equipmentTable.convertRowIndexToModel(
                selectedRow
            );

            String equipmentName = model.getValueAt(
                modelRow, 1
            ).toString();

            String status = model.getValueAt(
                modelRow, 5
            ).toString();

            if (!status.equalsIgnoreCase("Available")) {

                JOptionPane.showMessageDialog(
                    this,
                    "This equipment is currently unavailable.",
                    "Unavailable Equipment",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            int availableQuantity = Integer.parseInt(
                model.getValueAt(modelRow, 4).toString()
            );

            reservationOpener.accept(
                equipmentName, availableQuantity
            );

        });

        bottomPanel.add(requestButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // ==============================
        // AUTOMATIC REFRESH
        // ==============================

        addComponentListener(
            new java.awt.event.ComponentAdapter() {

            @Override
            public void componentShown(
                java.awt.event.ComponentEvent e
            ) {
                refreshEquipment();
            }
        });
    }

    // ==============================
    // REFRESH EQUIPMENT
    // ==============================

    public void refreshEquipment() {

        model.setRowCount(0);

        for (Object[] item : equipmentDAO.getAllEquipment()) {
            model.addRow(item);
        }
    }
}
