import java.util.ArrayList;
import java.util.List;

/** A student with a name and a list of grades (0-100). */
public class Student {
    private final String name;
    private final List<Double> grades = new ArrayList<>();

    public Student(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (name.contains(";")) {
            throw new IllegalArgumentException("Student name cannot contain ';'.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public List<Double> getGrades() {
        return List.copyOf(grades);
    }

    public void addGrade(double grade) {
        if (!Double.isFinite(grade) || grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        grades.add(grade);
    }

    public boolean hasGrades() {
        return !grades.isEmpty();
    }

    public double getAverage() {
        if (grades.isEmpty()) return 0;
        double sum = 0;
        for (double g : grades) sum += g;
        return sum / grades.size();
    }

    public double getHighest() {
        double max = Double.NEGATIVE_INFINITY;
        for (double g : grades) max = Math.max(max, g);
        return grades.isEmpty() ? 0 : max;
    }

    public double getLowest() {
        double min = Double.POSITIVE_INFINITY;
        for (double g : grades) min = Math.min(min, g);
        return grades.isEmpty() ? 0 : min;
    }

    /** Letter grade based on the student's average. */
    public String getLetterGrade() {
        double avg = getAverage();
        if (!hasGrades()) return "-";
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }

    /** Serialises to one line: name;g1,g2,g3 */
    public String toFileLine() {
        StringBuilder sb = new StringBuilder(name.replace(";", " ")).append(';');
        for (int i = 0; i < grades.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(grades.get(i));
        }
        return sb.toString();
    }

    public static Student fromFileLine(String line) {
        String[] parts = line.split(";", -1);
        Student s = new Student(parts[0]);
        if (parts.length > 1 && !parts[1].isBlank()) {
            for (String g : parts[1].split(",")) {
                s.addGrade(Double.parseDouble(g.trim()));
            }
        }
        return s;
    }
}
