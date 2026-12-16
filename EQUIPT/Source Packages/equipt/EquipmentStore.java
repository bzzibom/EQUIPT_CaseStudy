
package equipt;

import java.util.ArrayList;
import java.util.List;

public class EquipmentStore {

    private static final List<Object[]> equipmentList =
        new ArrayList<>();

    static {

        equipmentList.add(new Object[]{
            "EQ-001", "Laptop", "Computer", 10, 8, "Available"
        });

        equipmentList.add(new Object[]{
            "EQ-002", "Projector", "Presentation", 5, 5, "Available"
        });

        equipmentList.add(new Object[]{
            "EQ-003", "HDMI Cable", "Accessories", 20, 15, "Available"
        });

        equipmentList.add(new Object[]{
            "EQ-004", "Keyboard", "Accessories", 15, 0, "Unavailable"
        });

        equipmentList.add(new Object[]{
            "EQ-005", "Mouse", "Accessories", 18, 12, "Available"
        });

        equipmentList.add(new Object[]{
            "EQ-006", "Monitor", "Computer", 8, 3, "Available"
        });

        equipmentList.add(new Object[]{
            "EQ-007", "Speaker", "Audio", 6, 0, "Unavailable"
        });

        equipmentList.add(new Object[]{
            "EQ-008", "Extension Cord", "Accessories", 12, 7, "Available"
        });
    }

    public static List<Object[]> getEquipmentList() {

        List<Object[]> copy = new ArrayList<>();

        for (Object[] item : equipmentList) {
            copy.add(item.clone());
        }

        return copy;
    }

    public static void addEquipment(
        String id,
        String name,
        String category,
        int total,
        int available
    ) {

        String status = available > 0
            ? "Available"
            : "Unavailable";

        equipmentList.add(new Object[]{
            id, name, category, total, available, status
        });
    }

    public static void updateEquipment(
        int index,
        String id,
        String name,
        String category,
        int total,
        int available
    ) {

        String status = available > 0
            ? "Available"
            : "Unavailable";

        equipmentList.set(index, new Object[]{
            id, name, category, total, available, status
        });
    }

    public static void deleteEquipment(int index) {
        equipmentList.remove(index);
    }

    public static void refreshStatus(int index) {

        Object[] item = equipmentList.get(index);

        int available = Integer.parseInt(
            item[4].toString()
        );

        item[5] = available > 0
            ? "Available"
            : "Unavailable";
    }
    
    
    // DEDUCT EQUIPMENT WHEN A RESERVATION IS APPROVED
    public static boolean borrowEquipment(
        String equipmentName,
        int quantity
    ) {

        for (Object[] item : equipmentList) {

            if (item[1].toString().equalsIgnoreCase(equipmentName)) {

                int available = Integer.parseInt(item[4].toString());

                if (quantity <= 0 || available < quantity) {
                    return false;
                }

                int newAvailable = available - quantity;

                item[4] = newAvailable;
                item[5] = newAvailable > 0
                    ? "Available"
                    : "Unavailable";

                return true;
            }
        }

        return false;
    }

    // RESTORE EQUIPMENT WHEN IT IS RETURNED
    public static void returnEquipment(
        String equipmentName,
        int quantity
    ) {

        for (Object[] item : equipmentList) {

            if (item[1].toString().equalsIgnoreCase(equipmentName)) {

                int total = Integer.parseInt(item[3].toString());
                int available = Integer.parseInt(item[4].toString());

                int newAvailable = Math.min(
                    total,
                    available + quantity
                );

                item[4] = newAvailable;
                item[5] = newAvailable > 0
                    ? "Available"
                    : "Unavailable";

                return;
            }
        }
    }
}