import java.util.*;

// Khoi tạo các biến cần thiết
class Student {
    private String id;
    private String name;
    private double score;
    private String rank;

    public Student(String id, String name, double score) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.rank = determineRank(score);
    }


    private String determineRank(double score) {
        // Handle invalid range first
        if (score < 0.0 || score > 10.0) {
            return "INVALID SCORE";
        }

        // Grading rules:
        if (score < 5.0) {          // [0 – 5.0)
            return "FAIL";
        } else if (score < 6.5) {   // [5.0 – 6.5)
            return "MEDIUM";
        } else if (score < 7.5) {   // [6.5 – 7.5)
            return "GOOD";
        } else if (score < 9.0) {   // [7.5 – 9.0)
            return "VERY GOOD";
        } else {                    // [9.0 – 10.0]
            return "EXCELLENT";
        }
    }


    // Getters and Setters
    public String getId()
    {
        return id;
    }
    public String getName()
    {
        return name;
    }

    public double getScore()
    {
        return score;
    }
    public void setScore(double score)
    {
        this.score = score;
        this.rank = determineRank(score); // Update Rank when score is changed
    }

    public void setName(String name)
    {
        this.name = name;
    }

    @Override
    public String toString() {
        return String.format("| %-10s | %-20s | %-5.1f | %-10s |", id, name, score, rank);
    }
}

// Process
class StudentManager {
    // Using ArrayList as the underlying Abstract Data Type (ADT)
    private List<Student> students;
    TreeMap<String, Student> studentsByNameTree = new TreeMap<>();;
    public StudentManager() {
        this.students = new ArrayList<>();
        this.studentsByNameTree = new TreeMap<>();
    }

    // --- CRUD Operations

    public void addStudent(Student s) {
        if (findByIdLinear(s.getId()) != null) {
            System.out.println("Error: Student ID already exists!");
            return;
        }
        students.add(s);
        studentsByNameTree.put(s.getName(), s);
        System.out.println("Student added successfully!");
    }

    public void editStudent(String id, String newName, double newScore) {
        Student s = findByIdLinear(id);
        if (s != null) {
            studentsByNameTree.remove(s.getName(), s);
            s.setName(newName);
            s.setScore(newScore);
            studentsByNameTree.put(s.getName(), s);
            System.out.println("Student updated successfully!");
        } else {
            System.out.println("Error: Student with ID " + id + " not found.");
        }
    }

    public void deleteStudent(String id) {
        Student s = findByIdLinear(id);
        if (s != null) {
            students.remove(s);
            studentsByNameTree.remove(s.getName(), s );
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Error: Student not found for deletion.");
        }
    }

    public void displayAll() {
        if (students.isEmpty()) {
            System.out.println("Student list is empty.");
            return;
        }
        System.out.println("----------------------------------------------------------");
        System.out.println("| ID         | Name                 | Score | Rank       |");
        System.out.println("----------------------------------------------------------");
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("----------------------------------------------------------");
    }


    // 1. Linear Search (Used for quick CRUD checks)
    public Student findByIdLinear(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id)) return s
        }
        return null;
    }
    // Binary search for name of student
    public Student searchByNameTree(String name) {
        return studentsByNameTree.get(name);
    }

    // Binary Search for Socre student
    public Student searchByScoreBinary(double score) {
        // Step 1: Sort by Score before searching
        sortByScore();

        int left = 0;
        int right = students.size() - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            Student midStudent = students.get(mid);
            double midScore = midStudent.getScore();

            if (midScore == score) return midStudent;
            if (score > midScore) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }


    // 3. QuickSort Implementation
    // Average Time Complexity: O(n log n)
    public void sortByScore() {
        if (students.size() > 1) {
            quickSort(0, students.size() - 1, Comparator.comparingDouble(Student::getScore));
            System.out.println("List sorted by score (Ascending).");
        }
    }
    public void sortByName() {
        if (students.size() > 1) {
            quickSort(0, students.size() - 1, Comparator.comparing(Student::getName));
        }
    }
    public void sortByID() {
        if (students.size() > 1) {
            quickSort(0, students.size() - 1, Comparator.comparing(Student::getId));
            System.out.println("List sorted by score (Ascending).");
        }
    }

    private void quickSort(int low, int high, Comparator<Student> comparator) {
        if (low < high) {
            int pi = partition(low, high, comparator);
            quickSort(low, pi - 1, comparator);
            quickSort(pi + 1, high, comparator);
        }
    }

    private int partition(int low, int high, Comparator<Student> comparator) {
        Student pivot = students.get(high);
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (comparator.compare(students.get(j), pivot) < 0) {
                i++;
                swap(i, j);
            }
        }
        swap(i + 1, high);
        return i + 1;
    }

    private void swap(int i, int j) {
        Student temp = students.get(i);
        students.set(i, students.get(j));
        students.set(j, temp);
    }
}



