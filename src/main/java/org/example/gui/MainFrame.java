package org.example.gui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Student Identification System");
        setSize(400,200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton addBtn = new JButton("Add Student");
        JButton searchBtn = new JButton("Search Student");

        addBtn.addActionListener(e -> new AddStudentForm());
        searchBtn.addActionListener(e -> new SearchStudentForm());

        JPanel panel = new JPanel();
        panel.add(addBtn);
        panel.add(searchBtn);

        add(panel);

        setVisible(true);
    }
}