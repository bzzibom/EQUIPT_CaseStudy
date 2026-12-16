package equipt;

import java.util.ArrayList;

public class ReservationStore {

    private static ArrayList<Reservation> reservations =
        new ArrayList<>();

    private static int nextID = 1;
    
    // CHECK FOR DUPLICATE RESERVATIONS
public static boolean hasDuplicateReservation(
    String studentID,
    String equipment,
    String reservationDate
) {

    for (Reservation reservation : reservations) {

        boolean sameStudent =
            reservation.getStudentID().equalsIgnoreCase(studentID);

        boolean sameEquipment =
            reservation.getEquipment().equalsIgnoreCase(equipment);

        boolean sameDate =
            reservation.getReservationDate().equals(reservationDate);

        boolean activeRequest =
            reservation.getStatus().equalsIgnoreCase("Pending") ||
            reservation.getStatus().equalsIgnoreCase("Approved");

        if (sameStudent && sameEquipment && sameDate && activeRequest) {
            return true;
        }
    }

    return false;
}

    public static void addReservation(
        String studentID,
        String studentName,
        String equipment,
        int quantity,
        String reservationDate,
        String returnDate,
        String purpose
    ) {
        if (hasDuplicateReservation(
        studentID,
        equipment,
        reservationDate
)) {
    return;
}
        
        
        String requestID = String.format(
            "REQ-%03d", nextID
        );

        Reservation reservation = new Reservation(
            requestID,
            studentID,
            studentName,
            equipment,
            quantity,
            reservationDate,
            returnDate,
            purpose,
            "Pending"
        );

        reservations.add(reservation);

        nextID++;
    }

    public static ArrayList<Reservation> getReservations() {
        return reservations;
    }
}