package org.example;

import org.example.database.StudentDAO;
import org.example.gui.MainFrame;

public class Main {

    public static void main(String[] args) {

        StudentDAO.createTable();

        new MainFrame();
    }
}