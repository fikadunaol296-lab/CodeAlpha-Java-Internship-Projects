import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Console-based Student Grade Tracker. */
public class GradeTracker {
    private static final Path DATA_FILE = Paths.get("students.txt");
    private static final List<Student> students = new ArrayList<>();
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        if (!load()) return;
        System.out.println("=== Student Grade Tracker ===");
        boolean running = true;
        while (running) {
            printMenu();
            if (!in.hasNextLine()) {
                save();
                System.out.println("\nInput ended. Data saved. Goodbye!");
                break;
            }
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1" -> addStudent();
                case "2" -> addGrades();
                case "3" -> viewStudent();
                case "4" -> removeStudent();
                case "5" -> printSummaryReport();
                case "6" -> {
                    save();
                    running = false;
                    System.out.println("Data saved. Goodbye!");
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Add student");
        System.out.println("2. Add grades to a student");
        System.out.println("3. View a student");
        System.out.println("4. Remove a student");
        System.out.println("5. Summary report");
        System.out.println("6. Save and exit");
        System.out.print("Choose: ");
    }

    private static Student findStudent(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    private static void addStudent() {
        System.out.print("Student name: ");
        if (!in.hasNextLine()) return;
        String name = in.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        if (name.contains(";")) {
            System.out.println("Name cannot contain ';'.");
            return;
        }
        if (findStudent(name) != null) {
            System.out.println("That student already exists.");
            return;
        }
        students.add(new Student(name));
        save();
        System.out.println("Added " + name + ".");
    }

    private static void addGrades() {
        System.out.print("Student name: ");
        if (!in.hasNextLine()) return;
        Student s = findStudent(in.nextLine().trim());
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("Enter grades (0-100) one per line. Type 'done' to finish.");
        while (true) {
            System.out.print("Grade: ");
            if (!in.hasNextLine()) return;
            String line = in.nextLine().trim();
            if (line.equalsIgnoreCase("done")) break;
            try {
                s.addGrade(Double.parseDouble(line));
                save();
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number or 'done'.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void viewStudent() {
        System.out.print("Student name: ");
        if (!in.hasNextLine()) return;
        Student s = findStudent(in.nextLine().trim());
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("Name:    " + s.getName());
        System.out.println("Grades:  " + (s.hasGrades() ? s.getGrades() : "none"));
        if (s.hasGrades()) {
            System.out.printf("Average: %.2f (%s)%n", s.getAverage(), s.getLetterGrade());
            System.out.printf("Highest: %.2f%n", s.getHighest());
            System.out.printf("Lowest:  %.2f%n", s.getLowest());
        }
    }

    private static void removeStudent() {
        System.out.print("Student name: ");
        if (!in.hasNextLine()) return;
        Student s = findStudent(in.nextLine().trim());
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        students.remove(s);
        save();
        System.out.println("Removed " + s.getName() + ".");
    }

    private static void printSummaryReport() {
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        System.out.println("\n--------------- SUMMARY REPORT ---------------");
        System.out.printf("%-18s %7s %8s %8s %6s%n", "Name", "Average", "Highest", "Lowest", "Grade");
        System.out.println("----------------------------------------------");

        Student top = null, bottom = null;
        double classSum = 0;
        int graded = 0;
        for (Student s : students) {
            if (s.hasGrades()) {
                System.out.printf("%-18s %7.2f %8.2f %8.2f %6s%n",
                        s.getName(), s.getAverage(), s.getHighest(), s.getLowest(), s.getLetterGrade());
                for (double grade : s.getGrades()) {
                    classSum += grade;
                    graded++;
                }
                if (top == null || s.getAverage() > top.getAverage()) top = s;
                if (bottom == null || s.getAverage() < bottom.getAverage()) bottom = s;
            } else {
                System.out.printf("%-18s %7s %8s %8s %6s%n", s.getName(), "-", "-", "-", "-");
            }
        }
        System.out.println("----------------------------------------------");
        System.out.println("Total students: " + students.size());
        if (graded > 0) {
            System.out.printf("Class average:  %.2f%n", classSum / graded);
            System.out.printf("Top student:    %s (%.2f)%n", top.getName(), top.getAverage());
            System.out.printf("Lowest student: %s (%.2f)%n", bottom.getName(), bottom.getAverage());
        }
    }

    private static boolean load() {
        if (!Files.exists(DATA_FILE)) return true;
        try {
            for (String line : Files.readAllLines(DATA_FILE)) {
                if (!line.isBlank()) students.add(Student.fromFileLine(line));
            }
            System.out.println("Loaded " + students.size() + " student(s) from " + DATA_FILE + ".");
            return true;
        } catch (IOException | RuntimeException e) {
            students.clear();
            System.out.println("Could not read saved data: " + e.getMessage());
            Path backup = DATA_FILE.resolveSibling(DATA_FILE.getFileName() + ".bak");
            try {
                Files.move(DATA_FILE, backup, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Preserved the unreadable file as " + backup + ". Starting with an empty list.");
                return true;
            } catch (IOException backupError) {
                System.out.println("Could not preserve the saved data: " + backupError.getMessage());
                System.out.println("Stopping so the unreadable file is not overwritten.");
                return false;
            }
        }
    }

    private static void save() {
        List<String> lines = new ArrayList<>();
        for (Student s : students) lines.add(s.toFileLine());
        try {
            Files.write(DATA_FILE, lines);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
