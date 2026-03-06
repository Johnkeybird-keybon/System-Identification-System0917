package org.example.model;

public class Student {

    private String studentId;
    private String fullName;
    private String course;

    public Student(String studentId, String fullName, String course) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.course = course;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCourse() {
        return course;
    }
}