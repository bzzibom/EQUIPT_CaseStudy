
package equipt;

import java.awt.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import database.DatabaseConnection;

public class UserManagementPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    public UserManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Manage student and administrator accounts."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        add(heading, BorderLayout.NORTH);

        String[] columns = {
            "User ID", "Full Name", "Username",
            "Student ID", "Role", "Status"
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

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel center = new JPanel(new BorderLayout(10, 15));
        center.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        JTextField searchField = new JTextField(22);
        searchField.setPreferredSize(new Dimension(230, 35));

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

        refreshButton.addActionListener(e -> loadUsers());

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

        JButton addButton = new JButton("Add User");
        JButton editButton = new JButton("Edit User");
        JButton deleteButton = new JButton("Delete User");

        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);

        addButton.addActionListener(e -> addUser());
        editButton.addActionListener(e -> editUser());
        deleteButton.addActionListener(e -> deleteUser());

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        add(buttons, BorderLayout.SOUTH);

        loadUsers();
    }

    private void styleButton(JButton button) {
        button.setBackground(MAROON);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    public void loadUsers() {

        model.setRowCount(0);

        String sql =
                "SELECT user_id, full_name, username, student_id, role "
                + "FROM users ORDER BY user_id";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                showConnectionError();
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Object studentID = rs.getObject("student_id");

                    model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        studentID == null ? "" : studentID,
                        rs.getString("role"),
                        "Active"
                    });
                }
            }

        } catch (SQLException ex) {
            showDatabaseError("Unable to load users.", ex);
        }
    }

    private void addUser() {

        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField studentIDField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"Student", "Admin"}
        );

        Object[] fields = {
            "Full Name:", nameField,
            "Username:", usernameField,
            "Student ID:", studentIDField,
            "Password:", passwordField,
            "Role:", roleBox
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add User",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String studentID = studentIDField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = roleBox.getSelectedItem().toString();

        if (name.isEmpty() || username.isEmpty()
                || studentID.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please complete all fields."
            );
            return;
        }

        String sql =
                "INSERT INTO users "
                + "(username, password, full_name, student_id, role) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                showConnectionError();
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.setString(3, name);
                stmt.setString(4, studentID);
                stmt.setString(5, role);

                int rowsInserted = stmt.executeUpdate();

                if (rowsInserted > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "User added successfully to equipt_db!"
                    );

                    loadUsers();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "No user was inserted."
                    );
                }
            }

        } catch (SQLException ex) {

            if (ex.getErrorCode() == 1062) {

                JOptionPane.showMessageDialog(
                        this,
                        "Username or Student ID already exists."
                );

            } else {

                showDatabaseError("Unable to add user.", ex);
            }
        }
    }

    private void editUser() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a user first."
            );
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int userID = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        JTextField nameField = new JTextField(
                model.getValueAt(row, 1).toString()
        );

        JTextField usernameField = new JTextField(
                model.getValueAt(row, 2).toString()
        );

        JTextField studentIDField = new JTextField(
                model.getValueAt(row, 3).toString()
        );

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"Student", "Admin"}
        );

        roleBox.setSelectedItem(
                model.getValueAt(row, 4).toString()
        );

        Object[] fields = {
            "Full Name:", nameField,
            "Username:", usernameField,
            "Student ID:", studentIDField,
            "Role:", roleBox
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Edit User",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String studentID = studentIDField.getText().trim();
        String role = roleBox.getSelectedItem().toString();

        if (name.isEmpty() || username.isEmpty()
                || studentID.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please complete all fields."
            );
            return;
        }

        String sql =
                "UPDATE users SET full_name=?, username=?, "
                + "student_id=?, role=? WHERE user_id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                showConnectionError();
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, name);
                stmt.setString(2, username);
                stmt.setString(3, studentID);
                stmt.setString(4, role);
                stmt.setInt(5, userID);

                int rowsUpdated = stmt.executeUpdate();

                if (rowsUpdated > 0) {
                    JOptionPane.showMessageDialog(
                            this, "User updated successfully!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            this, "No user record was updated."
                    );
                }

                loadUsers();
            }

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(
                        this,
                        "Username or Student ID already exists."
                );
            } else {
                showDatabaseError("Unable to update user.", ex);
            }
        }
    }

    private void deleteUser() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a user first."
            );
            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        int userID = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this user?",
                "Delete User",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM users WHERE user_id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                showConnectionError();
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, userID);

                int rowsDeleted = stmt.executeUpdate();

                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(
                            this, "User deleted successfully!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            this, "No user record was deleted."
                    );
                }

                loadUsers();
            }

        } catch (SQLException ex) {
            showDatabaseError(
                    "Unable to delete user. This account may have "
                    + "existing reservations or borrowing records.",
                    ex
            );
        }
    }

    private void showConnectionError() {

        JOptionPane.showMessageDialog(
                this,
                "Could not connect to the database.",
                "Connection Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showDatabaseError(String message, SQLException ex) {

        JOptionPane.showMessageDialog(
                this,
                message + "\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
