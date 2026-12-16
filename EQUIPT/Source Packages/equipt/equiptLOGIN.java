
package equipt;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.sql.*;
import database.DatabaseConnection;

public class equiptLOGIN extends JFrame {

    // EQUIPT colors
    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);
    private final Color DARK_TEXT = new Color(37, 37, 37);
    private final Color GRAY_TEXT = new Color(102, 102, 102);

    // Screen management
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel loginTitle;

    // Selected account type
    private String selectedRole = "";

    public equiptLOGIN() {

        setTitle("EQUIPT - Equipment Reservation, Borrowing, and Tracking System");
        setSize(1440, 1024);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create screens
        mainPanel.add(createClassificationScreen(), "CLASSIFICATION");
        mainPanel.add(createLoginScreen(), "LOGIN");

        add(mainPanel);

        // Display first screen
        cardLayout.show(mainPanel, "CLASSIFICATION");
    }

    // =====================================
    // HEADER
    // =====================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(MAROON);
        header.setPreferredSize(new Dimension(1440, 90));
        header.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel logo = new JLabel(
            "<html><b style='font-size:22px;'>EQUIPT</b><br>" +
            "<span style='font-size:12px;'>" +
            "Equipment Reservation, Borrowing, and Tracking System" +
            "</span></html>"
        );

        logo.setForeground(Color.WHITE);

        header.add(logo, BorderLayout.WEST);

        return header;
    }

    // =====================================
    // SCREEN 1: USER CLASSIFICATION
    // =====================================

    private JPanel createClassificationScreen() {

        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BACKGROUND);

        screen.add(createHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BACKGROUND);

        JPanel loginCard = new JPanel();

        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(Color.WHITE);

        loginCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 210, 210), 1),
            new EmptyBorder(35, 45, 35, 45)
        ));

        loginCard.setPreferredSize(new Dimension(420, 460));

        // Welcome heading
        JLabel welcome = new JLabel("Welcome Back!");

        welcome.setFont(new Font("Arial", Font.BOLD, 24));
        welcome.setForeground(DARK_TEXT);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel subtitle = new JLabel("Sign in to your EQUIPT account");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(GRAY_TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // User classification question
        JLabel question = new JLabel("Are you a?");

        question.setFont(new Font("Arial", Font.PLAIN, 15));
        question.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Student button
        JButton studentButton = createButton("Student");

        studentButton.addActionListener(e -> {

            selectedRole = "Student";

            cardLayout.show(mainPanel, "LOGIN");

            loginTitle.setText("Student Login");

        });

        // Admin button
        JButton adminButton = createButton("Admin");

        adminButton.addActionListener(e -> {

            selectedRole = "Admin";

            cardLayout.show(mainPanel, "LOGIN");

            loginTitle.setText("Admin Login");

        });

        // Add components to login card
        loginCard.add(welcome);
        loginCard.add(Box.createVerticalStrut(10));

        loginCard.add(subtitle);
        loginCard.add(Box.createVerticalStrut(45));

        loginCard.add(question);
        loginCard.add(Box.createVerticalStrut(15));

        loginCard.add(studentButton);
        loginCard.add(Box.createVerticalStrut(15));

        JLabel orLabel = new JLabel("or");
        orLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginCard.add(orLabel);
        loginCard.add(Box.createVerticalStrut(15));

        loginCard.add(adminButton);

        center.add(loginCard);

        screen.add(center, BorderLayout.CENTER);

        return screen;
    }

    // =====================================
    // SCREEN 2: LOGIN
    // =====================================

    private JPanel createLoginScreen() {

        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BACKGROUND);

        screen.add(createHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BACKGROUND);

        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(Color.WHITE);

        loginCard.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 210, 210), 1),
            new EmptyBorder(35, 40, 35, 40)
        ));

        loginCard.setPreferredSize(new Dimension(500, 520));

        // Login heading
        loginTitle = new JLabel("Student Login");
        loginTitle.setFont(new Font("Arial", Font.BOLD, 24));
        loginTitle.setForeground(DARK_TEXT);
        loginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel subtitle = new JLabel(
            "Sign in to your EQUIPT account"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(GRAY_TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(400, 200));

        // Username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameLabel.setMaximumSize(new Dimension(400, 20));

        usernameField = new JTextField();
        styleTextField(usernameField);

        // Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordLabel.setMaximumSize(new Dimension(400, 20));

        passwordField = new JPasswordField();
        styleTextField(passwordField);

        // Add username components
        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(usernameField);

        formPanel.add(Box.createVerticalStrut(20));

        // Add password components
        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(passwordField);

        // Sign In button
        JButton signInButton = createButton("Sign In");
        signInButton.addActionListener(e -> login());

        // Back button
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.PLAIN, 13));
        backButton.setFocusPainted(false);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        backButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
            cardLayout.show(mainPanel, "CLASSIFICATION");
        });

        // Footer
        JLabel footer = new JLabel(
            "For bona fide PUP students and school staff"
        );

        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(GRAY_TEXT);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Arrange login card
        loginCard.add(loginTitle);
        loginCard.add(Box.createVerticalStrut(10));
        loginCard.add(subtitle);
        loginCard.add(Box.createVerticalStrut(40));

        loginCard.add(formPanel);

        loginCard.add(Box.createVerticalStrut(30));
        loginCard.add(signInButton);

        loginCard.add(Box.createVerticalStrut(15));
        loginCard.add(backButton);

        loginCard.add(Box.createVerticalStrut(20));
        loginCard.add(footer);

        center.add(loginCard);

        screen.add(center, BorderLayout.CENTER);

        return screen;
    }

    // =====================================
    // BUTTON DESIGN
    // =====================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(MAROON);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(220, 42));
        button.setMaximumSize(new Dimension(220, 42));

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        return button;
    }

    // =====================================
    // TEXT FIELD DESIGN
    // =====================================

    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setPreferredSize(new Dimension(400, 42));
        field.setMinimumSize(new Dimension(400, 42));
        field.setMaximumSize(new Dimension(400, 42));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 210, 210)),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    // =====================================
    // TOAST NOTIFICATION
    // =====================================

    

