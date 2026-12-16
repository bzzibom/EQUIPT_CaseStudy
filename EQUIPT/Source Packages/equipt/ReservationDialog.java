package equipt;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import database.ReservationDAO;

public class ReservationDialog extends JDialog {

    private final Color MAROON = new Color(128, 0, 0);
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public ReservationDialog(JFrame parent, String equipmentName, int availableQuantity,
                        String studentID, String studentName){

        super(parent, "Equipment Reservation", true);

        setSize(550, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // ==============================
        // FORM HEADER
        // ==============================

        JPanel header = new JPanel();

        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        header.setBackground(MAROON);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Request Equipment");

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Complete the details below to submit your request."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.WHITE);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // ==============================
        // FORM FIELDS
        // ==============================

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField studentIDField = new JTextField(studentID);
studentIDField.setEditable(false);

JTextField studentNameField = new JTextField(studentName);
studentNameField.setEditable(false);

        JTextField equipmentField =
            new JTextField(equipmentName);

        equipmentField.setEditable(false);

        JSpinner quantitySpinner = new JSpinner(
            new SpinnerNumberModel(
                1, 1, availableQuantity, 1
            )
        );

        JTextField reservationDateField = new JTextField();
        JTextField returnDateField = new JTextField();

        JTextArea purposeArea = new JTextArea(4, 20);

        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);

        addFormRow(
            form, gbc, 0, "Student ID:", studentIDField
        );

        addFormRow(
            form, gbc, 1, "Student Name:", studentNameField
        );

        addFormRow(
            form, gbc, 2, "Equipment:", equipmentField
        );

        addFormRow(
            form, gbc, 3, "Quantity:", quantitySpinner
        );

        addFormRow(
            form, gbc, 4,
            "Reservation Date (YYYY-MM-DD):",
            reservationDateField
        );

        addFormRow(
            form, gbc, 5,
            "Expected Return Date (YYYY-MM-DD):",
            returnDateField
        );

        addFormRow(
            form, gbc, 6,
            "Purpose of Borrowing:",
            new JScrollPane(purposeArea)
        );

        add(form, BorderLayout.CENTER);

        // ==============================
        // BUTTONS
        // ==============================

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 15)
        );

        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("Cancel");
        JButton submitButton = new JButton("Submit Request");

        submitButton.setBackground(MAROON);
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);

        cancelButton.addActionListener(e -> dispose());

        submitButton.addActionListener(e -> {

    String reservationDate = reservationDateField.getText().trim();
    String returnDate = returnDateField.getText().trim();
    String purpose = purposeArea.getText().trim();

    // CHECK REQUIRED FIELDS
    if (studentID.isEmpty() ||
        studentName.isEmpty() ||
        reservationDate.isEmpty() ||
        returnDate.isEmpty() ||
        purpose.isEmpty()) {

        JOptionPane.showMessageDialog(
            this,
            "Please complete all fields.",
            "Missing Information",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // CHECK QUANTITY
    int quantity = (Integer) quantitySpinner.getValue();

    if (quantity <= 0 || quantity > availableQuantity) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter a valid quantity. Available stock: "
                + availableQuantity,
            "Invalid Quantity",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // CHECK DATE FORMAT AND VALIDITY
    try {
        LocalDate reservation = LocalDate.parse(reservationDate);
        LocalDate expectedReturn = LocalDate.parse(returnDate);

        if (reservation.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(
                this,
                "Reservation date cannot be in the past.",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!expectedReturn.isAfter(reservation)) {
            JOptionPane.showMessageDialog(
                this,
                "Expected return date must be after the reservation date.",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

    } catch (DateTimeParseException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Please enter valid dates using YYYY-MM-DD.",
            "Invalid Date Format",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    // CHECK FOR DUPLICATE RESERVATION
int userId = reservationDAO.getUserIdByStudentId(studentID);
int equipmentId = reservationDAO.getEquipmentIdByName(equipmentName);

if (userId == -1 || equipmentId == -1) {
    JOptionPane.showMessageDialog(
        this,
        "Student or equipment was not found in the database.",
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
    return;
}

if (reservationDAO.hasDuplicateReservation(
        userId,
        equipmentId,
        reservationDate
)) {

    JOptionPane.showMessageDialog(
        this,
        "You already have an active reservation for this equipment on this date.",
        "Duplicate Reservation",
        JOptionPane.WARNING_MESSAGE
    );

    return;
}
    
    // SAVE RESERVATION
    int currentAvailable = reservationDAO.getAvailableQuantity(equipmentId);

if (currentAvailable < quantity) {
    JOptionPane.showMessageDialog(
        this,
        "Not enough available equipment. Current stock: " + currentAvailable,
        "Insufficient Stock",
        JOptionPane.WARNING_MESSAGE
    );
    return;
}

boolean saved = reservationDAO.addReservation(
    userId,
    equipmentId,
    quantity,
    reservationDate,
    returnDate,
    purpose
);

if (!saved) {
    JOptionPane.showMessageDialog(
        this,
        "Failed to submit reservation. Please try again.",
        "Database Error",
        JOptionPane.ERROR_MESSAGE
    );
    return;
}

    JOptionPane.showMessageDialog(
        this,
        "Your equipment request has been submitted!",
        "Request Submitted",
        JOptionPane.INFORMATION_MESSAGE
    );

    dispose();
});

        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // ==============================
    // FORM ROW HELPER
    // ==============================

    private void addFormRow(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String labelText,
        JComponent component
    ) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;

        JLabel label = new JLabel(labelText);

        label.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        if (component instanceof JScrollPane) {
            component.setPreferredSize(
                new Dimension(250, 90)
            );
        } else {
            component.setPreferredSize(
                new Dimension(250, 32)
            );
        }

        panel.add(component, gbc);
    }
}