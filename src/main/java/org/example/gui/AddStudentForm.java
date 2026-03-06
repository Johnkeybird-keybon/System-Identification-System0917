package org.example.gui;

import org.example.database.StudentDAO;
import org.example.model.Student;

import javax.swing.*;

public class AddStudentForm extends JFrame {

    public AddStudentForm() {

        setTitle("Add Student");
        setSize(300,250);
        setLocationRelativeTo(null);

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField courseField = new JTextField();

        JButton saveBtn = new JButton("Save");

        saveBtn.addActionListener(e -> {

            String id = idField.getText();
            String name = nameField.getText();
            String course = courseField.getText();

            Student student = new Student(id,name,course);
            StudentDAO.insertStudent(student);

            JOptionPane.showMessageDialog(this,"Student Saved!");
        });

        setLayout(new BoxLayout(getContentPane(),BoxLayout.Y_AXIS));

        add(new JLabel("Student ID"));
        add(idField);

        add(new JLabel("Full Name"));
        add(nameField);

        add(new JLabel("Course"));
        add(courseField);

        add(saveBtn);

        setVisible(true);
    }
}