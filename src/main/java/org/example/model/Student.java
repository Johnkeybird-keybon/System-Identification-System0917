package org.example.model;

public class Student {
    private String studentId;
    private String fullName;
    private String course;
    private String idFront; // path to front image
    private String idBack;  // path to back image

    public Student(String studentId, String fullName, String course) {
        this(studentId, fullName, course, null, null);
    }

    public Student(String studentId, String fullName, String course, String idFront, String idBack) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.course = course;
        this.idFront = idFront;
        this.idBack = idBack;
    }

    public String getStudentId() { return studentId; }
    public String getFullName() { return fullName; }
    public String getCourse() { return course; }
    public String getIdFront() { return idFront; }
    public String getIdBack() { return idBack; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setCourse(String course) { this.course = course; }
    public void setIdFront(String idFront) { this.idFront = idFront; }
    public void setIdBack(String idBack) { this.idBack = idBack; }
}
