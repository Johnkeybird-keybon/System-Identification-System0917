package org.example.gui;

import org.example.database.StudentDAO;
import org.example.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SearchStudentForm extends JFrame {
    private final DefaultTableModel tableModel;
    private final JTable resultsTable;
    private final JTextField searchField;
    private final MainFrame parent; // dashboard reference

    // Accept MainFrame so we can refresh it after delete/edit
    public SearchStudentForm(MainFrame parent) {
        this.parent = parent;

        setTitle("Search Students");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ── Green header ──────────────────────────────────────────────────────
        JLabel header = new JLabel("Search Students", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setOpaque(true);
        header.setBackground(new Color(0, 153, 51));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 56));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ── Search bar ────────────────────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Search by ID, name or course");
        top.add(new JLabel("Search:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"Student ID", "Full Name", "Course"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(36);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(resultsTable);

        // ── Buttons ───────────────────────────────────────────────────────────
        JButton viewBtn   = new JButton("View");
        JButton editBtn   = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton closeBtn  = new JButton("Close");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnPanel.add(viewBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(closeBtn);

        // ── Layout ────────────────────────────────────────────────────────────
        setLayout(new BorderLayout(8, 8));
        add(header,   BorderLayout.NORTH);
        add(top,      BorderLayout.PAGE_START);
        add(scroll,   BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // ── Actions ───────────────────────────────────────────────────────────
        searchField.addActionListener(e -> doSearch());

        viewBtn.addActionListener(e -> {
            int row = resultsTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                new EditStudentForm(id, parent, true); // read-only view, pass parent
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to view.", "No selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        editBtn.addActionListener(e -> {
            int row = resultsTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                EditStudentForm form = new EditStudentForm(id, parent, false);
                // refresh search results and dashboard when edit window closes
                form.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override public void windowClosed(java.awt.event.WindowEvent we) {
                        doSearch();
                        if (parent != null) parent.loadStudents();
                    }
                });
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to edit.", "No selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = resultsTable.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        // attempt to remove associated image files if DAO provides helpers
                        Student s = StudentDAO.findStudent(id);
                        if (s != null) {
                            try { StudentDAO.deleteImageFile(s.getIdFront()); } catch (Exception ignored) {}
                            try { StudentDAO.deleteImageFile(s.getIdBack()); } catch (Exception ignored) {}
                        }
                        StudentDAO.deleteStudent(id);

                        // refresh search table and main dashboard without changing UI
                        doSearch();
                        if (parent != null) parent.loadStudents();

                        JOptionPane.showMessageDialog(this, "Student deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Failed to delete: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a student to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        closeBtn.addActionListener(e -> dispose());

        doSearch();   // load all on open
        setVisible(true);
    }

    private void doSearch() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        ArrayList<Student> students = StudentDAO.getAllStudents();
        if (students == null) return;
        for (Student s : students) {
            if (q.isEmpty()
                    || s.getStudentId().toLowerCase().contains(q)
                    || s.getFullName().toLowerCase().contains(q)
                    || s.getCourse().toLowerCase().contains(q)) {
                tableModel.addRow(new Object[]{s.getStudentId(), s.getFullName(), s.getCourse()});
            }
        }
    }
}
