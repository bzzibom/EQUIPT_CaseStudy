
package equipt;

import java.util.ArrayList;
import java.time.LocalDate;

public class BorrowingRecordStore {

    private static ArrayList<BorrowingRecord> records =
        new ArrayList<>();

    private static int nextID = 1;

    public static void addRecord(Reservation reservation) {

        String borrowingID = String.format("BR-%03d", nextID);

        BorrowingRecord record = new BorrowingRecord(
            borrowingID,
            reservation.getStudentID(),
            reservation.getStudentName(),
            reservation.getEquipment(),
            reservation.getQuantity(),
            LocalDate.now().toString(),
            reservation.getReturnDate(),
            "-",
            "Borrowed"
        );

        records.add(record);
        nextID++;
    }

    public static ArrayList<BorrowingRecord> getRecords() {
        return records;
    }
}