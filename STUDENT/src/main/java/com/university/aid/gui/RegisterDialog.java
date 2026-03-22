package com.university.aid.gui;

import com.university.aid.dao.StudentDAO;
import com.university.aid.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RegisterDialog extends JDialog {

    private final StudentDAO studentDAO = new StudentDAO();

    private JTextField txtFirst, txtLast, txtEmail, txtMajor,
            txtGpa, txtIncome, txtCOA, txtUsername;
    private JPasswordField txtPassword, txtConfirm;
    private JLabel lblError;

    private static final Color BLUE = new Color(0x1565C0);
    private static final Color NAVY = new Color(0x0D2137);
    private static final Color TEXT_DARK = new Color(0x37474F);

    public RegisterDialog(Frame parent) {
        super(parent, "Student Registration", true);
        setSize(500, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("  New Student Registration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // Form panel
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 24, 16, 24));

        // First Name + Last Name
        JPanel nameRow = new JPanel(new GridLayout(1, 2, 12, 0));
        nameRow.setOpaque(false);
        nameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JPanel firstCol = col("First Name", txtFirst = tf());
        JPanel lastCol = col("Last Name", txtLast = tf());
        nameRow.add(firstCol);
        nameRow.add(lastCol);
        form.add(nameRow);
        form.add(Box.createVerticalStrut(10));

        // Email
        form.add(row("Email Address", txtEmail = tf()));
        form.add(Box.createVerticalStrut(10));

        // Major
        form.add(row("Major / Course  (e.g. Computer Science)", txtMajor = tf()));
        form.add(Box.createVerticalStrut(10));

        // GPA + Income
        JPanel gpaRow = new JPanel(new GridLayout(1, 2, 12, 0));
        gpaRow.setOpaque(false);
        gpaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        gpaRow.add(col("GPA  (0.0 to 4.0)", txtGpa = tf()));
        gpaRow.add(col("Family Income  ($)", txtIncome = tf()));
        form.add(gpaRow);
        form.add(Box.createVerticalStrut(10));

        // COA
        form.add(row("Cost of Attendance  ($)  e.g. 20000", txtCOA = tf()));
        form.add(Box.createVerticalStrut(10));

        // Username
        form.add(row("Username  (to login later)", txtUsername = tf()));
        form.add(Box.createVerticalStrut(10));

        // Password + Confirm
        JPanel passRow = new JPanel(new GridLayout(1, 2, 12, 0));
        passRow.setOpaque(false);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        txtConfirm = new JPasswordField();
        styleField(txtConfirm);
        passRow.add(col("Password", txtPassword));
        passRow.add(col("Confirm Password", txtConfirm));
        form.add(passRow);
        form.add(Box.createVerticalStrut(14));

        // Error label
        lblError = new JLabel(" ", SwingConstants.CENTER);
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblError.setForeground(new Color(0xC62828));
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(lblError);
        form.add(Box.createVerticalStrut(8));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCancel.addActionListener(e -> dispose());

        JButton btnRegister = new JButton("Register");
        btnRegister.setBackground(BLUE);
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRegister.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        btnRegister.addActionListener(e -> register());

        btnPanel.add(btnCancel);
        btnPanel.add(btnRegister);
        form.add(btnPanel);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel row(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        p.add(lbl(labelText), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel col(String labelText, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(lbl(labelText), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void register() {
        try {
            String first = txtFirst.getText().trim();
            String last = txtLast.getText().trim();
            String email = txtEmail.getText().trim();
            String major = txtMajor.getText().trim();
            String gpaStr = txtGpa.getText().trim();
            String incStr = txtIncome.getText().trim();
            String coaStr = txtCOA.getText().trim();
            String username = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword());
            String confirm = new String(txtConfirm.getPassword());

            if (first.isEmpty() || last.isEmpty() || email.isEmpty() || major.isEmpty()
                    || gpaStr.isEmpty() || incStr.isEmpty() || coaStr.isEmpty()
                    || username.isEmpty() || pass.isEmpty()) {
                lblError.setText("Please fill in all fields.");
                return;
            }

            if (!pass.equals(confirm)) {
                lblError.setText("Passwords do not match.");
                return;
            }

            if (studentDAO.usernameExists(username)) {
                lblError.setText("Username already taken. Choose another.");
                return;
            }

            double gpa = Double.parseDouble(gpaStr);
            if (gpa < 0 || gpa > 4.0) {
                lblError.setText("GPA must be between 0.0 and 4.0.");
                return;
            }

            Student s = new Student();
            s.setFirstName(first);
            s.setLastName(last);
            s.setEmail(email);
            s.setMajor(major);
            s.setGpa(gpa);
            s.setFamilyIncome(new BigDecimal(incStr));
            s.setCostOfAttendance(new BigDecimal(coaStr));
            s.setEnrollmentYear(LocalDate.now().getYear());
            s.setUsername(username);
            s.setPassword(pass);

            if (studentDAO.registerStudent(s)) {
                JOptionPane.showMessageDialog(this,
                        "Registration successful!\nLogin with:\nUsername: " + username,
                        "Registered!", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                lblError.setText("Registration failed. Please try again.");
            }
        } catch (NumberFormatException e) {
            lblError.setText("Invalid number — check GPA and Income fields.");
        }
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_DARK);
        return l;
    }

    private JTextField tf() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(0, 34));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }
}