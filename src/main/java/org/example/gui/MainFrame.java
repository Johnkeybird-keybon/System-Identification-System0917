package org.example.gui;

import org.example.database.StudentDAO;
import org.example.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {

    private JTable studentTable;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Student Identification System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ── Green header ──────────────────────────────────────────────────────
        JLabel header = new JLabel("Student Identification System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setOpaque(true);
        header.setBackground(new Color(0, 153, 51));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 64));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ── Table ─────────────────────────────────────────────────────────────
        String[] columns = {"Student ID", "Full Name", "Course"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(36);
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(studentTable);

        // ── Buttons ───────────────────────────────────────────────────────────
        JButton addBtn    = new JButton("Add Student");
        JButton searchBtn = new JButton("Search Student");
        JButton editBtn   = new JButton("Edit Student");
        JButton deleteBtn = new JButton("Delete Student");
        JButton logoutBtn = new JButton("Log Out");

        for (JButton btn : new JButton[]{addBtn, searchBtn, editBtn, deleteBtn, logoutBtn}) {
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        buttonPanel.add(addBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(logoutBtn);

        // ── Layout ────────────────────────────────────────────────────────────
        setLayout(new BorderLayout(8, 8));
        add(header,      BorderLayout.NORTH);
        add(scrollPane,  BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // ── Button actions ────────────────────────────────────────────────────

        addBtn.addActionListener(e -> new AddStudentForm(this));

        // <-- FIXED LINE: pass this MainFrame so SearchStudentForm can refresh dashboard
        searchBtn.addActionListener(e -> new SearchStudentForm(this));

        editBtn.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                new EditStudentForm(id, this, false);
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to edit.", "No selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete student " + id + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        // Clean up image files before deleting record
                        Student s = StudentDAO.findStudent(id);
                        if (s != null) {
                            StudentDAO.deleteImageFile(s.getIdFront());
                            StudentDAO.deleteImageFile(s.getIdBack());
                        }
                        StudentDAO.deleteStudent(id);
                        loadStudents();
                        JOptionPane.showMessageDialog(this, "Student deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Failed to delete student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        loadStudents();
        setVisible(true);
    }

    /** Reloads all rows from the database into the table. */
    public void loadStudents() {
        tableModel.setRowCount(0);
        ArrayList<Student> students = StudentDAO.getAllStudents();
        if (students == null) return;
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getStudentId(), s.getFullName(), s.getCourse()});
        }
    }
}
