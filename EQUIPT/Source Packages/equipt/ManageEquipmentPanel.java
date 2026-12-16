package equipt;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;
import database.EquipmentDAO;
import java.util.List;
import java.sql.SQLException;

public class ManageEquipmentPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private JTable equipmentTable;
    private DefaultTableModel model;
    private JTextField searchField;
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    public ManageEquipmentPanel() {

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

        JLabel title = new JLabel("Manage Equipment");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "Add, update, delete, and monitor school equipment."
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

        // Load records from shared EquipmentStore
        loadEquipment();

        equipmentTable = new JTable(model);

        equipmentTable.setRowHeight(38);
        equipmentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        equipmentTable.setShowGrid(true);
        equipmentTable.setGridColor(new Color(210, 210, 210));

        equipmentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        equipmentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        equipmentTable.getTableHeader().setBackground(MAROON);
        equipmentTable.getTableHeader().setForeground(Color.WHITE);
        equipmentTable.getTableHeader().setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(equipmentTable);

        // ==============================
        // SEARCH PANEL
        // ==============================

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        searchPanel.setBackground(BACKGROUND);

        JLabel searchLabel = new JLabel("Search Equipment:");

        searchField = new JTextField(22);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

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
        
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            sorter.setRowFilter(null);
            loadEquipment();

        JOptionPane.showMessageDialog(
            this,
            "Equipment list refreshed!"
        );
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);
        searchPanel.add(refreshButton);

        // ==============================
        // CENTER PANEL
        // ==============================

        JPanel centerPanel = new JPanel(new BorderLayout(0, 15));
        centerPanel.setBackground(BACKGROUND);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ==============================
        // ACTION BUTTONS
        // ==============================

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(BACKGROUND);

        JButton addButton = createButton("Add Equipment");
        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");

        addButton.addActionListener(e -> addEquipment());
        editButton.addActionListener(e -> editEquipment());
        deleteButton.addActionListener(e -> deleteEquipment());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);
        
        addComponentListener(new java.awt.event.ComponentAdapter() {
    @Override
    public void componentShown(java.awt.event.ComponentEvent e) {
        loadEquipment();
    }
});
    }

    // ==============================
    // LOAD EQUIPMENT
    // ==============================

    private void loadEquipment() {

    model.setRowCount(0);

    for (Object[] item : equipmentDAO.getAllEquipment()) {
        model.addRow(item);
    }
}

    // ==============================
    // BUTTON DESIGN
    // ==============================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(MAROON);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(145, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==============================
    // ADD EQUIPMENT
    // ==============================

    private void addEquipment() {

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();

        JSpinner quantitySpinner = new JSpinner(
            new SpinnerNumberModel(1, 1, 10000, 1)
        );

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Equipment ID:"));
        form.add(idField);

        form.add(new JLabel("Equipment Name:"));
        form.add(nameField);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Total Quantity:"));
        form.add(quantitySpinner);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add New Equipment",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();

        int quantity = (Integer) quantitySpinner.getValue();

        if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please complete all fields.",
                "Incomplete Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Check duplicate equipment ID
        for (int i = 0; i < model.getRowCount(); i++) {

            String existingID = model.getValueAt(i, 0).toString();

            if (existingID.equalsIgnoreCase(id)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Equipment ID already exists.",
                    "Duplicate ID",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }

        // Add to shared EquipmentStore
        boolean success = equipmentDAO.addEquipment(
    id,
    name,
    category,
    quantity
);

if (success) {
    loadEquipment();

    JOptionPane.showMessageDialog(
        this,
        "Equipment successfully added!"
    );
} else {
    JOptionPane.showMessageDialog(
        this,
        "Unable to add equipment. The ID may already exist.",
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
}
    }

    // ==============================
    // EDIT EQUIPMENT
    // ==============================

    private void editEquipment() {

        int selectedRow = equipmentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select equipment to edit."
            );

            return;
        }

        int row = equipmentTable.convertRowIndexToModel(selectedRow);

        String equipmentID = model.getValueAt(row, 0).toString();

        JTextField nameField = new JTextField(
            model.getValueAt(row, 1).toString()
        );

        JTextField categoryField = new JTextField(
            model.getValueAt(row, 2).toString()
        );

        int oldTotal = Integer.parseInt(
            model.getValueAt(row, 3).toString()
        );

        int oldAvailable = Integer.parseInt(
            model.getValueAt(row, 4).toString()
        );

        JSpinner quantitySpinner = new JSpinner(
            new SpinnerNumberModel(
                oldTotal,
                oldTotal - oldAvailable,
                10000,
                1
            )
        );

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        form.add(new JLabel("Equipment Name:"));
        form.add(nameField);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Total Quantity:"));
        form.add(quantitySpinner);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Edit Equipment",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();

        int newTotal = (Integer) quantitySpinner.getValue();

        if (name.isEmpty() || category.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please complete all fields."
            );

            return;
        }

        int borrowed = oldTotal - oldAvailable;
        int newAvailable = newTotal - borrowed;

        // Find the record in EquipmentStore
        boolean success = equipmentDAO.updateEquipment(
    equipmentID,
    name,
    category,
    newTotal,
    newAvailable
);

if (success) {

    loadEquipment();

    JOptionPane.showMessageDialog(
        this,
        "Equipment successfully updated!"
    );

} else {

    JOptionPane.showMessageDialog(
        this,
        "Unable to update equipment.",
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
}

        // Refresh admin table
        loadEquipment();

        JOptionPane.showMessageDialog(
            this,
            "Equipment successfully updated!"
        );
    }

    // ==============================
    // DELETE EQUIPMENT
    // ==============================

    private void deleteEquipment() {

        int selectedRow = equipmentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select equipment to delete."
            );

            return;
        }

        int row = equipmentTable.convertRowIndexToModel(selectedRow);

        String equipmentID = model.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this equipment?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {

            // Find the record in EquipmentStore
            boolean success = equipmentDAO.deleteEquipment(equipmentID);

if (success) {

    loadEquipment();

    JOptionPane.showMessageDialog(
        this,
        "Equipment successfully deleted!"
    );

} else {

    JOptionPane.showMessageDialog(
        this,
        "Unable to delete equipment. It may be referenced by existing reservations.",
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
}
        }
    }
}