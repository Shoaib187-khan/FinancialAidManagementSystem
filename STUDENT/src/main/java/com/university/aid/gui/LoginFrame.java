package com.university.aid.gui;

import com.university.aid.dao.StudentDAO;
import com.university.aid.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Login Frame — first screen shown on launch.
 * User selects ADMIN or STUDENT role, then enters credentials.
 */
public class LoginFrame extends JFrame {

    private static final Color NAVY = new Color(0x0D2137);
    private static final Color BLUE = new Color(0x1565C0);
    private static final Color LIGHT_BLUE = new Color(0x1E88E5);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT_GRAY = new Color(0xF0F4F8);
    private static final Color TEXT_GRAY = new Color(0x546E7A);

    private String selectedRole = "STUDENT"; // default
    private JButton btnStudent, btnAdmin;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;

    private final StudentDAO studentDAO = new StudentDAO();

    public LoginFrame() {
        setTitle("Student Financial Aid Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        // Round corners
        setShape(new RoundRectangle2D.Double(0, 0, 480, 600, 30, 30));

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, NAVY, 0, getHeight(), new Color(0x1A3A5C));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(new EmptyBorder(0, 0, 0, 0));

        // ── Header ──────────────────────────────────────────────
        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(480, 180));

        // Drag to move window
        MouseAdapter drag = new MouseAdapter() {
            Point start;

            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
            }

            public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);

        GridBagConstraints hgbc = new GridBagConstraints();
        hgbc.gridx = 0;
        hgbc.gridy = 0;
        hgbc.insets = new Insets(20, 0, 4, 0);

        // University logo icon (text-based)
        JLabel logo = new JLabel("🎓", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        header.add(logo, hgbc);

        hgbc.gridy = 1;
        hgbc.insets = new Insets(0, 0, 2, 0);
        JLabel title = new JLabel("STATE UNIVERSITY", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(WHITE);
        header.add(title, hgbc);

        hgbc.gridy = 2;
        hgbc.insets = new Insets(0, 0, 0, 0);
        JLabel subtitle = new JLabel("Financial Aid Management System", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(0xAAC4E0));
        header.add(subtitle, hgbc);

        // ── Body Card ────────────────────────────────────────────
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 360));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1;

        // Role selector label
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 6, 20);
        JLabel lblRole = new JLabel("Select Your Role", SwingConstants.CENTER);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRole.setForeground(TEXT_GRAY);
        card.add(lblRole, gbc);

        // Role buttons
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 14, 20);
        JPanel rolePanel = new JPanel(new GridLayout(1, 2, 12, 0));
        rolePanel.setOpaque(false);

        btnStudent = createRoleButton("👤  Student", true);
        btnAdmin = createRoleButton("🛡  Admin", false);

        btnStudent.addActionListener(e -> selectRole("STUDENT"));
        btnAdmin.addActionListener(e -> selectRole("ADMIN"));

        rolePanel.add(btnStudent);
        rolePanel.add(btnAdmin);
        card.add(rolePanel, gbc);

        // Username
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 20, 4, 20);
        card.add(buildFieldLabel("Username"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 20, 8, 20);
        txtUsername = buildTextField("Enter your username");
        card.add(txtUsername, gbc);

        // Password
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 20, 4, 20);
        card.add(buildFieldLabel("Password"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 20, 8, 20);
        txtPassword = new JPasswordField();
        styleTextField(txtPassword);
        card.add(txtPassword, gbc);

        // Error label
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 20, 4, 20);
        lblError = new JLabel(" ", SwingConstants.CENTER);
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblError.setForeground(new Color(0xC62828));
        card.add(lblError, gbc);

        // Login button
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 20, 10, 20);
        JButton btnLogin = new JButton("LOGIN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? LIGHT_BLUE : BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(0, 44));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> handleLogin());
        card.add(btnLogin, gbc);

        // Register link
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 20, 16, 20);
        JPanel regPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regPanel.setOpaque(false);
        JLabel regLbl = new JLabel("New student?");
        regLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        regLbl.setForeground(TEXT_GRAY);
        JButton btnReg = new JButton("Register here");
        btnReg.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnReg.setForeground(BLUE);
        btnReg.setBorderPainted(false);
        btnReg.setContentAreaFilled(false);
        btnReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReg.addActionListener(e -> openRegister());
        regPanel.add(regLbl);
        regPanel.add(btnReg);
        card.add(regPanel, gbc);

        // Close button
        JButton btnClose = new JButton("✕");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.setForeground(new Color(0xAAC4E0));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        topBar.setOpaque(false);
        topBar.add(btnClose);

        // Assemble
        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.add(card);

        root.add(topBar, BorderLayout.NORTH);
        root.add(header, BorderLayout.CENTER); // push header to top area

        JPanel southArea = new JPanel(new BorderLayout());
        southArea.setOpaque(false);
        southArea.add(cardWrapper, BorderLayout.CENTER);

        // Stack header + card vertically
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(header, BorderLayout.NORTH);
        main.add(cardWrapper, BorderLayout.CENTER);

        root.add(main, BorderLayout.CENTER);

        // Enter key triggers login
        txtPassword.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    handleLogin();
            }
        });

        setContentPane(root);
    }

    private JButton createRoleButton(String text, boolean selected) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean sel = text.contains(selectedRole.equals("STUDENT") ? "Student" : "Admin");
                g2.setColor(sel ? BLUE : LIGHT_GRAY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (sel) {
                    g2.setColor(new Color(0x1565C0, true));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(selected ? WHITE : TEXT_GRAY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void selectRole(String role) {
        selectedRole = role;
        btnStudent.setForeground(role.equals("STUDENT") ? WHITE : TEXT_GRAY);
        btnAdmin.setForeground(role.equals("ADMIN") ? WHITE : TEXT_GRAY);
        btnStudent.repaint();
        btnAdmin.repaint();
        lblError.setText(" ");
    }

    private JLabel buildFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(0x37474F));
        return l;
    }

    private JTextField buildTextField(String placeholder) {
        JTextField tf = new JTextField();
        styleTextField(tf);
        return tf;
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        tf.setBackground(new Color(0xFAFAFA));
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter username and password.");
            return;
        }

        if (selectedRole.equals("ADMIN")) {
            // Verify admin credentials from database
            com.university.aid.dao.AdminDAO adminDAO = new com.university.aid.dao.AdminDAO();
            if (adminDAO.login(username, password) != null) {
                dispose();
                new AdminMainFrame().setVisible(true);
            } else {
                lblError.setText("Invalid admin credentials.");
            }
        } else {
            Student student = studentDAO.login(username, password);
            if (student != null) {
                dispose();
                new StudentMainFrame(student).setVisible(true);
            } else {
                lblError.setText("Invalid username or password.");
            }
        }
    }

    private void openRegister() {
        new RegisterDialog(this).setVisible(true);
    }
}