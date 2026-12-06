public class Student {

    int id;
    String name;
    int age;
    String course;

    public Student(int id, String name, int age, String course) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.course = course;
    }

    public boolean isValid() {
        return id > 0
                && name != null
                && !name.trim().isEmpty()
                && age > 0
                && course != null
                && !course.trim().isEmpty();
    }

    public void displayStudent() {
        System.out.println("Student ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Course: " + course);
    }
}