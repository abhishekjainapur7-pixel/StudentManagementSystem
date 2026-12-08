import java.util.Scanner;

public class Main {

    public static int getNumber(Scanner sc) {

        while (!sc.hasNextInt()) {
            System.out.println("Invalid input! Enter numbers only.");
            sc.nextLine();
            System.out.print("Try again: ");
        }

        return sc.nextInt();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        StudentManager manager = new StudentManager();

        while (true) {

            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Exit");

            System.out.print("Enter your choice: ");
            int choice = getNumber(sc);
            sc.nextLine();

            switch (choice) {

                case 1:
                    System.out.print("Enter Student ID: ");
                    int id = getNumber(sc);
                    sc.nextLine();

                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Age: ");
                    int age = getNumber(sc);
                    sc.nextLine();

                    System.out.print("Enter Course: ");
                    String course = sc.nextLine();

                    Student student = new Student(id, name, age, course);

                    if (manager.addStudent(student)) {
                        System.out.println("Student added successfully!");
                    } else {
                        System.out.println("Unable to add student. Check details or ID.");
                    }
                    break;

                case 2:
                    manager.displayAllStudents();
                    break;

                case 3:
                    System.out.print("Enter Student ID: ");
                    int searchId = getNumber(sc);
                    sc.nextLine();

                    Student found = manager.searchStudent(searchId);

                    if (found != null) {
                        System.out.println("Student Found!");
                        found.displayStudent();
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 4:
                    System.out.print("Enter Student ID to update: ");
                    int updateId = getNumber(sc);
                    sc.nextLine();

                    System.out.print("Enter New Name: ");
                    String newName = sc.nextLine();

                    System.out.print("Enter New Age: ");
                    int newAge = getNumber(sc);
                    sc.nextLine();

                    System.out.print("Enter New Course: ");
                    String newCourse = sc.nextLine();

                    Student updatedStudent = new Student(
                            updateId, newName, newAge, newCourse);

                    if (manager.updateStudent(updateId, updatedStudent)) {
                        System.out.println("Student updated successfully!");
                    } else {
                        System.out.println("Unable to update student.");
                    }
                    break;

                case 5:
                    System.out.print("Enter Student ID to delete: ");
                    int deleteId = getNumber(sc);
                    sc.nextLine();

                    if (manager.deleteStudent(deleteId)) {
                        System.out.println("Student deleted successfully!");
                    } else {
                        System.out.println("Student not found!");
                    }
                    break;

                case 6:
                    System.out.println("Thank you for using Student Management System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}