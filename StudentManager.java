import java.util.ArrayList;

public class StudentManager {

    ArrayList<Student> students;

    public StudentManager() {
        students = StudentFile.loadStudents();
    }

    // Add Student
    public void addStudent(Student student) {

        if (!student.isValid()) {
            System.out.println("Invalid student details!");
            return;
        }

        for (Student s : students) {
            if (s.id == student.id) {
                System.out.println("Student ID already exists!");
                return;
            }
        }

        students.add(student);
        StudentFile.saveStudents(students);
        System.out.println("Student added successfully!");
    }

    // Display Students
    public void displayAllStudents() {

        if (students.isEmpty()) {
            System.out.println("No students found!");
            return;
        }

        for (Student s : students) {
            s.displayStudent();
            System.out.println("----------------");
        }
    }

    // Search Student
    public void searchStudent(int id) {

        for (Student s : students) {
            if (s.id == id) {
                System.out.println("Student Found!");
                s.displayStudent();
                return;
            }
        }

        System.out.println("Student not found!");
    }

    // Update Student
    public void updateStudent(int id, String name, int age, String course) {

        for (Student s : students) {
            if (s.id == id) {

                Student updatedStudent = new Student(id, name, age, course);

                if (!updatedStudent.isValid()) {
                    System.out.println("Invalid student details!");
                    return;
                }

                s.name = name;
                s.age = age;
                s.course = course;

                StudentFile.saveStudents(students);
                System.out.println("Student updated successfully!");
                return;
            }
        }

        System.out.println("Student not found!");
    }

    // Delete Student
    public void deleteStudent(int id) {

        for (Student s : students) {
            if (s.id == id) {
                students.remove(s);
                StudentFile.saveStudents(students);
                System.out.println("Student deleted successfully!");
                return;
            }
        }

        System.out.println("Student not found!");
    }
}