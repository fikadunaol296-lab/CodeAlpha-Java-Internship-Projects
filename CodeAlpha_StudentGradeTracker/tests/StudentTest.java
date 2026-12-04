/** Small dependency-free checks for the Student model. */
public class StudentTest {
    public static void main(String[] args) {
        Student student = new Student("  Ada  ");
        check("Ada".equals(student.getName()), "student name should be trimmed");
        check(!student.hasGrades(), "new student should have no grades");

        student.addGrade(0);
        student.addGrade(100);
        near(50, student.getAverage(), "average");
        near(0, student.getLowest(), "lowest grade");
        near(100, student.getHighest(), "highest grade");
        check("F".equals(student.getLetterGrade()), "average of 50 should be F");

        Student copy = Student.fromFileLine(student.toFileLine());
        check(copy.getName().equals(student.getName()), "saved name should round-trip");
        check(copy.getGrades().equals(student.getGrades()), "saved grades should round-trip");

        letterGrade(90, "A");
        letterGrade(80, "B");
        letterGrade(70, "C");
        letterGrade(60, "D");
        letterGrade(59.99, "F");
        expectIllegalArgument(() -> new Student("  "), "blank name should be rejected");
        expectIllegalArgument(() -> student.addGrade(-0.01), "negative grade should be rejected");
        expectIllegalArgument(() -> student.addGrade(100.01), "grade above 100 should be rejected");
        expectIllegalArgument(() -> student.addGrade(Double.NaN), "NaN grade should be rejected");
        expectIllegalArgument(() -> student.addGrade(Double.POSITIVE_INFINITY), "infinite grade should be rejected");

        System.out.println("StudentTest: all checks passed");
    }

    private static void letterGrade(double grade, String expected) {
        Student student = new Student("Test");
        student.addGrade(grade);
        check(expected.equals(student.getLetterGrade()), "wrong letter grade for " + grade);
    }

    private static void near(double expected, double actual, String label) {
        check(Math.abs(expected - actual) < 0.0001, label + " expected " + expected + " but got " + actual);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
