package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import database.DatabaseConnection;

public class ReservationDAO {
    public boolean hasDuplicateReservation(int userId, int equipmentId, String reservationDate) {

    String sql = "SELECT COUNT(*) FROM reservations "
            + "WHERE user_id = ? AND equipment_id = ? "
            + "AND reservation_date = ? "
            + "AND status IN ('Pending', 'Approved')";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, userId);
        stmt.setInt(2, equipmentId);
        stmt.setString(3, reservationDate);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return false;
}
    public boolean addReservation(int userId, int equipmentId, int quantity,
        String reservationDate, String returnDate, String purpose) {

    String requestCode = "REQ-" + UUID.randomUUID()
            .toString().substring(0, 8).toUpperCase();

    String sql = "INSERT INTO reservations "
            + "(request_code, user_id, equipment_id, quantity, "
            + "reservation_date, return_date, purpose, status) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Pending')";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, requestCode);
        stmt.setInt(2, userId);
        stmt.setInt(3, equipmentId);
        stmt.setInt(4, quantity);
        stmt.setString(5, reservationDate);
        stmt.setString(6, returnDate);
        stmt.setString(7, purpose);

        int rowsInserted = stmt.executeUpdate();

        return rowsInserted > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return false;
}
    public int getUserIdByStudentId(String studentID) {

    String sql = "SELECT user_id FROM users WHERE student_id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, studentID);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return -1;
}
    public int getEquipmentIdByName(String equipmentName) {

    String sql = "SELECT equipment_id FROM equipment WHERE equipment_name = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, equipmentName);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("equipment_id");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return -1;
}
    public java.util.List<equipt.Reservation> getAllReservations() {

    java.util.List<equipt.Reservation> reservations = new java.util.ArrayList<>();

    String sql = "SELECT r.request_code, u.student_id, u.full_name, "
            + "e.equipment_name, r.quantity, r.reservation_date, "
            + "r.return_date, r.purpose, r.status "
            + "FROM reservations r "
            + "JOIN users u ON r.user_id = u.user_id "
            + "JOIN equipment e ON r.equipment_id = e.equipment_id "
            + "ORDER BY r.reservation_id DESC";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        while (rs.next()) {

            equipt.Reservation reservation = new equipt.Reservation(
                    rs.getString("request_code"),
                    rs.getString("student_id"),
                    rs.getString("full_name"),
                    rs.getString("equipment_name"),
                    rs.getInt("quantity"),
                    rs.getString("reservation_date"),
                    rs.getString("return_date"),
                    rs.getString("purpose"),
                    rs.getString("status")
            );

            reservations.add(reservation);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return reservations;
}
    public boolean updateReservationStatus(String requestCode, String newStatus) {

    String sql = "UPDATE reservations SET status = ? WHERE request_code = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setString(1, newStatus);
        stmt.setString(2, requestCode);

        return stmt.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return false;
}
    public int getAvailableQuantity(int equipmentId) {

    String sql = "SELECT available_quantity FROM equipment WHERE equipment_id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, equipmentId);

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("available_quantity");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return -1;
}
    
public boolean approveReservation(String requestCode) {

    String reservationSQL =
        "SELECT reservation_id, equipment_id, quantity, return_date " +
        "FROM reservations WHERE request_code = ? " +
        "AND status = 'Pending' FOR UPDATE";

    String stockSQL =
        "UPDATE equipment SET available_quantity = available_quantity - ? " +
        "WHERE equipment_id = ? AND available_quantity >= ?";

    String statusSQL =
        "UPDATE reservations SET status = 'Approved' " +
        "WHERE request_code = ? AND status = 'Pending'";

    String borrowingSQL =
        "INSERT INTO borrowing_records " +
        "(borrowing_code, reservation_id, borrow_date, expected_return, status) " +
        "VALUES (?, ?, CURRENT_DATE, ?, 'Borrowed')";

    try (Connection conn = DatabaseConnection.getConnection()) {

        conn.setAutoCommit(false);

        try {

            int reservationId;
            int equipmentId;
            int quantity;
            String returnDate;

            try (PreparedStatement stmt =
                    conn.prepareStatement(reservationSQL)) {

                stmt.setString(1, requestCode);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    reservationId = rs.getInt("reservation_id");
                    equipmentId = rs.getInt("equipment_id");
                    quantity = rs.getInt("quantity");
                    returnDate = rs.getString("return_date");
                }
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(stockSQL)) {

                stmt.setInt(1, quantity);
                stmt.setInt(2, equipmentId);
                stmt.setInt(3, quantity);

                if (stmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(statusSQL)) {

                stmt.setString(1, requestCode);

                if (stmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            String borrowingCode = "BOR-" +
                UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();

            try (PreparedStatement stmt =
                    conn.prepareStatement(borrowingSQL)) {

                stmt.setString(1, borrowingCode);
                stmt.setInt(2, reservationId);
                stmt.setString(3, returnDate);

                if (stmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {

            conn.rollback();
            e.printStackTrace();
            return false;

        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
public java.util.List<equipt.Reservation> getReservationsByUserId(int userId) {

    java.util.List<equipt.Reservation> reservations =
            new java.util.ArrayList<>();

    String sql = "SELECT r.request_code, u.student_id, u.full_name, "
            + "e.equipment_name, r.quantity, r.reservation_date, "
            + "r.return_date, r.purpose, r.status "
            + "FROM reservations r "
            + "JOIN users u ON r.user_id = u.user_id "
            + "JOIN equipment e ON r.equipment_id = e.equipment_id "
            + "WHERE r.user_id = ? "
            + "ORDER BY r.reservation_id DESC";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, userId);

        try (ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                equipt.Reservation reservation = new equipt.Reservation(
                        rs.getString("request_code"),
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("equipment_name"),
                        rs.getInt("quantity"),
                        rs.getString("reservation_date"),
                        rs.getString("return_date"),
                        rs.getString("purpose"),
                        rs.getString("status")
                );

                reservations.add(reservation);
            }

        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return reservations;
}
}
