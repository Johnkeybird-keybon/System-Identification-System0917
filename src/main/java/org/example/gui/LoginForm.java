package org.example.gui;

import org.example.database.AdminDAO;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class LoginForm extends JFrame {
    private final JTextField emailField;
    private final JPasswordField passwordField;

    public LoginForm() {
        setTitle("Student Identification System - Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerSize(0);
        split.setResizeWeight(0.45);
        split.setContinuousLayout(true);
        split.setBorder(null);

        // Left branding
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(new Color(0, 120, 63));
        left.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        try (InputStream is = getClass().getResourceAsStream("/images/logo.png")) {
            if (is != null) {
                BufferedImage logo = ImageIO.read(is);
                int max = 180;
                Image scaled = logo.getScaledInstance(max, max, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(scaled));
                logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                brand.add(logoLabel);
            }
        } catch (Exception ignored) { }

        brand.add(Box.createRigidArea(new Dimension(0, 18)));
        JLabel title = new JLabel("Student Identification System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.add(title);
        brand.add(Box.createRigidArea(new Dimension(0, 8)));
        JLabel subtitle = new JLabel("Administrator Portal");
        subtitle.setForeground(new Color(220, 255, 230));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.add(subtitle);
        left.add(brand, BorderLayout.CENTER);

        // Right form
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcome.setForeground(new Color(34, 34, 34));
        gbc.gridy = 0;
        right.add(welcome, gbc);

        JLabel hint = new JLabel("Log in to your administrator account");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(100, 100, 100));
        gbc.gridy = 1;
        right.add(hint, gbc);

        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setPreferredSize(new Dimension(360, 38));
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,200)),
                BorderFactory.createEmptyBorder(6,8,6,8)
        ));
        emailField.setToolTipText("Enter your email");
        gbc.gridy = 2;
        right.add(emailField, gbc);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(360, 38));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,200)),
                BorderFactory.createEmptyBorder(6,8,6,8)
        ));
        passwordField.setToolTipText("Enter your password");
        gbc.gridy = 3;
        right.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0, 153, 51));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(360, 42));
        gbc.gridy = 4;
        right.add(loginBtn, gbc);

        // Clickable terms label (HTML styled)
        JLabel termsLink = new JLabel("<html><u><font color='#0077CC'>Terms of Service and Privacy Policy</font></u></html>");
        termsLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        termsLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = 5;
        right.add(termsLink, gbc);

        // Spacer
        gbc.gridy = 6;
        gbc.weighty = 1.0;
        right.add(Box.createVerticalGlue(), gbc);

        // Actions
        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());
        emailField.addActionListener(e -> attemptLogin());

        // Open modal with hardcoded terms when clicked
        termsLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showTermsDialog();
            }
        });

        split.setLeftComponent(left);
        split.setRightComponent(right);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(split, BorderLayout.CENTER);

        pack();
        int width = Math.max(1000, getWidth());
        setSize(width, Math.max(560, getHeight()));
        split.setDividerLocation((int)(getWidth() * 0.45));
        setVisible(true);
    }

    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password.", "Missing fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean ok = AdminDAO.validateAdmin(email, password);
        if (ok) {
            dispose();
            SwingUtilities.invokeLater(MainFrame::new);
        } else {
            JOptionPane.showMessageDialog(this, "Wrong credentials.", "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTermsDialog() {
        String terms = """
                Student Identification System - Administrator Terms and Conditions

                1. Confidentiality
                As an administrator, you are entrusted with access to sensitive student records and identification materials. You must not disclose, share, publish, or otherwise expose any student data, images, or personally identifiable information to unauthorized persons or external systems.

                2. Authorized Use
                Administrative access is granted solely for official duties related to student identification management. Use of admin credentials for personal, commercial, or non-official purposes is strictly prohibited.

                3. Data Handling
                Do not export, copy, or transmit student images or records outside the approved storage locations. If you must share data for legitimate operational reasons, obtain explicit authorization and follow institutional procedures.

                4. Security
                Keep your credentials secure. Do not share passwords or leave sessions unlocked. Report any suspected compromise immediately to the system owner.

                5. Consequences
                Violations of these terms may result in suspension of access, disciplinary action, and legal consequences under applicable privacy laws.

                By continuing, you acknowledge that you have read, understood, and agree to comply with these terms.
                """;

        JTextArea area = new JTextArea(terms);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(640, 360));

        JOptionPane.showMessageDialog(this, scroll, "Terms of Service and Privacy Policy", JOptionPane.PLAIN_MESSAGE);
    }
}
