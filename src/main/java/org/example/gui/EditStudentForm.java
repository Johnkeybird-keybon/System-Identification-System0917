package org.example.gui;

import org.example.database.StudentDAO;
import org.example.model.Student;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class EditStudentForm extends JFrame {
    private final MainFrame mainFrame;
    private final JTextField idField;
    private final JTextField nameField;
    private final JComboBox<String> courseBox;
    private final JLabel frontPreview;
    private final JLabel backPreview;
    private String frontPath;
    private String backPath;
    private final String uploadsDir = "uploads";
    private final String thumbsDir  = "uploads/thumbs";
    private final boolean readOnly;

    public EditStudentForm(String studentId, MainFrame mainFrame, boolean readOnly) {
        this.mainFrame = mainFrame;
        this.readOnly  = readOnly;

        setTitle((readOnly ? "View" : "Edit") + " Student - " + studentId);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(920, 520));
        setLocationRelativeTo(null);

        // ── Green header ──────────────────────────────────────────────────────
        JLabel header = new JLabel(readOnly ? "View Student" : "Edit Student", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setOpaque(true);
        header.setBackground(new Color(0, 153, 51));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Root: left details + right uploads ───────────────────────────────
        JPanel root = new JPanel(new GridBagLayout());
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.BOTH;

        // Left – details
        JPanel details = new JPanel(new GridBagLayout());
        GridBagConstraints d = new GridBagConstraints();
        d.insets = new Insets(10, 10, 10, 10);
        d.gridx = 0; d.anchor = GridBagConstraints.WEST;
        d.fill = GridBagConstraints.HORIZONTAL; d.weightx = 1.0;

        d.gridy = 0; details.add(new JLabel("Student ID:"), d);

        idField = new JTextField();
        idField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        idField.setPreferredSize(new Dimension(360, 48));
        idField.setEditable(false);
        d.gridy = 1; details.add(idField, d);

        d.gridy = 2; details.add(new JLabel("Full Name:"), d);

        nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameField.setPreferredSize(new Dimension(360, 48));
        d.gridy = 3; details.add(nameField, d);

        d.gridy = 4; details.add(new JLabel("Course:"), d);

        String[] courses = {"BSCS", "BSIT", "BSIS", "BSEMC"};
        courseBox = new JComboBox<>(courses);
        courseBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        courseBox.setPreferredSize(new Dimension(360, 44));
        d.gridy = 5; details.add(courseBox, d);

        JButton saveBtn = new JButton(readOnly ? "Close" : "Save Changes");
        saveBtn.setBackground(new Color(0, 120, 63));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveBtn.setPreferredSize(new Dimension(220, 44));
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(saveBtn);
        d.gridy = 6; details.add(btnWrap, d);

        // Right – uploads
        JPanel uploads = new JPanel(new GridBagLayout());
        GridBagConstraints u = new GridBagConstraints();
        u.insets = new Insets(8, 8, 8, 8);
        u.gridx = 0; u.fill = GridBagConstraints.BOTH; u.weightx = 1.0;

        JLabel uploadsTitle = new JLabel("ID Images");
        uploadsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        u.gridy = 0; uploads.add(uploadsTitle, u);

        frontPreview = createImagePlaceholder("Front");
        u.gridy = 1; uploads.add(wrapWithLabel("Front", frontPreview), u);

        backPreview = createImagePlaceholder("Back");
        u.gridy = 2; uploads.add(wrapWithLabel("Back", backPreview), u);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.62; gbc.weighty = 1.0; root.add(details, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.38;                     root.add(uploads, gbc);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(root,   BorderLayout.CENTER);

        try {
            Files.createDirectories(Path.of(uploadsDir));
            Files.createDirectories(Path.of(thumbsDir));
        } catch (Exception ignored) {}

        // Load student data
        Student s = StudentDAO.findStudent(studentId);
        if (s != null) {
            idField.setText(s.getStudentId());
            nameField.setText(s.getFullName());
            courseBox.setSelectedItem(s.getCourse());
            frontPath = s.getIdFront();
            backPath  = s.getIdBack();
            setPreviewImage(frontPreview, createThumbPath(frontPath));
            setPreviewImage(backPreview,  createThumbPath(backPath));
        }

        // Read-only mode: disable editing
        if (readOnly) {
            nameField.setEditable(false);
            courseBox.setEnabled(false);
            frontPreview.setCursor(Cursor.getDefaultCursor());
            backPreview.setCursor(Cursor.getDefaultCursor());
        } else {
            frontPreview.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    String p = chooseAndSaveImage(idField.getText().trim());
                    if (p != null) { frontPath = p; setPreviewImage(frontPreview, createThumbPath(p)); }
                }
            });
            backPreview.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    String p = chooseAndSaveImage(idField.getText().trim());
                    if (p != null) { backPath = p; setPreviewImage(backPreview, createThumbPath(p)); }
                }
            });
        }

        saveBtn.addActionListener(e -> {
            if (readOnly) { dispose(); return; }
            String id     = idField.getText().trim();
            String name   = nameField.getText().trim();
            String course = (String) courseBox.getSelectedItem();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Full Name is required.", "Missing fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                StudentDAO.updateStudent(new Student(id, name, course, frontPath, backPath));
                if (mainFrame != null) mainFrame.loadStudents();
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to update student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        pack();
        setVisible(true);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JPanel wrapWithLabel(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(t, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JLabel createImagePlaceholder(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setPreferredSize(new Dimension(360, 200));
        lbl.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        lbl.setOpaque(true);
        lbl.setBackground(new Color(245, 245, 245));
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return lbl;
    }

    private String chooseAndSaveImage(String studentId) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select image");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        File selected = chooser.getSelectedFile();
        BufferedImage img;
        try { img = ImageIO.read(selected); } catch (IOException ex) { img = null; }
        if (img == null) { JOptionPane.showMessageDialog(this, "Please select a valid image file."); return null; }
        String lower = selected.getName().toLowerCase();
        String ext = "";
        int idx = lower.lastIndexOf('.');
        if (idx >= 0) ext = lower.substring(idx);
        String base = (studentId.isEmpty() ? "student" : studentId) + "_" + System.currentTimeMillis();
        Path dest = Path.of(uploadsDir, base + ext);
        try {
            try (InputStream in = new FileInputStream(selected);
                 OutputStream out = new FileOutputStream(dest.toFile())) {
                byte[] buf = new byte[8192]; int len;
                while ((len = in.read(buf)) != -1) out.write(buf, 0, len);
            }
            createThumbnail(dest, Path.of(thumbsDir, base + ".png"), 640, 360);
            return dest.toAbsolutePath().toString();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save image.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private String createThumbPath(String originalPath) {
        if (originalPath == null || originalPath.isBlank()) return null;
        String name = Path.of(originalPath).getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = (dot >= 0) ? name.substring(0, dot) : name;
        return Path.of(thumbsDir, base + ".png").toAbsolutePath().toString();
    }

    private void createThumbnail(Path src, Path dest, int maxW, int maxH) {
        try {
            BufferedImage img = ImageIO.read(src.toFile());
            if (img == null) return;
            int w = img.getWidth(), h = img.getHeight();
            double scale = Math.min((double) maxW / w, (double) maxH / h);
            if (scale > 1.0) scale = 1.0;
            int nw = Math.max(1, (int)(w * scale)), nh = Math.max(1, (int)(h * scale));
            Image scaled = img.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
            BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(scaled, 0, 0, null); g.dispose();
            ImageIO.write(out, "png", dest.toFile());
        } catch (Exception ignored) {}
    }

    private void setPreviewImage(JLabel label, String thumbPath) {
        try {
            if (thumbPath == null) return;
            BufferedImage img = ImageIO.read(Path.of(thumbPath).toFile());
            if (img == null) return;
            label.setIcon(new ImageIcon(img.getScaledInstance(label.getWidth(), label.getHeight(), Image.SCALE_SMOOTH)));
            label.setText("");
        } catch (Exception ignored) {}
    }
}