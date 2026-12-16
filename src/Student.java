public class Student {
    private int id;
    private String name, email, course;
    private double marks;

    public Student(int id, String name, String email, String course, double marks) {
        this.id = id; this.name = name; this.email = email;
        this.course = course; this.marks = marks;
    }

    public int getId() { 
        return id; }
    public String getName() { 
        return name; }
    public String getEmail() { 
        return email; }
    public String getCourse() { 
        return course; }
    public double getMarks() { 
        return marks; }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-25s %-12s %.2f", id, name, email, course, marks);
    }
}