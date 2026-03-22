package com.university.aid.gui;

import com.university.aid.dao.*;
import com.university.aid.model.*;
import com.university.aid.service.EligibilityService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StudentMainFrame extends JFrame {

    // ── Colours ──────────────────────────────────────────────────
    private static final Color BG = new Color(0xF0F4FF);
    private static final Color SIDEBAR = new Color(0x0A1628);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color ACCENT = new Color(0x1A56DB);
    private static final Color BTN_GREEN = new Color(0x057A55);
    private static final Color BTN_RED = new Color(0xC81E1E);
    private static final Color BTN_GOLD = new Color(0xC27803);
    private static final Color BTN_PURPLE = new Color(0x6C2BD9);
    private static final Color BTN_TEAL = new Color(0x0694A2);
    private static final Color TEXT_DARK = new Color(0x111928);
    private static final Color TEXT_GRAY = new Color(0x6B7280);
    private static final Color BORDER = new Color(0xE5E7EB);

    // ── DAOs ─────────────────────────────────────────────────────
    private final Student student;
    private final AwardDAO awardDAO = new AwardDAO();
    private final AidProgramDAO programDAO = new AidProgramDAO();
    private final DocumentDAO docDAO = new DocumentDAO();
    private final EligibilityService eligSvc = new EligibilityService();

    // ── State ────────────────────────────────────────────────────
    private JPanel content;
    private CardLayout cards;
    private JLabel clockLbl;
    private JButton activeBtn;

    public StudentMainFrame(Student student) {
        this.student = student;
        setTitle("FinAid Portal — " + student.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        startClock();
    }

    // ── Header ───────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 62));
        h.setBorder(new MatteBorder(0, 0, 2, 0, new Color(0xDEE9FF)));
        JLabel title = new JLabel("  🎓  Student Financial Aid Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 15));
        right.setOpaque(false);
        clockLbl = new JLabel();
        clockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clockLbl.setForeground(TEXT_GRAY);
        JLabel badge = new JLabel("  👤  " + student.getFullName() + "  ");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setForeground(BTN_GOLD);
        badge.setBackground(new Color(0xFFFBEB));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createLineBorder(new Color(0xFDE68A), 1, true));
        right.add(clockLbl);
        right.add(badge);
        h.add(title, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // ── Sidebar ──────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(SIDEBAR);
        sb.setPreferredSize(new Dimension(230, 0));
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 20));
        logo.setOpaque(false);
        logo.setMaximumSize(new Dimension(230, 72));
        JLabel ico = new JLabel("🎓");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JPanel lt = new JPanel(new GridLayout(2, 1, 0, 2));
        lt.setOpaque(false);
        JLabel l1 = new JLabel("FinAid Portal");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("ID: " + student.getStudentId());
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l2.setForeground(new Color(0x8899BB));
        lt.add(l1);
        lt.add(l2);
        logo.add(ico);
        logo.add(lt);
        sb.add(logo);
        sb.add(sbDiv());
        JButton[] btns = {
                sbBtn("📊", "My Dashboard", "dash"),
                sbBtn("📝", "Apply for Aid", "apply"),
                sbBtn("🏆", "My Awards", "awards"),
                sbBtn("📁", "My Documents", "docs"),
                sbBtn("🎯", "All Programs", "programs")
        };
        sb.add(Box.createVerticalStrut(8));
        for (JButton b : btns)
            sb.add(b);
        sb.add(Box.createVerticalGlue());
        sb.add(sbDiv());
        JButton logout = new JButton("  🚪  Logout");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logout.setForeground(new Color(0xFF8080));
        logout.setBackground(SIDEBAR);
        logout.setBorderPainted(false);
        logout.setFocusPainted(false);
        logout.setContentAreaFilled(true);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setMaximumSize(new Dimension(230, 46));
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sb.add(logout);
        sb.add(Box.createVerticalStrut(12));
        activeBtn = btns[0];
        setSbActive(btns[0]);
        return sb;
    }

    private JButton sbBtn(String icon, String label, String card) {
        JButton b = new JButton("  " + icon + "   " + label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (this == activeBtn) {
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(8, 3, getWidth() - 16, getHeight() - 6, 10, 10);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0x1E2D4A));
                    g2.fillRoundRect(8, 3, getWidth() - 16, getHeight() - 6, 10, 10);
                }
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(new Color(0xA0B4CC));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(230, 46));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            setSbActive(b);
            cards.show(content, card);
        });
        return b;
    }

    private void setSbActive(JButton b) {
        if (activeBtn != null) {
            activeBtn.setForeground(new Color(0xA0B4CC));
            activeBtn.repaint();
        }
        activeBtn = b;
        b.setForeground(Color.WHITE);
        b.repaint();
    }

    private JSeparator sbDiv() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0x1A2B45));
        s.setMaximumSize(new Dimension(230, 1));
        return s;
    }

    // ── Content ──────────────────────────────────────────────────
    private JPanel buildContent() {
        cards = new CardLayout();
        content = new JPanel(cards);
        content.setBackground(BG);
        content.add(buildDash(), "dash");
        content.add(buildApply(), "apply");
        content.add(buildAwards(), "awards");
        content.add(buildDocs(), "docs");
        content.add(buildPrograms(), "programs");
        cards.show(content, "dash");
        return content;
    }

    // ════════════════════════════════════════════════════
    // DASHBOARD
    // ════════════════════════════════════════════════════
    private JPanel buildDash() {
        JPanel p = page();

        // Profile hero
        JPanel hero = new JPanel(new BorderLayout(20, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x1E3A8A), getWidth(), 0, new Color(0x4338CA));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
        };
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(22, 28, 22, 28));
        hero.setPreferredSize(new Dimension(0, 108));
        JLabel av = new JLabel("👤");
        av.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 6));
        info.setOpaque(false);
        JLabel nm = new JLabel(student.getFullName());
        nm.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nm.setForeground(Color.WHITE);
        JLabel mt = new JLabel("ID: " + student.getStudentId() + "   •   " + student.getMajor() + "   •   GPA: "
                + String.format("%.2f", student.getGpa()) + "   •   Enrolled: " + student.getEnrollmentYear());
        mt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mt.setForeground(new Color(0xBFDBFE));
        info.add(nm);
        info.add(mt);
        String year = LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1);
        BigDecimal awarded = awardDAO.getTotalAwardedToStudent(student.getStudentId(), year);
        BigDecimal remain = student.getCostOfAttendance().subtract(awarded).max(BigDecimal.ZERO);
        int pct = student.getCostOfAttendance().compareTo(BigDecimal.ZERO) > 0
                ? awarded.divide(student.getCostOfAttendance(), 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).intValue()
                : 0;
        JPanel coa = new JPanel(new GridLayout(3, 1, 0, 4));
        coa.setOpaque(false);
        JLabel coaLbl = new JLabel("Cost of Attendance", SwingConstants.RIGHT);
        coaLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        coaLbl.setForeground(new Color(0xBFDBFE));
        JLabel coaVal = new JLabel("$" + student.getCostOfAttendance(), SwingConstants.RIGHT);
        coaVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        coaVal.setForeground(new Color(0xFBBF24));
        JProgressBar pb = new JProgressBar(0, 100);
        pb.setValue(pct);
        pb.setStringPainted(true);
        pb.setString(pct + "% covered");
        pb.setFont(new Font("Segoe UI", Font.BOLD, 10));
        pb.setBackground(new Color(0x3730A3));
        pb.setForeground(new Color(0x34D399));
        coa.add(coaLbl);
        coa.add(coaVal);
        coa.add(pb);
        hero.add(av, BorderLayout.WEST);
        hero.add(info, BorderLayout.CENTER);
        hero.add(coa, BorderLayout.EAST);

        // Stat cards
        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.setPreferredSize(new Dimension(0, 106));
        kpis.add(kpiCard("📋  My Applications",
                String.valueOf(awardDAO.getAwardsByStudent(student.getStudentId()).size()), "Total submitted", ACCENT));
        kpis.add(kpiCard("✅  Total Awarded", "$" + awarded.setScale(0, RoundingMode.HALF_UP), "This year", BTN_GREEN));
        kpis.add(kpiCard("💳  Remaining COA", "$" + remain.setScale(0, RoundingMode.HALF_UP), "Can still receive",
                BTN_GOLD));
        kpis.add(kpiCard("📁  Docs Uploaded",
                String.valueOf(docDAO.getDocumentsByStudent(student.getStudentId()).size()), "Supporting docs",
                BTN_PURPLE));

        // Quick nav buttons
        JPanel qb = new JPanel(new GridLayout(1, 3, 14, 0));
        qb.setOpaque(false);
        qb.setPreferredSize(new Dimension(0, 58));
        qb.add(actionBtn("📝  APPLY FOR SCHOLARSHIP", "Go to scholarship application page", BTN_GREEN, e -> {
            setSbActive(findBtn(1));
            cards.show(content, "apply");
        }));
        qb.add(actionBtn("📁  UPLOAD MY DOCUMENTS", "Go to document upload page", BTN_PURPLE, e -> {
            setSbActive(findBtn(3));
            cards.show(content, "docs");
        }));
        qb.add(actionBtn("🏆  VIEW MY AWARDS", "See all my awards and status", ACCENT, e -> {
            setSbActive(findBtn(2));
            cards.show(content, "awards");
        }));

        // Awards preview table
        String[] cols = { "Program", "Amount", "Status", "Fall", "Spring", "Year" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Award a : awardDAO.getAwardsByStudent(student.getStudentId()))
            dm.addRow(new Object[] { a.getProgramName(), "$" + a.getAwardAmount(), a.getStatus(),
                    "$" + a.getFallDisbursement(), "$" + a.getSpringDisbursement(), a.getAcademicYear() });
        JTable t = styledTable(dm);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);

        JPanel disbNote = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        disbNote.setBackground(new Color(0xEFF6FF));
        disbNote.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        JLabel nl = new JLabel("📅  Fall disbursement: September   |   Spring disbursement: January");
        nl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nl.setForeground(ACCENT);
        disbNote.add(nl);

        JPanel tWrap = new JPanel(new BorderLayout());
        tWrap.setBackground(CARD_BG);
        tWrap.setBorder(BorderFactory.createLineBorder(BORDER));
        JPanel th = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 9));
        th.setBackground(CARD_BG);
        th.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        JLabel tl = new JLabel("🏆  My Financial Aid Awards");
        tl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tl.setForeground(TEXT_DARK);
        th.add(tl);
        tWrap.add(th, BorderLayout.NORTH);
        tWrap.add(sp, BorderLayout.CENTER);
        tWrap.add(disbNote, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(hero, BorderLayout.NORTH);
        top.add(kpis, BorderLayout.SOUTH);
        JPanel mid = new JPanel(new BorderLayout(0, 14));
        mid.setOpaque(false);
        mid.setBorder(new EmptyBorder(14, 0, 14, 0));
        mid.add(qb, BorderLayout.NORTH);
        mid.add(tWrap, BorderLayout.CENTER);

        p.add(top, BorderLayout.NORTH);
        p.add(mid, BorderLayout.CENTER);
        return p;
    }

    private JButton findBtn(int i) {
        return activeBtn;
    } // fallback

    // ════════════════════════════════════════════════════
    // APPLY FOR AID
    // ════════════════════════════════════════════════════
    private JPanel buildApply() {
        JPanel p = page();

        // Step banner
        JPanel steps = howToBanner(
                "🔢  STEPS TO APPLY:   1️⃣ Click ⚡ AUTO-SCREEN to see programs you qualify for   →   2️⃣ Select a program from the dropdown   →   3️⃣ Click 🔍 CHECK ELIGIBILITY   →   4️⃣ If eligible, click ✅ SUBMIT APPLICATION");
        p.add(steps, BorderLayout.NORTH);

        // Auto-screen card
        JPanel asCard = new JPanel(new BorderLayout(16, 0));
        asCard.setBackground(new Color(0xF0FDF4));
        asCard.setBorder(new CompoundBorder(BorderFactory.createLineBorder(new Color(0x86EFAC), 2, true),
                new EmptyBorder(16, 20, 16, 20)));
        asCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel asl = new JLabel(
                "⚡  Auto-Screen: One click to see ALL programs you automatically qualify for based on your GPA, income and major.");
        asl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        asl.setForeground(new Color(0x065F46));
        JButton asBtnLocal = actionBtn("⚡  AUTO-SCREEN ME NOW", "Click to instantly see all programs you qualify for",
                BTN_GREEN, e -> autoScreen());
        asCard.add(asl, BorderLayout.CENTER);
        asCard.add(asBtnLocal, BorderLayout.EAST);

        // Application form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createLineBorder(BORDER));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 16, 12, 16);
        g.fill = GridBagConstraints.HORIZONTAL;

        // Form title
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        JLabel ftitle = new JLabel("📝  Submit Your Application");
        ftitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        ftitle.setForeground(TEXT_DARK);
        form.add(ftitle, g);

        // Step 1
        g.gridy = 1;
        g.gridwidth = 2;
        JPanel s1 = stepHeader("Step 1", "Select the program you want to apply for");
        form.add(s1, g);

        g.gridy = 2;
        g.gridwidth = 1;
        g.gridx = 0;
        g.weightx = 0;
        form.add(boldLbl("Program:"), g);
        JComboBox<AidProgram> cbProg = new JComboBox<>();
        cbProg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbProg.setPreferredSize(new Dimension(0, 36));
        programDAO.getAllPrograms().forEach(cbProg::addItem);
        g.gridx = 1;
        g.weightx = 1;
        form.add(cbProg, g);

        // Step 2
        g.gridy = 3;
        g.gridx = 0;
        g.gridwidth = 2;
        g.weightx = 0;
        form.add(stepHeader("Step 2", "Check if you qualify"), g);

        JTextArea result = new JTextArea(4, 50);
        result.setEditable(false);
        result.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        result.setBackground(new Color(0xF9FAFB));
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        result.setText("← Select a program above, then click the blue CHECK ELIGIBILITY button below.");
        g.gridy = 4;
        form.add(new JScrollPane(result), g);

        JButton btnCheck = actionBtn("🔍  CHECK ELIGIBILITY", "Check if you meet the requirements for this program",
                ACCENT, null);
        JButton btnApply = actionBtn("✅  SUBMIT APPLICATION",
                "Apply for this scholarship — only available if you are eligible", BTN_GREEN, null);
        btnApply.setEnabled(false);
        btnApply.setToolTipText("First check your eligibility using the blue button above");

        btnCheck.addActionListener(e -> {
            AidProgram prog = (AidProgram) cbProg.getSelectedItem();
            if (prog == null)
                return;
            EligibilityService.CheckResult cr = eligSvc.checkEligibility(student, prog);
            result.setText(cr.message);
            boolean ok = cr.result == EligibilityService.EligibilityResult.ELIGIBLE;
            btnApply.setEnabled(ok);
            result.setForeground(ok ? BTN_GREEN : BTN_RED);
            result.setBackground(ok ? new Color(0xF0FDF4) : new Color(0xFFF5F5));
        });

        btnApply.addActionListener(e -> {
            AidProgram prog = (AidProgram) cbProg.getSelectedItem();
            if (prog == null)
                return;
            int id = eligSvc.applyForAid(student.getStudentId(), prog.getProgramId());
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "✅  Application submitted successfully!\n\nAward ID: #" + id
                        + "\nStatus: Applied\n\nAn admin will review your application soon.\nYou can track it in the 🏆 My Awards tab.",
                        "Application Submitted!", JOptionPane.INFORMATION_MESSAGE);
                btnApply.setEnabled(false);
                result.setText(
                        "✅ Application submitted! Award ID: #" + id + "\nGo to 'My Awards' tab to track the status.");
            } else {
                JOptionPane.showMessageDialog(this, "❌ Application failed. Please re-check eligibility first.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Step 3 label
        g.gridy = 5;
        form.add(stepHeader("Step 3", "Click the buttons below"), g);

        g.gridy = 6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnCheck);
        btnRow.add(btnApply);
        form.add(btnRow, g);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 0, 0, 0));
        body.add(asCard, BorderLayout.NORTH);
        body.add(form, BorderLayout.CENTER);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    // ════════════════════════════════════════════════════
    // MY AWARDS
    // ════════════════════════════════════════════════════
    private JPanel buildAwards() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  Your award applications and their current status are shown below. Status moves: Applied → Eligible → Approved → Pending Disbursement → Applied to Account"),
                BorderLayout.NORTH);
        String[] cols = { "Award #", "Program", "Amount", "Fall", "Spring", "Status", "Year", "Applied", "Disbursed" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Award a : awardDAO.getAwardsByStudent(student.getStudentId()))
            dm.addRow(new Object[] { "#" + a.getAwardId(), a.getProgramName(), "$" + a.getAwardAmount(),
                    "$" + a.getFallDisbursement(), "$" + a.getSpringDisbursement(), a.getStatus(), a.getAcademicYear(),
                    a.getApplicationDate(), a.getDisbursementDate() != null ? a.getDisbursementDate() : "Pending" });
        JTable t = styledTable(dm);
        // Status colour renderer
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r,
                    int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                if (!sel && c == 5) {
                    String st = v.toString();
                    switch (st) {
                        case "Applied to Account":
                            comp.setBackground(new Color(0xD1FAE5));
                            comp.setForeground(BTN_GREEN);
                            break;
                        case "Approved":
                            comp.setBackground(new Color(0xDBEAFE));
                            comp.setForeground(ACCENT);
                            break;
                        case "Rejected":
                            comp.setBackground(new Color(0xFEE2E2));
                            comp.setForeground(BTN_RED);
                            break;
                        case "Pending Disbursement":
                            comp.setBackground(new Color(0xFEF3C7));
                            comp.setForeground(BTN_GOLD);
                            break;
                        default:
                            comp.setBackground(Color.WHITE);
                            comp.setForeground(TEXT_DARK);
                    }
                } else if (!sel) {
                    comp.setBackground(Color.WHITE);
                    comp.setForeground(TEXT_DARK);
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return comp;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CARD_BG);
        wrap.setBorder(BorderFactory.createLineBorder(BORDER));
        wrap.add(sp, BorderLayout.CENTER);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ════════════════════════════════════════════════════
    // MY DOCUMENTS — super clear step-by-step
    // ════════════════════════════════════════════════════
    private JPanel buildDocs() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  HOW TO UPLOAD:  1️⃣ Choose document type  →  2️⃣ Click 📂 BROWSE to pick your file (PDF, JPG, PNG only, max 5MB)  →  3️⃣ Click 📤 UPLOAD — Admin will be able to see all your files!"),
                BorderLayout.NORTH);

        // Upload card — BIG and clear
        JPanel uc = new JPanel(new GridBagLayout());
        uc.setBackground(CARD_BG);
        uc.setBorder(BorderFactory.createLineBorder(BORDER));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 14, 10, 14);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 4;
        JLabel uh = new JLabel("📤  Upload Your Supporting Documents Here");
        uh.setFont(new Font("Segoe UI", Font.BOLD, 16));
        uh.setForeground(TEXT_DARK);
        uc.add(uh, g);

        // Step 1 — doc type
        g.gridy = 1;
        g.gridwidth = 4;
        uc.add(stepHeader("Step 1", "Choose what type of document you are uploading"), g);
        g.gridy = 2;
        g.gridwidth = 1;
        g.gridx = 0;
        g.weightx = 0;
        uc.add(boldLbl("Document Type:"), g);
        JComboBox<String> cbType = new JComboBox<>(
                new String[] { "Income Proof", "ID / Memo", "Bank Statement", "School Certificate", "Other" });
        cbType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbType.setPreferredSize(new Dimension(0, 36));
        g.gridx = 1;
        g.weightx = 1;
        g.gridwidth = 3;
        uc.add(cbType, g);

        // Step 2 — browse
        g.gridy = 3;
        g.gridx = 0;
        g.gridwidth = 4;
        g.weightx = 0;
        uc.add(stepHeader("Step 2", "Click BROWSE to select your file from your computer"), g);
        g.gridy = 4;
        g.gridx = 0;
        g.gridwidth = 1;
        g.weightx = 0;
        uc.add(boldLbl("Selected File:"), g);

        JTextField tfFile = new JTextField("No file chosen yet — click BROWSE →");
        tfFile.setEditable(false);
        tfFile.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfFile.setBackground(new Color(0xF9FAFB));
        tfFile.setPreferredSize(new Dimension(0, 36));
        g.gridx = 1;
        g.weightx = 1;
        g.gridwidth = 2;
        uc.add(tfFile, g);

        final File[] picked = { null };
        JButton btnBrowse = actionBtn("📂  BROWSE FOR FILE", "Click to open file picker and choose your document",
                BTN_TEAL, e -> {
                    JFileChooser fc = new JFileChooser();
                    fc.setDialogTitle("Choose a PDF, JPG, or PNG file");
                    fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                            "PDF or Image (*.pdf, *.jpg, *.jpeg, *.png)", "pdf", "jpg", "jpeg", "png"));
                    fc.setPreferredSize(new Dimension(700, 500));
                    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                        picked[0] = fc.getSelectedFile();
                        tfFile.setText("✅  " + picked[0].getName() + " ("
                                + String.format("%.1f", picked[0].length() / 1024.0) + " KB)");
                    }
                });
        g.gridx = 3;
        g.weightx = 0;
        g.gridwidth = 1;
        uc.add(btnBrowse, g);

        // Step 3 — upload
        g.gridy = 5;
        g.gridx = 0;
        g.gridwidth = 4;
        g.weightx = 0;
        uc.add(stepHeader("Step 3", "Click UPLOAD to send your document to the system"), g);

        JLabel uploadStatus = new JLabel(" ");
        uploadStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.gridy = 6;
        uc.add(uploadStatus, g);

        JButton btnUpload = actionBtn("📤  UPLOAD DOCUMENT NOW", "Click to upload the selected file to the system",
                BTN_GREEN, e -> {
                    if (picked[0] == null) {
                        uploadStatus.setText("⚠  Please click BROWSE first and choose a file!");
                        uploadStatus.setForeground(BTN_RED);
                        return;
                    }
                    String fn = picked[0].getName().toLowerCase();
                    if (!fn.endsWith(".pdf") && !fn.endsWith(".jpg") && !fn.endsWith(".jpeg") && !fn.endsWith(".png")) {
                        uploadStatus.setText("⚠  Only PDF, JPG, PNG files are accepted!");
                        uploadStatus.setForeground(BTN_RED);
                        return;
                    }
                    if (picked[0].length() > 5 * 1024 * 1024) {
                        uploadStatus.setText("⚠  File is too large! Maximum size is 5MB.");
                        uploadStatus.setForeground(BTN_RED);
                        return;
                    }
                    try {
                        byte[] data = Files.readAllBytes(picked[0].toPath());
                        String ftype = fn.endsWith(".pdf") ? "pdf" : "image";
                        if (docDAO.uploadDocument(student.getStudentId(), (String) cbType.getSelectedItem(),
                                picked[0].getName(), ftype, data)) {
                            uploadStatus.setText("✅  Document uploaded successfully! Admin can now see your file.");
                            uploadStatus.setForeground(BTN_GREEN);
                            picked[0] = null;
                            tfFile.setText("No file chosen yet — click BROWSE →");
                        } else {
                            uploadStatus.setText("❌  Upload failed. Please try again.");
                            uploadStatus.setForeground(BTN_RED);
                        }
                    } catch (IOException ex) {
                        uploadStatus.setText("❌  Could not read file: " + ex.getMessage());
                        uploadStatus.setForeground(BTN_RED);
                    }
                });
        g.gridy = 7;
        JPanel ubRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        ubRow.setOpaque(false);
        ubRow.add(btnUpload);
        uc.add(ubRow, g);

        // Accepted types banner
        JPanel typeBanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        typeBanner.setBackground(new Color(0xFFFBEB));
        typeBanner.setBorder(new MatteBorder(1, 0, 1, 0, new Color(0xFDE68A)));
        JLabel tl = new JLabel(
                "📌  Accepted:  PDF  |  JPG  |  PNG     Maximum size: 5MB     Admin can view your uploaded files in their Documents tab.");
        tl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tl.setForeground(BTN_GOLD);
        typeBanner.add(tl);

        // My documents table
        String[] cols = { "Doc #", "Document Type", "File Name", "Format", "Uploaded At" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        refreshMyDocs(dm);
        JTable t = styledTable(dm);
        t.setRowHeight(36);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);
        JPanel ab = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        ab.setBackground(new Color(0xF8FAFF));
        ab.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        ab.add(new JLabel("  Your uploaded files:"));
        ab.add(actionBtn("🔄  REFRESH", "Reload my documents list", BTN_TEAL, e -> refreshMyDocs(dm)));
        JPanel tWrap = new JPanel(new BorderLayout());
        tWrap.setBackground(CARD_BG);
        tWrap.setBorder(BorderFactory.createLineBorder(BORDER));
        JPanel th = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 9));
        th.setBackground(CARD_BG);
        th.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        JLabel ttl = new JLabel("📁  My Uploaded Documents");
        ttl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ttl.setForeground(TEXT_DARK);
        th.add(ttl);
        tWrap.add(th, BorderLayout.NORTH);
        tWrap.add(sp, BorderLayout.CENTER);
        tWrap.add(ab, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(14, 0, 0, 0));
        body.add(typeBanner, BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, uc, tWrap);
        split.setDividerLocation(360);
        split.setBorder(null);
        split.setDividerSize(8);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private void refreshMyDocs(DefaultTableModel dm) {
        dm.setRowCount(0);
        for (DocumentDAO.StudentDocument d : docDAO.getDocumentsByStudent(student.getStudentId()))
            dm.addRow(new Object[] { d.docId, d.docType, d.fileName, d.fileType.toUpperCase(), d.uploadedAt });
    }

    // ════════════════════════════════════════════════════
    // ALL PROGRAMS
    // ════════════════════════════════════════════════════
    private JPanel buildPrograms() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  These are all available aid programs. To apply, go to 📝 Apply for Aid tab and select the program from the dropdown."),
                BorderLayout.NORTH);
        String[] cols = { "Program Name", "Type", "Max Award", "Min GPA", "Income Limit", "Eligible Majors",
                "Remaining Budget" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (AidProgram pg : programDAO.getAllPrograms())
            dm.addRow(
                    new Object[] { pg.getProgramName(), pg.getProgramType(), "$" + pg.getMaxAmount(), pg.getMinGPA(),
                            pg.getIncomeThreshold().compareTo(BigDecimal.ZERO) == 0 ? "No limit"
                                    : "$" + pg.getIncomeThreshold(),
                            pg.getEligibleMajors(), "$" + pg.getRemainingBudget() });
        JTable t = styledTable(dm);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CARD_BG);
        wrap.setBorder(BorderFactory.createLineBorder(BORDER));
        wrap.add(sp, BorderLayout.CENTER);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ════════════════════════════════════════════════════
    // HELPERS
    // ════════════════════════════════════════════════════
    private void autoScreen() {
        List<AidProgram> list = eligSvc.autoScreenStudent(student.getStudentId());
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "You currently don't qualify for any active programs.\n\nCheck requirements in the 🎯 All Programs tab.",
                    "No Programs Found", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Great news! You qualify for " + list.size() + " program(s):\n\n");
        list.forEach(pg -> sb.append("  ✅  ").append(pg.getProgramName()).append("   —   up to $")
                .append(pg.getMaxAmount()).append("\n"));
        sb.append(
                "\nTo apply: Select the program in the dropdown on this page and click CHECK ELIGIBILITY → SUBMIT APPLICATION!");
        JTextArea ta = new JTextArea(sb.toString(), 10, 50);
        ta.setEditable(false);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "⚡  Auto-Screen Results for " + student.getFirstName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy  |  hh:mm:ss a");
        new Timer(1000, e -> clockLbl.setText(LocalDateTime.now().format(fmt))).start();
    }

    private JPanel page() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(22, 24, 22, 24));
        return p;
    }

    private JPanel howToBanner(String msg) {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        b.setBackground(new Color(0xEFF6FF));
        b.setBorder(new MatteBorder(0, 5, 0, 0, ACCENT));
        JLabel l = new JLabel(msg);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(0x1E40AF));
        b.add(l);
        return b;
    }

    private JPanel stepHeader(String step, String desc) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);
        JLabel num = new JLabel(step);
        num.setFont(new Font("Segoe UI", Font.BOLD, 12));
        num.setForeground(Color.WHITE);
        num.setBackground(ACCENT);
        num.setOpaque(true);
        num.setBorder(new EmptyBorder(2, 8, 2, 8));
        JLabel txt = new JLabel(desc);
        txt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txt.setForeground(TEXT_GRAY);
        row.add(num);
        row.add(txt);
        return row;
    }

    private JPanel kpiCard(String title, String val, String sub, Color accent) {
        JPanel c = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight(), 4, 4);
            }
        };
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(14, 18, 14, 14));
        JLabel lv = new JLabel(val);
        lv.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lv.setForeground(accent);
        JLabel lt = new JLabel(title);
        lt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lt.setForeground(TEXT_DARK);
        JLabel ls = new JLabel(sub);
        ls.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ls.setForeground(TEXT_GRAY);
        c.add(lt, BorderLayout.NORTH);
        c.add(lv, BorderLayout.CENTER);
        c.add(ls, BorderLayout.SOUTH);
        return c;
    }

    private JButton actionBtn(String label, String tooltip, Color bg, ActionListener al) {
        JButton b = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker().darker() : getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 12, 12);
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setToolTipText(tooltip);
        if (al != null)
            b.addActionListener(al);
        return b;
    }

    private JTable styledTable(DefaultTableModel dm) {
        JTable t = new JTable(dm);
        t.setRowHeight(32);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(SIDEBAR);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setBorder(null);
        t.setSelectionBackground(new Color(0xBFD7FF));
        t.setGridColor(BORDER);
        t.setShowVerticalLines(false);
        ((DefaultTableCellRenderer) t.getDefaultRenderer(Object.class)).setBorder(new EmptyBorder(0, 12, 0, 12));
        return t;
    }

    private JLabel boldLbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT_DARK);
        return l;
    }
}