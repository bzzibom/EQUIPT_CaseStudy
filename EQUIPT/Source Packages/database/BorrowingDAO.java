
package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowingDAO {

    public static class BorrowingEntry {

        private String borrowingID;
        private String studentID;
        private String studentName;
        private String equipment;
        private int quantity;
        private String borrowDate;
        private String expectedReturn;
        private String actualReturn;
        private String status;

        public BorrowingEntry(
                String borrowingID,
                String studentID,
                String studentName,
                String equipment,
                int quantity,
                String borrowDate,
                String expectedReturn,
                String actualReturn,
                String status) {

            this.borrowingID = borrowingID;
            this.studentID = studentID;
            this.studentName = studentName;
            this.equipment = equipment;
            this.quantity = quantity;
            this.borrowDate = borrowDate;
            this.expectedReturn = expectedReturn;
            this.actualReturn = actualReturn;
            this.status = status;
        }

        public String getBorrowingID() { return borrowingID; }
        public String getStudentID() { return studentID; }
        public String getStudentName() { return studentName; }
        public String getEquipment() { return equipment; }
        public int getQuantity() { return quantity; }
        public String getBorrowDate() { return borrowDate; }
        public String getExpectedReturn() { return expectedReturn; }
        public String getActualReturn() { return actualReturn; }
        public String getStatus() { return status; }
    }

    public List<BorrowingEntry> getAllRecords() {

        List<BorrowingEntry> records = new ArrayList<>();

        String sql =
            "SELECT b.borrowing_code, u.student_id, u.full_name, " +
            "e.equipment_name, r.quantity, b.borrow_date, " +
            "b.expected_return, b.actual_return, b.status " +
            "FROM borrowing_records b " +
            "JOIN reservations r ON b.reservation_id = r.reservation_id " +
            "JOIN users u ON r.user_id = u.user_id " +
            "JOIN equipment e ON r.equipment_id = e.equipment_id " +
            "ORDER BY b.borrowing_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                records.add(new BorrowingEntry(
                    rs.getString("borrowing_code"),
                    rs.getString("student_id"),
                    rs.getString("full_name"),
                    rs.getString("equipment_name"),
                    rs.getInt("quantity"),
                    rs.getString("borrow_date"),
                    rs.getString("expected_return"),
                    rs.getString("actual_return"),
                    rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    public boolean returnEquipment(String borrowingCode) {

        String selectSQL =
            "SELECT r.equipment_id, r.quantity " +
            "FROM borrowing_records b " +
            "JOIN reservations r ON b.reservation_id = r.reservation_id " +
            "WHERE b.borrowing_code = ? AND b.status = 'Borrowed' " +
            "FOR UPDATE";

        String updateBorrowingSQL =
            "UPDATE borrowing_records " +
            "SET actual_return = CURRENT_DATE, status = 'Returned' " +
            "WHERE borrowing_code = ? AND status = 'Borrowed'";

        String updateEquipmentSQL =
            "UPDATE equipment " +
            "SET available_quantity = available_quantity + ? " +
            "WHERE equipment_id = ? " +
            "AND available_quantity + ? <= total_quantity";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int equipmentId;
                int quantity;

                try (PreparedStatement stmt =
                        conn.prepareStatement(selectSQL)) {

                    stmt.setString(1, borrowingCode);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        equipmentId = rs.getInt("equipment_id");
                        quantity = rs.getInt("quantity");
                    }
                }

                try (PreparedStatement stmt =
                        conn.prepareStatement(updateEquipmentSQL)) {

                    stmt.setInt(1, quantity);
                    stmt.setInt(2, equipmentId);
                    stmt.setInt(3, quantity);

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement stmt =
                        conn.prepareStatement(updateBorrowingSQL)) {

                    stmt.setString(1, borrowingCode);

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
    public List<BorrowingEntry> getRecordsByUserId(int userId) {

    List<BorrowingEntry> records = new ArrayList<>();

    String sql = """
        SELECT
            b.borrowing_code,
            u.student_id,
            u.full_name,
            e.equipment_name,
            r.quantity,
            b.borrow_date,
            b.expected_return,
            b.actual_return,
            b.status
        FROM borrowing_records b
        JOIN reservations r ON b.reservation_id = r.reservation_id
        JOIN users u ON r.user_id = u.user_id
        JOIN equipment e ON r.equipment_id = e.equipment_id
        WHERE r.user_id = ?
        ORDER BY b.borrowing_id DESC
        """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

        stmt.setInt(1, userId);

        try (ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                BorrowingEntry entry = new BorrowingEntry(
                    rs.getString("borrowing_code"),
                    rs.getString("student_id"),
                    rs.getString("full_name"),
                    rs.getString("equipment_name"),
                    rs.getInt("quantity"),
                    rs.getString("borrow_date"),
                    rs.getString("expected_return"),
                    rs.getString("actual_return"),
                    rs.getString("status")
                );

                records.add(entry);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return records;
}
}
