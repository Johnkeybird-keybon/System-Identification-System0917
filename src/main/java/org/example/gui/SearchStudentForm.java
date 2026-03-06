package org.example.gui;

import org.example.database.StudentDAO;
import org.example.model.Student;

import javax.swing.*;

public class SearchStudentForm extends JFrame {

    public SearchStudentForm(){

        setTitle("Search Student");
        setSize(300,200);
        setLocationRelativeTo(null);

        JTextField idField = new JTextField();
        JButton searchBtn = new JButton("Search");

        JLabel result = new JLabel("");

        searchBtn.addActionListener(e -> {

            String id = idField.getText();

            Student student = StudentDAO.findStudent(id);

            if(student != null){

                result.setText(student.getFullName() + " - " + student.getCourse());

            }else{

                result.setText("Student Not Found");

            }
        });

        setLayout(new BoxLayout(getContentPane(),BoxLayout.Y_AXIS));

        add(new JLabel("Enter Student ID"));
        add(idField);
        add(searchBtn);
        add(result);

        setVisible(true);
    }
}