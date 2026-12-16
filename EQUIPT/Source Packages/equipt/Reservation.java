
package equipt;

public class Reservation {

    private String requestID;
    private String studentID;
    private String studentName;
    private String equipment;
    private int quantity;
    private String reservationDate;
    private String returnDate;
    private String purpose;
    private String status;

    public Reservation(
        String requestID,
        String studentID,
        String studentName,
        String equipment,
        int quantity,
        String reservationDate,
        String returnDate,
        String purpose,
        String status
    ) {
        this.requestID = requestID;
        this.studentID = studentID;
        this.studentName = studentName;
        this.equipment = equipment;
        this.quantity = quantity;
        this.reservationDate = reservationDate;
        this.returnDate = returnDate;
        this.purpose = purpose;
        this.status = status;
    }

    public String getRequestID() {
        return requestID;
    }

    public String getStudentID() {
        return studentID;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getEquipment() {
        return equipment;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}