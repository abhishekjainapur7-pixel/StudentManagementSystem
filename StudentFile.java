import java.io.*;
import java.util.ArrayList;

public class StudentFile {

    private static final String FILE_NAME = "students.txt";

    // Save student records
    public static void saveStudents(ArrayList<Student> students) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Student s : students) {
                writer.println(
                        s.getId() + "," +
                                s.getName() + "," +
                                s.getAge() + "," +
                                s.getCourse());
            }

            System.out.println("Student records saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving student records!");
        }
    }

    // Load student records
    public static ArrayList<Student> loadStudents() {

        ArrayList<Student> students = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length == 4) {

                    int id = Integer.parseInt(data[0]);
                    String name = data[1];
                    int age = Integer.parseInt(data[2]);
                    String course = data[3];

                    students.add(new Student(id, name, age, course));
                }
            }

        } catch (FileNotFoundException e) {
            // File will be created when records are saved.
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading student records!");
        }

        return students;
    }
}
