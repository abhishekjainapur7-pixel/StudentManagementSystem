import java.util.ArrayList;
import java.util.List;

public class StudentManager {

    private ArrayList<Student> students;

    public StudentManager() {
        students = new ArrayList<>(StudentFile.loadStudents());
    }

    // Get all students
    public synchronized List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    // Add student
    public synchronized boolean addStudent(Student student) {

        if (student == null || !student.isValid()) {
            return false;
        }

        if (searchStudent(student.getId()) != null) {
            return false;
        }

        students.add(student);
        StudentFile.saveStudents(students);

        return true;
    }

    // Search student
    public synchronized Student searchStudent(int id) {

        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }

        return null;
    }

    // Update student
    public synchronized boolean updateStudent(
            int id, Student updatedStudent) {

        if (updatedStudent == null
                || !updatedStudent.isValid()
                || updatedStudent.getId() != id) {
            return false;
        }

        for (int i = 0; i < students.size(); i++) {

            if (students.get(i).getId() == id) {

                students.set(i, updatedStudent);

                StudentFile.saveStudents(students);

                return true;
            }
        }

        return false;
    }

    // Delete student
    public synchronized boolean deleteStudent(int id) {

        boolean removed = students.removeIf(
                student -> student.getId() == id);

        if (removed) {
            StudentFile.saveStudents(students);
        }

        return removed;
    }

    // Display all students
    public synchronized void displayAllStudents() {

        if (students.isEmpty()) {
            System.out.println("No students found!");
            return;
        }

        for (Student student : students) {
            student.displayStudent();
            System.out.println("----------------");
        }
    }
}