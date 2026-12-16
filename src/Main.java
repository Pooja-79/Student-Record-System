import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        StudentDAO dao = new StudentDAO();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Student Record System =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search by Name");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Exit");
            System.out.print("Choose: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a number between 1 and 6.");
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.print("Name: ");   String name = sc.nextLine();
                        System.out.print("Email: ");  String email = sc.nextLine();
                        System.out.print("Course: "); String course = sc.nextLine();
                        System.out.print("Marks: ");  double marks = Double.parseDouble(sc.nextLine());
                        dao.addStudent(new Student(0, name, email, course, marks));
                    }
                    case 2 -> print(dao.getAllStudents());
                    case 3 -> {
                        System.out.print("Search name: ");
                        print(dao.searchByName(sc.nextLine()));
                    }
                    case 4 -> {
                        System.out.print("Student ID: ");  int id = Integer.parseInt(sc.nextLine());
                        System.out.print("New course: ");  String course = sc.nextLine();
                        System.out.print("New marks: ");   double marks = Double.parseDouble(sc.nextLine());
                        dao.updateStudent(id, course, marks);
                    }
                    case 5 -> {
                        System.out.print("Student ID to delete: ");
                        dao.deleteStudent(Integer.parseInt(sc.nextLine()));
                    }
                    case 6 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number entered.");
            }
        }
    }

    private static void print(List<Student> list) {
        if (list.isEmpty()) { System.out.println("No records found."); return; }
        System.out.printf("%-4s %-20s %-25s %-12s %s%n", "ID", "Name", "Email", "Course", "Marks");
        list.forEach(System.out::println);
    }
}