import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

public class HogwartsArchive {
    private final Map<Integer, Spellbook> serialNumberToSpellbook = new HashMap<>();
    private final Map<Integer, Student> studentNumberToStudent = new HashMap<>();
    private int nextStudentNumber = 100000;

    public static void main(String[] args) throws Exception {
        HogwartsArchive archive = new HogwartsArchive();
        archive.run();
    }

    private void run() throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                System.out.println("user: " + line);
                if (!handleCommand(line.trim())) {
                    break; // EXIT
                }
            }
        }
    }

    private boolean handleCommand(String raw) throws IOException {
        String[] parts = raw.split("\\s+");
        String command = parts[0].toUpperCase(Locale.ROOT);

        String upper = raw.toUpperCase(Locale.ROOT);
        // Handle multi-word commands before the simple switch to avoid ambiguity
        if (upper.startsWith("SPELLBOOK HISTORY")) {
            return handleSpellbookHistory(raw);
        }

        switch (command) {
            case "EXIT":
                System.out.println("Ending Archive process.");
                return false;
            case "COMMANDS":
                outputHelp();
                return true;
            case "LIST":
                return handleList(parts, raw);
            case "NUMBER":
                return handleNumber(parts);
            case "TYPE":
                return handleType(parts);
            case "INVENTOR":
                return handleInventor(parts);
            case "SPELLBOOK":
                return handleSpellbook(parts);
            default:
                break;
        }

        if (raw.toUpperCase(Locale.ROOT).startsWith("STUDENT HISTORY")) {
            return handleStudentHistory(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("STUDENT SPELLBOOKS")) {
            return handleStudentSpellbooks(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("STUDENT ")) {
            return handleStudentInfo(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("RENT ")) {
            return handleRent(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("RELINQUISH ALL")) {
            return handleRelinquishAll(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("RELINQUISH ")) {
            return handleRelinquish(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("ADD STUDENT")) {
            return handleAddStudent(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("ADD SPELLBOOK")) {
            return handleAddSpellbook(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("ADD COLLECTION")) {
            return handleAddCollection(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("SAVE COLLECTION")) {
            return handleSaveCollection(raw);
        }
        if (raw.toUpperCase(Locale.ROOT).startsWith("COMMON ")) {
            return handleCommon(raw);
        }

        // ignore unknown commands
        return true;
    }

    private void outputHelp() {
        System.out.println("EXIT ends the archive process");
        System.out.println("COMMANDS outputs this help string");
        System.out.println();
        System.out.println("LIST ALL [LONG] outputs either the short or long string for all spellbooks");
        System.out.println("LIST AVAILABLE [LONG] outputs either the short of long string for all available spellbooks");
        System.out.println("NUMBER COPIES outputs the number of copies of each spellbook");
        System.out.println("LIST TYPES outputs the name of every type in the system");
        System.out.println("LIST INVENTORS outputs the name of every inventor in the system");
        System.out.println();
        System.out.println("TYPE <type> outputs the short string of every spellbook with the specified type");
        System.out.println("INVENTOR <inventor> outputs the short string of every spellbook by the specified inventor");
        System.out.println();
        System.out.println("SPELLBOOK <serialNumber> [LONG] outputs either the short or long string for the specified spellbook");
        System.out.println("SPELLBOOK HISTORY <serialNumber> outputs the rental history of the specified spellbook");
        System.out.println();
        System.out.println("STUDENT <studentNumber> outputs the information of the specified student");
        System.out.println("STUDENT SPELLBOOKS <studentNumber> outputs the spellbooks currently rented by the specified student");
        System.out.println("STUDENT HISTORY <studentNumber> outputs the rental history of the specified student");
        System.out.println();
        System.out.println("RENT <studentNumber> <serialNumber> loans out the specified spellbook to the given student");
        System.out.println("RELINQUISH <studentNumber> <serialNumber> returns the specified spellbook from the student");
        System.out.println("RELINQUISH ALL <studentNumber> returns all spellbooks rented by the specified student");
        System.out.println();
        System.out.println("ADD STUDENT <name> adds a student to the system");
        System.out.println("ADD SPELLBOOK <filename> <serialNumber> adds a spellbook to the system");
        System.out.println();
        System.out.println("ADD COLLECTION <filename> adds a collection of spellbooks to the system");
        System.out.println("SAVE COLLECTION <filename> saves the system to a csv file");
        System.out.println();
        System.out.println("COMMON <studentNumber1> <studentNumber2> ... outputs the common spellbooks in students' history");
    }

    private boolean handleList(String[] parts, String raw) {
        if (parts.length < 2) {
            return true;
        }
        String sub = parts[1].toUpperCase(Locale.ROOT);
        boolean longForm = raw.toUpperCase(Locale.ROOT).endsWith(" LONG");
        if (sub.equals("ALL")) {
            List<Spellbook> list = new ArrayList<>(serialNumberToSpellbook.values());
            list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
            if (list.isEmpty()) {
                System.out.println("No spellbooks in system.");
                return true;
            }
            for (Spellbook s : list) {
                if (longForm) {
                    System.out.println(s.toLongHeaderLine());
                } else {
                    System.out.println(s.toShortString());
                }
            }
            return true;
        }
        if (sub.equals("AVAILABLE")) {
            List<Spellbook> list = new ArrayList<>();
            for (Spellbook s : serialNumberToSpellbook.values()) {
                if (s.isAvailable()) list.add(s);
            }
            list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
            if (list.isEmpty()) {
                System.out.println("No spellbooks available.");
                return true;
            }
            for (Spellbook s : list) {
                if (longForm) {
                    System.out.println(s.toLongHeaderLine());
                } else {
                    System.out.println(s.toShortString());
                }
            }
            return true;
        }
        if (sub.equals("TYPES")) {
            Set<String> types = new HashSet<>();
            for (Spellbook s : serialNumberToSpellbook.values()) types.add(s.getType());
            if (types.isEmpty()) {
                System.out.println("No spellbooks in system.");
                return true;
            }
            List<String> sorted = new ArrayList<>(types);
            Collections.sort(sorted);
            for (String t : sorted) System.out.println(t);
            return true;
        }
        if (sub.equals("INVENTORS")) {
            Set<String> inventors = new HashSet<>();
            for (Spellbook s : serialNumberToSpellbook.values()) inventors.add(s.getInventor());
            if (inventors.isEmpty()) {
                System.out.println("No spellbooks in system.");
                return true;
            }
            List<String> sorted = new ArrayList<>(inventors);
            Collections.sort(sorted);
            for (String inv : sorted) System.out.println(inv);
            return true;
        }
        return true;
    }

    private boolean handleNumber(String[] parts) {
        if (parts.length >= 2 && parts[1].equalsIgnoreCase("COPIES")) {
            if (serialNumberToSpellbook.isEmpty()) {
                System.out.println("No spellbooks in system.");
                return true;
            }
            Map<String, Integer> counts = new HashMap<>();
            for (Spellbook s : serialNumberToSpellbook.values()) {
                String key = s.getTitle() + " (" + s.getInventor() + ")";
                counts.put(key, counts.getOrDefault(key, 0) + 1);
            }
            List<String> keys = new ArrayList<>(counts.keySet());
            Collections.sort(keys);
            for (String k : keys) {
                System.out.println(k + ": " + counts.get(k));
            }
        }
        return true;
    }

    private boolean handleType(String[] parts) {
        if (parts.length < 2) return true;
        String type = rawFromIndex(parts, 1);
        List<Spellbook> list = new ArrayList<>();
        for (Spellbook s : serialNumberToSpellbook.values()) {
            if (s.getType().equalsIgnoreCase(type)) list.add(s);
        }
        if (list.isEmpty()) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
        for (Spellbook s : list) System.out.println(s.toShortString());
        return true;
    }

    private boolean handleInventor(String[] parts) {
        if (parts.length < 2) return true;
        String inventor = rawFromIndex(parts, 1);
        List<Spellbook> list = new ArrayList<>();
        for (Spellbook s : serialNumberToSpellbook.values()) {
            if (s.getInventor().equalsIgnoreCase(inventor)) list.add(s);
        }
        if (list.isEmpty()) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
        for (Spellbook s : list) System.out.println(s.toShortString());
        return true;
    }

    private boolean handleSpellbook(String[] parts) {
        if (parts.length < 2) return true;
        int serial = parseInt(parts[1], -1);
        Spellbook s = serialNumberToSpellbook.get(serial);
        if (s == null) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        boolean longForm = parts.length >= 3 && parts[2].equalsIgnoreCase("LONG");
        if (longForm) {
            System.out.println(s.toLongHeaderLine());
            System.out.println(s.toAvailabilityLine());
        } else {
            System.out.println(s.toShortString());
        }
        return true;
    }

    private boolean handleSpellbookHistory(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int serial = parseInt(parts[2], -1);
        Spellbook s = serialNumberToSpellbook.get(serial);
        if (s == null) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        List<Integer> history = s.getRentalHistoryStudentNumbers();
        if (history.isEmpty()) {
            System.out.println("No rental history.");
        } else {
            for (Integer sn : history) System.out.println(sn);
        }
        return true;
    }

    private boolean handleStudentInfo(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 2) return true;
        int studentNum = parseInt(parts[1], -1);
        Student st = studentNumberToStudent.get(studentNum);
        if (st == null) {
            System.out.println("No such student in system.");
            return true;
        }
        System.out.println(st.toDisplayString());
        return true;
    }

    private boolean handleStudentSpellbooks(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int studentNum = parseInt(parts[2], -1);
        Student st = studentNumberToStudent.get(studentNum);
        if (st == null) {
            System.out.println("No such student in system.");
            return true;
        }
        List<Integer> current = st.getCurrentlyRentedSerialNumbers();
        if (current.isEmpty()) {
            System.out.println("Student not currently renting.");
            return true;
        }
        List<Spellbook> list = new ArrayList<>();
        for (Integer sn : current) list.add(serialNumberToSpellbook.get(sn));
        list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
        for (Spellbook s : list) System.out.println(s.toShortString());
        return true;
    }

    private boolean handleStudentHistory(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int studentNum = parseInt(parts[2], -1);
        Student st = studentNumberToStudent.get(studentNum);
        if (st == null) {
            System.out.println("No such student in system.");
            return true;
        }
        List<Integer> historySerials = st.getRentalHistorySerialNumbers();
        if (historySerials.isEmpty()) {
            System.out.println("No rental history for student.");
            return true;
        }
        List<Spellbook> list = new ArrayList<>();
        for (Integer sn : historySerials) list.add(serialNumberToSpellbook.get(sn));
        for (Spellbook s : list) System.out.println(s.toShortString());
        return true;
    }

    private boolean handleRent(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int studentNum = parseInt(parts[1], -1);
        int serial = parseInt(parts[2], -1);
        Student st = studentNumberToStudent.get(studentNum);
        if (st == null) {
            System.out.println("No such student in system.");
            return true;
        }
        Spellbook s = serialNumberToSpellbook.get(serial);
        if (s == null) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        if (!s.isAvailable()) {
            System.out.println("Spellbook is currently unavailable.");
            return true;
        }
        s.rentTo(studentNum);
        st.rentSpellbook(serial);
        System.out.println("Success.");
        return true;
    }

    private boolean handleRelinquish(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int studentNum = parseInt(parts[1], -1);
        int serial = parseInt(parts[2], -1);
        Student st = studentNumberToStudent.get(studentNum);
        Spellbook s = serialNumberToSpellbook.get(serial);
        if (st == null || s == null || s.isAvailable() || !st.getCurrentlyRentedSerialNumbers().contains(serial)) {
            System.out.println("Unable to return spellbook.");
            return true;
        }
        s.relinquishFrom(studentNum);
        st.relinquishSpellbook(serial);
        System.out.println("Success.");
        return true;
    }

    private boolean handleRelinquishAll(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        int studentNum = parseInt(parts[2], -1);
        Student st = studentNumberToStudent.get(studentNum);
        if (st == null) {
            System.out.println("Unable to return spellbook.");
            return true;
        }
        List<Integer> toReturn = new ArrayList<>(st.getCurrentlyRentedSerialNumbers());
        for (Integer serial : toReturn) {
            Spellbook s = serialNumberToSpellbook.get(serial);
            if (s != null && !s.isAvailable()) {
                s.relinquishFrom(studentNum);
                st.relinquishSpellbook(serial);
            }
        }
        System.out.println("Success.");
        return true;
    }

    private boolean handleAddStudent(String raw) {
        String name = raw.substring("ADD STUDENT".length()).trim();
        if (name.isEmpty()) return true;
        Student st = new Student(nextStudentNumber++, name);
        studentNumberToStudent.put(st.getStudentNumber(), st);
        System.out.println("Success.");
        return true;
    }

    private boolean handleAddSpellbook(String raw) throws IOException {
        // format: ADD SPELLBOOK <filename> <serialNumber>
        String[] parts = raw.split("\\s+");
        if (parts.length < 4) return true;
        String filename = parts[2];
        int serial = parseInt(parts[3], -1);
        File file = new File(filename);
        if (!file.exists()) {
            // allow relative to /workspace as well
            file = new File("/workspace/" + filename);
        }
        String[] entry = readCsvEntryBySerial(file, serial);
        if (entry == null) {
            System.out.println("No spellbooks in system.");
            return true;
        }
        String title = entry[1];
        String inventor = entry[2];
        String type = entry[3];
        if (serialNumberToSpellbook.containsKey(serial)) {
            // already exists -> treat as already added successfully? Spec says if serial already present, do not add. But we still output success message with details.
        }
        Spellbook s = new Spellbook(serial, title, inventor, type);
        serialNumberToSpellbook.putIfAbsent(serial, s);
        System.out.println("Successfully added: " + s.toShortString() + ".");
        return true;
    }

    private boolean handleAddCollection(String raw) throws IOException {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        String filename = parts[2];
        File file = new File(filename);
        if (!file.exists()) {
            file = new File("/workspace/" + filename);
        }
        int added = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] entry = parseCsvLine(line);
                if (entry == null || entry.length < 4) continue;
                int serial = parseInt(entry[0], -1);
                if (serial < 0) continue;
                if (serialNumberToSpellbook.containsKey(serial)) continue;
                Spellbook s = new Spellbook(serial, entry[1], entry[2], entry[3]);
                serialNumberToSpellbook.put(serial, s);
                added++;
            }
        }
        System.out.println(added + " spellbooks successfully added.");
        return true;
    }

    private boolean handleSaveCollection(String raw) throws IOException {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        String filename = parts[2];
        File out = new File(filename);
        try (FileWriter fw = new FileWriter(out)) {
            List<Spellbook> list = new ArrayList<>(serialNumberToSpellbook.values());
            list.sort(Comparator.comparingInt(Spellbook::getSerialNumber));
            for (Spellbook s : list) {
                fw.write(s.getSerialNumber() + "," + s.getTitle() + "," + s.getInventor() + "," + s.getType() + "\n");
            }
        }
        return true;
    }

    private boolean handleCommon(String raw) {
        String[] parts = raw.split("\\s+");
        if (parts.length < 3) return true;
        Set<Integer> commonSerials = null;
        Set<Integer> seenStudents = new HashSet<>();
        for (int i = 1; i < parts.length; i++) {
            int studentNum = parseInt(parts[i], -1);
            if (studentNum < 0) continue;
            if (!seenStudents.add(studentNum)) {
                System.out.println("Duplicate students provided.");
                return true;
            }
            Student st = studentNumberToStudent.get(studentNum);
            if (st == null) {
                System.out.println("No such student in system.");
                return true;
            }
            Set<Integer> thisHistory = new HashSet<>(st.getRentalHistorySerialNumbers());
            if (commonSerials == null) {
                commonSerials = thisHistory;
            } else {
                commonSerials.retainAll(thisHistory);
            }
        }
        if (commonSerials == null || commonSerials.isEmpty()) {
            System.out.println("No common spellbooks.");
            return true;
        }
        List<Spellbook> list = new ArrayList<>();
        for (Integer sn : commonSerials) list.add(serialNumberToSpellbook.get(sn));
        list.sort(Comparator.comparing(Spellbook::getTitle).thenComparing(Spellbook::getInventor));
        for (Spellbook s : list) System.out.println(s.toShortString());
        return true;
    }

    private String rawFromIndex(String[] parts, int index) {
        StringJoiner joiner = new StringJoiner(" ");
        for (int i = index; i < parts.length; i++) joiner.add(parts[i]);
        return joiner.toString();
    }

    private String[] parseCsvLine(String line) {
        if (line == null) return null;
        String[] parts = line.split(",");
        if (parts.length < 4) return null;
        return new String[] { parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim() };
    }

    private String[] readCsvEntryBySerial(File file, int serial) throws IOException {
        if (!file.exists()) return null;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCsvLine(line);
                if (p == null) continue;
                if (parseInt(p[0], -1) == serial) return p;
            }
        }
        return null;
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
