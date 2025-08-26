package swathi;
import java.util.*;
class SubjectResult {
    private int internalMarks;
    private int externalMarks;
    public SubjectResult(int internalMarks, int externalMarks) {
        if (internalMarks < 0 || internalMarks > 50 || externalMarks < 0 || externalMarks > 50) {
            throw new IllegalArgumentException("Invalid marks: Internal(0-50), External(0-50)");
        }
        this.internalMarks = internalMarks;
        this.externalMarks = externalMarks;
    }
    public int getInternalMarks() {
        return internalMarks;
    }
    public int getExternalMarks() {
        return externalMarks;
    }
    public int getTotalMarks() {
        return internalMarks + externalMarks;
    }
}
class Student {
    private String studentId;
   private String name;
    private String department; // Added department attribute
    private Map<Integer, Map<String, SubjectResult>> semesterResults; 
    private Map<Integer, Double> sgpaMap; 
    public Student(String studentId, String name, String department) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.semesterResults = new HashMap<>();
        this.sgpaMap = new HashMap<>();
    }
    public String getStudentId() {
        return studentId;
    }
    public String getName() {
        return name;
    }
    public String getDepartment() {
        return department; // Getter for department
    }
    public void addResult(int semester, String subject, int internalMarks, int externalMarks) {
        semesterResults.putIfAbsent(semester, new HashMap<>());
        semesterResults.get(semester).put(subject, new SubjectResult(internalMarks, externalMarks));
    }
    public void calculateSGPA(int semester) {
        if (!semesterResults.containsKey(semester)) {
            System.out.println("No results found for semester " + semester);
            return;
        }
        Map<String, SubjectResult> subjects = semesterResults.get(semester);
        double totalGradePoints = 0.0;
        int totalCredits = 0;
        for (Map.Entry<String, SubjectResult> entry : subjects.entrySet()) {
            SubjectResult result = entry.getValue();
            int totalMarks = result.getTotalMarks();
            double gradePoints;
            if (totalMarks >= 90) gradePoints = 10.0;
            else if (totalMarks >= 80) gradePoints = 9.0;
            else if (totalMarks >= 70) gradePoints = 8.0;
            else if (totalMarks >= 60) gradePoints = 7.0;
            else if (totalMarks >= 50) gradePoints = 6.0;
            else if (totalMarks >= 40) gradePoints = 5.0;
            else gradePoints = 0.0;
            int credits = 4; // Assuming each subject has 4 credits
            totalGradePoints += (gradePoints * credits);
            totalCredits += credits;
        }
        double sgpa = totalGradePoints / totalCredits;
        sgpaMap.put(semester, sgpa);
        System.out.printf("SGPA for Semester %d calculated: %.2f (out of 10)\n", semester, sgpa);
    }
    public double calculateCGPA() {
        if (sgpaMap.isEmpty()) {
            return 0.0;
        }
        double totalSgpa = 0.0;
        for (double sgpa : sgpaMap.values()) {
            totalSgpa += sgpa;
        }
        return totalSgpa / sgpaMap.size();
    }
    public void displayResults() {
        System.out.println("\nResults for Student ID: " + studentId + ", Name: " + name + ", Department: " + department);
        if (semesterResults.isEmpty()) {
            System.out.println("No results available.");
        } else {
            for (Map.Entry<Integer, Map<String, SubjectResult>> semesterEntry : semesterResults.entrySet()) {
                System.out.println("Semester " + semesterEntry.getKey() + ":");
                for (Map.Entry<String, SubjectResult> subjectEntry : semesterEntry.getValue().entrySet()) {
                    SubjectResult result = subjectEntry.getValue();
                    System.out.println("  Subject: " + subjectEntry.getKey() +
                                       ", Internal Marks: " + result.getInternalMarks() +
                                       ", External Marks: " + result.getExternalMarks() +
                                       ", Total Marks: " + result.getTotalMarks());
                }
                if (sgpaMap.containsKey(semesterEntry.getKey())) {
                    System.out.println("  SGPA: " + sgpaMap.get(semesterEntry.getKey()) + " (out of 10)");
                } else {
                    System.out.println("  SGPA: Not calculated yet.");
                }
            }
            System.out.println("Cumulative CGPA: " + calculateCGPA() + " (out of 10)");
        }
    }
}
public class SemesterWiseResultManagement {
    private static Map<String, Student> students = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nSemester-Wise Class Result Management");
            System.out.println("1. Add Student");
            System.out.println("2. Add Result");
            System.out.println("3. Calculate SGPA");
            System.out.println("4. Display All Students");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Clear the buffer
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    addResult();
                    break;
                case 3:
                    calculateSGPA();
                    break;
                case 4:
                    displayAllStudents();
                    break;
                case 5:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
    private static void addStudent() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Department: ");
        String department = scanner.nextLine();
        if (students.containsKey(studentId)) {
            System.out.println("Student ID already exists.");
        } else {
            students.put(studentId, new Student(studentId, name, department));
            System.out.println("Student added successfully.");
        }
    }
    private static void addResult() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        if (!students.containsKey(studentId)) {
            System.out.println("Student not found.");
            return;
        }
        Student student = students.get(studentId);
        int semester = 0;
        int numSubjects = 0;
        try {
            System.out.print("Enter Semester: ");
            semester = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter number of subjects (1-8): ");
            numSubjects = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
            return;
        }
        if (numSubjects < 1 || numSubjects > 8) {
            System.out.println("Invalid number of subjects. Must be between 1 and 8.");
            return;
        }
        for (int i = 1; i <= numSubjects; i++) {
            System.out.print("Enter Subject " + i + " Name: ");
            String subject = scanner.nextLine();
            int internalMarks = 0;
            int externalMarks = 0;
            try {
                System.out.print("Enter Internal Marks for " + subject + ": ");
                internalMarks = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter External Marks for " + subject + ": ");
                externalMarks = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid marks entered. Please enter valid numbers.");
                return;
            }
            try {
                student.addResult(semester, subject, internalMarks, externalMarks);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                return;
            }
        }
        System.out.println("Results for " + numSubjects + " subjects added successfully.");
    }
    private static void calculateSGPA() {
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        if (!students.containsKey(studentId)) {
            System.out.println("Student not found.");
            return;
        }
        Student student = students.get(studentId);
        System.out.print("Enter Semester: ");
        int semester = scanner.nextInt();

        student.calculateSGPA(semester);
    }
    private static void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
        } else {
            for (Student student : students.values()) {
                student.displayResults();
            }
        }
    }
}