// 3 Controller
public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static StudentManager manager = new StudentManager();
    public static void main(String[] args) {
        manager.addStudent(new Student("01", "Truong", 8.5));
        manager.addStudent(new Student("02", "Binh", 4.9));
        manager.addStudent(new Student("03", "Quan", 6.8));
        while (true) {
            printMenu();
            int choice = getIntInput("Select an option: ");
            System.out.flush();

            try {
                switch (choice) {
                    case 1:
                        inputStudent();
                        break;
                    case 2:
                        editStudentUI();
                        break;
                    case 3:
                        deleteStudentUI();
                        break;
                    case 4:
                        manager.sortByID();
                        manager.displayAll();
                        break;
                    case 5:
                        searchStudentByID();
                        searchStudentByName();
                        searchStudentByScore();
                        break;
                    case 6:
                        manager.displayAll();
                        break;
                    case 0:
                        System.out.println("Exiting application. Goodbye.");
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- STUDENT MANAGEMENT SYSTEM ---");
        System.out.println("1. Add New Student");
        System.out.println("2. Edit Student Information");
        System.out.println("3. Delete Student");
        System.out.println("4. Sort Student ( ID, NAME, SCORE )");
        System.out.println("5. Search Student ( ID, NAME, SCORE) ");
        System.out.println("6. Display All Students");
        System.out.println("0. Exit");
    }

    private static void inputStudent() {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();
        System.out.flush();
        System.out.print("Enter Name: ");
        String name = scanner.next();
        double score = getDoubleInput("Enter Score (0-10): ");

        while (score < 0 || score > 10) {
            System.out.println("Score invalid.");
            score = getDoubleInput("Re-enter Score (0-10): ");
        }

        manager.addStudent(new Student(id, name, score));
    }

    private static void editStudentUI()
    {
        System.out.print("Enter ID of student to edit: ");
        String id = scanner.nextLine();
        System.out.print("Enter New Name: ");
        String name = scanner.nextLine();
        double score = getDoubleInput("Enter New Score: ");
        manager.editStudent(id, name, score);
    }

    private static void deleteStudentUI() {
        System.out.print("Enter ID of student to delete: ");
        String id = scanner.nextLine();
        manager.deleteStudent(id);
    }

    private static void searchStudentByID()
    {
        System.out.print("Enter ID to search for: ");
        String id = scanner.nextLine();
        Student s = manager.findByIdLinear(id);
        if (s != null) {
            System.out.println("Found: " + s);
        }
        else
        {
            System.out.println("Student not found!");
        }
    }
    private static void searchStudentByName()
    {
        System.out.println("Enter name of student to search for:");
        String name = scanner.nextLine();
        Student s = manager.searchByNameTree(name);
        if(s != null) {
            System.out.println("Found: " + s);
        }
        else
        {
            System.out.println("Student not found!");
        }
    }
    private static void searchStudentByScore()
    {
        System.out.println("Enter Score of student to search for:");
        Double score = scanner.nextDouble();
        Student s = manager.searchByScoreBinary(score);
        if(s != null){
            System.out.println("Found:" + s);
        }
        else{
            System.out.println("Student not found!");
        }

    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter an integer.");
            scanner.next();
        }
        int result = scanner.nextInt();
        scanner.nextLine();
        return result;
    }

    private static double getDoubleInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.next();
        }
        double result = scanner.nextDouble();
        scanner.nextLine();
        return result;
    }
}