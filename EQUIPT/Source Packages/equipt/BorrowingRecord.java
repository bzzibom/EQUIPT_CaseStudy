
package equipt;

public class BorrowingRecord {

    private String borrowingID;
    private String studentID;
    private String studentName;
    private String equipment;
    private int quantity;
    private String borrowDate;
    private String expectedReturn;
    private String actualReturn;
    private String status;

    public BorrowingRecord(
        String borrowingID,
        String studentID,
        String studentName,
        String equipment,
        int quantity,
        String borrowDate,
        String expectedReturn,
        String actualReturn,
        String status
    ) {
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

    public String getBorrowingID() {
        return borrowingID;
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

    public String getBorrowDate() {
        return borrowDate;
    }

    public String getExpectedReturn() {
        return expectedReturn;
    }

    public String getActualReturn() {
        return actualReturn;
    }

    public String getStatus() {
        return status;
    }

    public void setActualReturn(String actualReturn) {
        this.actualReturn = actualReturn;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}