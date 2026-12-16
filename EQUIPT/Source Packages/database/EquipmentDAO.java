package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    // GET ALL EQUIPMENT
    public List<Object[]> getAllEquipment() {

        List<Object[]> equipmentList = new ArrayList<>();

        String sql = "SELECT equipment_code, equipment_name, category, "
                   + "total_quantity, available_quantity, status "
                   + "FROM equipment ORDER BY equipment_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                equipmentList.add(new Object[]{
                    result.getString("equipment_code"),
                    result.getString("equipment_name"),
                    result.getString("category"),
                    result.getInt("total_quantity"),
                    result.getInt("available_quantity"),
                    result.getString("status")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return equipmentList;
    }

    // ADD EQUIPMENT
    public boolean addEquipment(String code, String name,
                               String category, int quantity) {

        String sql = "INSERT INTO equipment "
                   + "(equipment_code, equipment_name, category, "
                   + "total_quantity, available_quantity, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, code);
            statement.setString(2, name);
            statement.setString(3, category);
            statement.setInt(4, quantity);
            statement.setInt(5, quantity);
            statement.setString(6, "Available");

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE EQUIPMENT
    public boolean updateEquipment(String code, String name,
                                  String category, int total,
                                  int available) {

        String status = available > 0 ? "Available" : "Unavailable";

        String sql = "UPDATE equipment SET equipment_name=?, "
                   + "category=?, total_quantity=?, "
                   + "available_quantity=?, status=? "
                   + "WHERE equipment_code=?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, category);
            statement.setInt(3, total);
            statement.setInt(4, available);
            statement.setString(5, status);
            statement.setString(6, code);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE EQUIPMENT
    public boolean deleteEquipment(String code) {

        String sql = "DELETE FROM equipment WHERE equipment_code=?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, code);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}