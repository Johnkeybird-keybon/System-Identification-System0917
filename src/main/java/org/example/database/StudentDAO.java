package org.example.database;

import org.example.model.Student;

import java.sql.*;

public class StudentDAO {

    public static void createTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS students(
                student_id TEXT PRIMARY KEY,
                full_name TEXT NOT NULL,
                course TEXT NOT NULL
                );
                """;

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void insertStudent(Student student) {

        String sql = "INSERT INTO students(student_id, full_name, course) VALUES(?,?,?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getFullName());
            pstmt.setString(3, student.getCourse());

            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Student findStudent(String studentId) {

        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {

                return new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("course")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}