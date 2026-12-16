
package equipt;

import database.ReservationDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ReservationsPanel extends JPanel {

    private final Color MAROON = new Color(128, 0, 0);
    private final Color BACKGROUND = new Color(245, 246, 248);

    private final int loggedInUserId;
    private final ReservationDAO reservationDAO;

    private DefaultTableModel model;

    public ReservationsPanel(int userId) {

        this.loggedInUserId = userId;
        this.reservationDAO = new ReservationDAO();

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        // PAGE HEADER

        JPanel headerPanel = new JPanel();

        headerPanel.setLayout(
            new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );

        headerPanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("My Reservations");
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
            "View and monitor your equipment reservation requests."
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // RESERVATION TABLE

        String[] columns = {
            "Request ID",
            "Equipment",
            "Quantity",
            "Reservation Date",
            "Expected Return",
            "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable reservationTable = new JTable(model);

        reservationTable.setRowHeight(40);
        reservationTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        reservationTable.setShowGrid(true);
        reservationTable.setGridColor(
            new Color(210, 210, 210)
        );

        reservationTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        reservationTable.getTableHeader().setBackground(MAROON);
        reservationTable.getTableHeader().setForeground(Color.WHITE);
        reservationTable.getTableHeader().setOpaque(true);

        reservationTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(reservationTable);

        add(scrollPane, BorderLayout.CENTER);

        // BOTTOM PANEL

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.setBackground(BACKGROUND);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadReservations());

        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // LOAD RECORDS

        loadReservations();
    }

    // LOAD CURRENT STUDENT RESERVATIONS FROM DATABASE

    public void loadReservations() {

        model.setRowCount(0);

        for (Reservation reservation :
                reservationDAO.getReservationsByUserId(loggedInUserId)) {

            model.addRow(new Object[] {
                reservation.getRequestID(),
                reservation.getEquipment(),
                reservation.getQuantity(),
                reservation.getReservationDate(),
                reservation.getReturnDate(),
                reservation.getStatus()
            });
        }
    }

    // REFRESH FROM MAIN DASHBOARD

    public void refreshReservations() {
        loadReservations();
    }
}
