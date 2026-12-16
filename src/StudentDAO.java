import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private String lastError = "";

    public String getLastError() { return lastError; }

    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students (name, email, course, marks) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getCourse());
            ps.setDouble(4, s.getMarks());
            ps.executeUpdate();
            System.out.println("Student added successfully.");
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("course"), rs.getDouble("marks")));
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public List<Student> searchByName(String keyword) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE name LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("course"), rs.getDouble("marks")));
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public boolean updateStudent(int id, String course, double marks) {
        String sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, course);
            ps.setDouble(2, marks);
            ps.setInt(3, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student updated." : "No student with that ID.");
            return rows > 0;
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStudent(int id, String name, String email, String course, double marks) {
        String sql = "UPDATE students SET name = ?, email = ?, course = ?, marks = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, course);
            ps.setDouble(4, marks);
            ps.setInt(5, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student updated." : "No student with that ID.");
            return rows > 0;
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student deleted." : "No student with that ID.");
            return rows > 0;
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}