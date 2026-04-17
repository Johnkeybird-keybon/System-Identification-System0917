package org.example;

import org.example.database.StudentDAO;
import org.example.database.AdminDAO;
import org.example.gui.LoginForm;

public class Main {
    public static void main(String[] args) {
        StudentDAO.createTable();
        AdminDAO.createAdminTable();
        new LoginForm();
    }
}

// UCCadmin@gmail.com

// admin123
