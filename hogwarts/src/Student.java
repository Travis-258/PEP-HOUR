import java.util.ArrayList;
import java.util.List;

public class Student {
    private final int studentNumber; // start 100000 and increment
    private final String name;
    private final List<Integer> currentlyRentedSerialNumbers;
    private final List<Integer> rentalHistorySerialNumbers;

    public Student(int studentNumber, String name) {
        this.studentNumber = studentNumber;
        this.name = name;
        this.currentlyRentedSerialNumbers = new ArrayList<>();
        this.rentalHistorySerialNumbers = new ArrayList<>();
    }

    public int getStudentNumber() {
        return studentNumber;
    }

    public String getName() {
        return name;
    }

    public List<Integer> getCurrentlyRentedSerialNumbers() {
        return currentlyRentedSerialNumbers;
    }

    public List<Integer> getRentalHistorySerialNumbers() {
        return rentalHistorySerialNumbers;
    }

    public void rentSpellbook(int serialNumber) {
        if (!currentlyRentedSerialNumbers.contains(serialNumber)) {
            currentlyRentedSerialNumbers.add(serialNumber);
        }
    }

    public void relinquishSpellbook(int serialNumber) {
        if (currentlyRentedSerialNumbers.remove(Integer.valueOf(serialNumber))) {
            rentalHistorySerialNumbers.add(serialNumber);
        }
    }

    public String toDisplayString() {
        return studentNumber + ": " + name;
    }
}
