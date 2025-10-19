import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Spellbook {
    private final int serialNumber;
    private final String title;
    private final String inventor;
    private final String type;

    private Integer currentRenterStudentNumber; // null when available
    private final List<Integer> rentalHistoryStudentNumbers; // chronological order of completed rentals

    public Spellbook(int serialNumber, String title, String inventor, String type) {
        this.serialNumber = serialNumber;
        this.title = title;
        this.inventor = inventor;
        this.type = type;
        this.currentRenterStudentNumber = null;
        this.rentalHistoryStudentNumbers = new ArrayList<>();
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getInventor() {
        return inventor;
    }

    public String getType() {
        return type;
    }

    public boolean isAvailable() {
        return currentRenterStudentNumber == null;
    }

    public Integer getCurrentRenterStudentNumber() {
        return currentRenterStudentNumber;
    }

    public void rentTo(int studentNumber) {
        this.currentRenterStudentNumber = studentNumber;
    }

    public void relinquishFrom(int studentNumber) {
        if (Objects.equals(currentRenterStudentNumber, studentNumber)) {
            currentRenterStudentNumber = null;
            rentalHistoryStudentNumbers.add(studentNumber);
        }
    }

    public List<Integer> getRentalHistoryStudentNumbers() {
        return rentalHistoryStudentNumbers;
    }

    public String toShortString() {
        return title + " (" + inventor + ")";
    }

    public String toLongHeaderLine() {
        return serialNumber + ": " + title + " (" + inventor + ", " + type + ")";
    }

    public String toAvailabilityLine() {
        return isAvailable() ? "Currently available." : ("Rented by: " + currentRenterStudentNumber);
    }
}