private void showWelcomeToast(Window owner, String fullName) {

    JWindow toast = new JWindow(owner);

    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);

    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(MAROON, 2),
        new EmptyBorder(15, 25, 15, 25)
    ));

    JLabel message = new JLabel("Welcome back, " + fullName + "!");
    message.setFont(new Font("Arial", Font.BOLD, 15));
    message.setForeground(MAROON);
    message.setHorizontalAlignment(SwingConstants.CENTER);

    panel.add(message, BorderLayout.CENTER);

    toast.add(panel);
    toast.pack();

    // Center horizontally relative to dashboard
    int x = owner.getX() + (owner.getWidth() - toast.getWidth()) / 2;
    int y = owner.getY() + 90;

    toast.setLocation(x, y);
    toast.setVisible(true);

    // Automatically disappear after 3.2 seconds
    Timer timer = new Timer(3200, e -> toast.dispose());
    timer.setRepeats(false);
    timer.start();
}


    // =====================================
    // LOGIN VALIDATION
    // =====================================

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter your username and password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to connect to the database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, username);
                statement.setString(2, password);
                statement.setString(3, selectedRole);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        int userId = result.getInt("user_id");
                        String fullName = result.getString("full_name");
                        String studentID = result.getString("student_id");

                        // STUDENT LOGIN
                        if (selectedRole.equals("Student")) {

                            MainDashboard dashboard =
                                new MainDashboard(userId, studentID, fullName);

                            dashboard.setVisible(true);

                            showWelcomeToast(dashboard, fullName);

                        // ADMIN LOGIN
                        } else if (selectedRole.equals("Admin")) {

                            AdminDashboard dashboard =
                                new AdminDashboard();

                            dashboard.setVisible(true);

                            showWelcomeToast(dashboard, fullName);
                        }

                        // Close login window
                        dispose();

                    } else {

                        JOptionPane.showMessageDialog(
                            this,
                            "Invalid username or password.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage(),
                "Login Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    // =====================================
    // MAIN METHOD
    // =====================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new equiptLOGIN().setVisible(true);
        });
    }
}
