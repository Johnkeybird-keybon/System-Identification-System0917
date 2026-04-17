package org.example.database;

import org.example.model.Student;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class StudentDAO {

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS students(" +
                "student_id TEXT PRIMARY KEY," +
                "full_name TEXT NOT NULL," +
                "course TEXT NOT NULL" +
                ")";
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            ensureImageColumns(conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void ensureImageColumns(Connection conn) {
        try {
            Set<String> cols = new HashSet<>();
            try (PreparedStatement p = conn.prepareStatement("PRAGMA table_info(students)");
                 ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    cols.add(rs.getString("name"));
                }
            }
            if (!cols.contains("id_front")) {
                try (PreparedStatement p = conn.prepareStatement("ALTER TABLE students ADD COLUMN id_front TEXT")) {
                    p.execute();
                }
            }
            if (!cols.contains("id_back")) {
                try (PreparedStatement p = conn.prepareStatement("ALTER TABLE students ADD COLUMN id_back TEXT")) {
                    p.execute();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean insertStudent(Student student) {
        String sql = "INSERT INTO students(student_id, full_name, course, id_front, id_back) VALUES(?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getFullName());
            pstmt.setString(3, student.getCourse());
            pstmt.setString(4, student.getIdFront());
            pstmt.setString(5, student.getIdBack());
            pstmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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
                        rs.getString("course"),
                        safeGetString(rs, "id_front"),
                        safeGetString(rs, "id_back")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static ArrayList<Student> getAllStudents() {
        ArrayList<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("course"),
                        safeGetString(rs, "id_front"),
                        safeGetString(rs, "id_back")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return students;
    }

    public static void updateStudent(Student student) {
        String sql = "UPDATE students SET full_name = ?, course = ?, id_front = ?, id_back = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getFullName());
            pstmt.setString(2, student.getCourse());
            pstmt.setString(3, student.getIdFront());
            pstmt.setString(4, student.getIdBack());
            pstmt.setString(5, student.getStudentId());
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteStudent(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteImageFile(String path) {
        if (path == null || path.isBlank()) return;
        try {
            Files.deleteIfExists(Path.of(path));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String safeGetString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException e) {
            return null;
        }
    }
}
