package com.university.aid.gui;

import com.university.aid.dao.*;
import com.university.aid.model.*;
import com.university.aid.service.AwardLetterService;
import com.university.aid.service.EligibilityService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminMainFrame extends JFrame {

    // ═══════════════════════════════════════════════════
    // COLORS — deep navy + gold theme
    // ═══════════════════════════════════════════════════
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

    // ═══════════════════════════════════════════════════
    // DAOs
    // ═══════════════════════════════════════════════════
    private final AwardDAO awardDAO = new AwardDAO();
    private final AidProgramDAO programDAO = new AidProgramDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final DocumentDAO docDAO = new DocumentDAO();
    private final EligibilityService eligSvc = new EligibilityService();

    // ═══════════════════════════════════════════════════
    // STATE
    // ═══════════════════════════════════════════════════
    private JPanel content;
    private CardLayout cards;
    private JLabel clockLbl;
    private JButton activeBtn;

    private DefaultTableModel queueModel;
    private JTable queueTable;
    private JComboBox<String> filterBox;

    // ═══════════════════════════════════════════════════
    // CONSTRUCTOR
    // ═══════════════════════════════════════════════════
    public AdminMainFrame() {
        setTitle("FinAid System — Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1380, 800);
        setMinimumSize(new Dimension(1200, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        startClock();
    }

    // ═══════════════════════════════════════════════════
    // HEADER
    // ═══════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 62));
        h.setBorder(new MatteBorder(0, 0, 2, 0, new Color(0xDEE9FF)));

        JLabel title = new JLabel("  🎓  Financial Aid Management System — Admin");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 15));
        right.setOpaque(false);

        clockLbl = new JLabel();
        clockLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clockLbl.setForeground(TEXT_GRAY);

        JLabel badge = badge("🛡  ADMINISTRATOR", ACCENT);

        right.add(clockLbl);
        right.add(badge);
        h.add(title, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    // ═══════════════════════════════════════════════════
    // SIDEBAR
    // ═══════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(SIDEBAR);
        sb.setPreferredSize(new Dimension(240, 0));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 20));
        logo.setOpaque(false);
        logo.setMaximumSize(new Dimension(240, 72));
        JLabel ico = new JLabel("🎓");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JPanel lt = new JPanel(new GridLayout(2, 1, 0, 2));
        lt.setOpaque(false);
        JLabel l1 = new JLabel("FinAid Manager");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("Admin Portal");
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l2.setForeground(new Color(0x8899BB));
        lt.add(l1);
        lt.add(l2);
        logo.add(ico);
        logo.add(lt);
        sb.add(logo);
        sb.add(sbDivider());

        // Nav items
        JButton[] btns = {
                sbBtn("📊", "Dashboard", "dash"),
                sbBtn("📋", "Applications", "queue"),
                sbBtn("💰", "Budget", "budget"),
                sbBtn("🎯", "Programs", "programs"),
                sbBtn("👥", "Students", "students"),
                sbBtn("📁", "Documents", "docs")
        };
        sb.add(Box.createVerticalStrut(8));
        for (JButton b : btns)
            sb.add(b);
        sb.add(Box.createVerticalGlue());
        sb.add(sbDivider());

        // Logout
        JButton logout = new JButton("  🚪  Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0xFF3B3B));
                    g2.fillRoundRect(8, 3, getWidth() - 16, getHeight() - 6, 8, 8);
                }
                super.paintComponent(g);
            }
        };
        logout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logout.setForeground(new Color(0xFF8080));
        logout.setContentAreaFilled(false);
        logout.setBorderPainted(false);
        logout.setFocusPainted(false);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setMaximumSize(new Dimension(240, 46));
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Logout from Admin panel?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION) == 0) {
                dispose();
                new LoginFrame().setVisible(true);
            }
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
        b.setMaximumSize(new Dimension(240, 46));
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

    private JSeparator sbDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0x1A2B45));
        s.setMaximumSize(new Dimension(240, 1));
        return s;
    }

    // ═══════════════════════════════════════════════════
    // CONTENT AREA
    // ═══════════════════════════════════════════════════
    private JPanel buildContent() {
        cards = new CardLayout();
        content = new JPanel(cards);
        content.setBackground(BG);
        content.add(buildDash(), "dash");
        content.add(buildQueue(), "queue");
        content.add(buildBudget(), "budget");
        content.add(buildPrograms(), "programs");
        content.add(buildStudents(), "students");
        content.add(buildDocs(), "docs");
        cards.show(content, "dash");
        return content;
    }

    // ═══════════════════════════════════════════════════
    // DASHBOARD
    // ═══════════════════════════════════════════════════
    private JPanel buildDash() {
        JPanel p = page();

        List<Award> all = awardDAO.getAllAwards();
        long pending = all.stream().filter(a -> Award.STATUS_APPLIED.equals(a.getStatus())).count();
        long approved = all.stream().filter(a -> Award.STATUS_APPROVED.equals(a.getStatus())).count();
        long rejected = all.stream().filter(a -> Award.STATUS_REJECTED.equals(a.getStatus())).count();
        long total = studentDAO.getAllStudents().size();

        // Stat cards row
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 116));
        row.add(kpiCard("📋  Pending Applications", String.valueOf(pending), "Awaiting admin review", ACCENT));
        row.add(kpiCard("✅  Approved Awards", String.valueOf(approved), "Processed this year", BTN_GREEN));
        row.add(kpiCard("❌  Rejected", String.valueOf(rejected), "Did not qualify", BTN_RED));
        row.add(kpiCard("👥  Total Students", String.valueOf(total), "Registered in system", BTN_PURPLE));

        // Quick action buttons — BIG and obvious
        JPanel qa = new JPanel(new GridLayout(1, 4, 16, 0));
        qa.setOpaque(false);
        qa.setPreferredSize(new Dimension(0, 64));
        qa.add(bigBtn("📋  View Applications", ACCENT, e -> {
            setSbActive(findSbBtn(1));
            cards.show(content, "queue");
        }));
        qa.add(bigBtn("💰  Check Budget", BTN_GREEN, e -> {
            setSbActive(findSbBtn(2));
            cards.show(content, "budget");
        }));
        qa.add(bigBtn("📁  View Documents", BTN_PURPLE, e -> {
            setSbActive(findSbBtn(5));
            cards.show(content, "docs");
        }));
        qa.add(bigBtn("👥  All Students", BTN_TEAL, e -> {
            setSbActive(findSbBtn(4));
            cards.show(content, "students");
        }));

        // Recent table
        String[] cols = { "Award #", "Student Name", "Program", "Amount", "Status", "Date Applied" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        all.stream().limit(10).forEach(a -> dm.addRow(new Object[] {
                "#" + a.getAwardId(), a.getStudentName(), a.getProgramName(),
                "$" + a.getAwardAmount(), a.getStatus(), a.getApplicationDate()
        }));
        JTable t = styledTable(dm);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);

        // Budget mini
        JPanel budgetMini = new JPanel();
        budgetMini.setLayout(new BoxLayout(budgetMini, BoxLayout.Y_AXIS));
        budgetMini.setBackground(CARD_BG);
        budgetMini.setBorder(new EmptyBorder(12, 14, 12, 14));
        for (AidProgram pg : programDAO.getAllPrograms()) {
            BigDecimal used = pg.getTotalBudget().subtract(pg.getRemainingBudget());
            int pct = pg.getTotalBudget().compareTo(BigDecimal.ZERO) > 0 ? used
                    .divide(pg.getTotalBudget(), 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).intValue()
                    : 0;
            JPanel brow = new JPanel(new BorderLayout(8, 0));
            brow.setOpaque(false);
            brow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            JLabel nm = new JLabel(pg.getProgramName());
            nm.setFont(new Font("Segoe UI", Font.BOLD, 11));
            nm.setForeground(TEXT_DARK);
            JLabel pc = new JLabel(pct + "%");
            pc.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pc.setForeground(pct > 70 ? BTN_RED : pct > 40 ? BTN_GOLD : BTN_GREEN);
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(pct);
            bar.setStringPainted(false);
            bar.setPreferredSize(new Dimension(0, 8));
            bar.setBackground(new Color(0xE5E7EB));
            bar.setForeground(pct > 70 ? BTN_RED : pct > 40 ? BTN_GOLD : ACCENT);
            bar.setBorder(null);
            brow.add(nm, BorderLayout.WEST);
            brow.add(pc, BorderLayout.EAST);
            budgetMini.add(brow);
            budgetMini.add(bar);
            budgetMini.add(Box.createVerticalStrut(6));
        }

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(whiteCard("📋  Recent Applications", sp));
        center.add(whiteCard("💰  Budget Overview", new JScrollPane(budgetMini)));

        p.add(row, BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout(0, 16));
        mid.setOpaque(false);
        mid.setBorder(new EmptyBorder(16, 0, 16, 0));
        mid.add(qa, BorderLayout.NORTH);
        mid.add(center, BorderLayout.CENTER);
        p.add(mid, BorderLayout.CENTER);
        return p;
    }

    // Helper to find sidebar button by index
    private JButton findSbBtn(int idx) {
        return activeBtn;
    } // fallback — active stays

    // ═══════════════════════════════════════════════════
    // APPLICATIONS QUEUE
    // ═══════════════════════════════════════════════════
    private JPanel buildQueue() {
        JPanel p = page();

        // ── HOW-TO banner ──
        JPanel howto = howToBanner(
                "📌  HOW TO PROCESS AN APPLICATION:  1️⃣ Select a row in the table below   →   2️⃣ Click one of the coloured action buttons   →   3️⃣ Done!");
        p.add(howto, BorderLayout.NORTH);

        // Filter bar
        JPanel fb = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fb.setOpaque(false);
        fb.setBorder(new EmptyBorder(10, 0, 10, 0));
        JLabel fl = new JLabel("Filter by Status:");
        fl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterBox = new JComboBox<>(
                new String[] { "ALL", Award.STATUS_APPLIED, Award.STATUS_ELIGIBLE, Award.STATUS_APPROVED,
                        Award.STATUS_PENDING_DISBURSE, Award.STATUS_APPLIED_TO_ACCOUNT, Award.STATUS_REJECTED });
        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterBox.setPreferredSize(new Dimension(220, 34));
        filterBox.addActionListener(e -> loadQueue());
        fb.add(fl);
        fb.add(filterBox);
        fb.add(bigBtn("🔄  Refresh List", BTN_TEAL, e -> loadQueue()));

        // Table
        String[] cols = { "Award #", "Student Name", "Program", "Amount ($)", "Fall ($)", "Spring ($)", "Status",
                "Year", "Date Applied" };
        queueModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        queueTable = new JTable(queueModel);
        queueTable.setRowHeight(36);
        queueTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        queueTable.getTableHeader().setBackground(SIDEBAR);
        queueTable.getTableHeader().setForeground(Color.WHITE);
        queueTable.setSelectionBackground(new Color(0xBFD7FF));
        queueTable.setGridColor(BORDER);
        queueTable.setShowVerticalLines(false);
        queueTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    String st = queueModel.getValueAt(r, 6).toString();
                    switch (st) {
                        case "Applied to Account":
                            comp.setBackground(new Color(0xD1FAE5));
                            break;
                        case "Approved":
                            comp.setBackground(new Color(0xDBEAFE));
                            break;
                        case "Eligible":
                            comp.setBackground(new Color(0xEDE9FE));
                            break;
                        case "Pending Disbursement":
                            comp.setBackground(new Color(0xFEF3C7));
                            break;
                        case "Rejected":
                            comp.setBackground(new Color(0xFEE2E2));
                            break;
                        default:
                            comp.setBackground(Color.WHITE);
                    }
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return comp;
            }
        });
        int[] w = { 70, 160, 180, 90, 90, 90, 170, 90, 110 };
        for (int i = 0; i < w.length; i++)
            queueTable.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        loadQueue();

        JScrollPane sp = new JScrollPane(queueTable);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));

        // ══ BIG ACTION BUTTONS — each has icon + label + colour ══
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 14));
        actionBar.setBackground(new Color(0xF8FAFF));
        actionBar.setBorder(new MatteBorder(2, 0, 0, 0, new Color(0xC7D7FF)));

        JLabel hint = new JLabel("👆  Select a row above, then click:");
        hint.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hint.setForeground(TEXT_GRAY);

        actionBar.add(hint);
        actionBar.add(actionBtn("✅  APPROVE", "Approve the selected application", BTN_GREEN, e -> approveSelected()));
        actionBar.add(
                actionBtn("⏩  ADVANCE STATUS", "Move to next stage in the workflow", ACCENT, e -> advanceSelected()));
        actionBar.add(actionBtn("✖  REJECT", "Reject & restore budget to program", BTN_RED, e -> rejectSelected()));
        actionBar.add(actionBtn("📄  AWARD LETTER", "Generate & view official award letter", BTN_PURPLE,
                e -> generateLetter()));

        JPanel mid = new JPanel(new BorderLayout(0, 10));
        mid.setOpaque(false);
        mid.add(fb, BorderLayout.NORTH);
        mid.add(sp, BorderLayout.CENTER);

        p.add(mid, BorderLayout.CENTER);
        p.add(actionBar, BorderLayout.SOUTH);
        return p;
    }

    // ═══════════════════════════════════════════════════
    // BUDGET
    // ═══════════════════════════════════════════════════
    private JPanel buildBudget() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  This panel shows how much budget each program has used. Green = healthy, Yellow = moderate, Red = nearly depleted."),
                BorderLayout.NORTH);

        String[] cols = { "Program Name", "Type", "Total Budget", "Remaining", "Awarded", "% Used", "Status" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        BigDecimal gt = BigDecimal.ZERO, gr = BigDecimal.ZERO;
        for (AidProgram pg : programDAO.getAllProgramsIncludingInactive()) {
            BigDecimal aw = pg.getTotalBudget().subtract(pg.getRemainingBudget());
            double pct = pg.getTotalBudget().compareTo(BigDecimal.ZERO) > 0
                    ? aw.divide(pg.getTotalBudget(), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                            .doubleValue()
                    : 0;
            dm.addRow(new Object[] { pg.getProgramName(), pg.getProgramType(), "$" + pg.getTotalBudget(),
                    "$" + pg.getRemainingBudget(), "$" + aw, String.format("%.1f%%", pct),
                    pg.isActive() ? "✅ Active" : "❌ Inactive" });
            gt = gt.add(pg.getTotalBudget());
            gr = gr.add(pg.getRemainingBudget());
        }
        JTable t = styledTable(dm);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 12));
        footer.setBackground(new Color(0xEEF2FF));
        footer.setBorder(new MatteBorder(2, 0, 0, 0, new Color(0xC7D2FE)));
        BigDecimal fgt = gt, fgr = gr;
        footer.add(footerStat("📦 Grand Total", "$" + fgt, TEXT_DARK));
        footer.add(new JLabel("|"));
        footer.add(footerStat("💚 Remaining", "$" + fgr, BTN_GREEN));
        footer.add(new JLabel("|"));
        footer.add(footerStat("🔴 Total Awarded", "$" + fgt.subtract(fgr), BTN_RED));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CARD_BG);
        wrap.setBorder(BorderFactory.createLineBorder(BORDER));
        wrap.add(sp, BorderLayout.CENTER);
        wrap.add(footer, BorderLayout.SOUTH);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════
    // PROGRAMS
    // ═══════════════════════════════════════════════════
    private JPanel buildPrograms() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  ADD PROGRAM: Fill in all fields in the form below, then click the green ➕ ADD PROGRAM button."),
                BorderLayout.NORTH);

        String[] cols = { "ID", "Program Name", "Type", "Max Award", "Budget", "Min GPA", "Income Limit",
                "Eligible Majors", "Active" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        refreshProgModel(dm);
        JTable t = styledTable(dm);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CARD_BG);
        wrap.setBorder(BorderFactory.createLineBorder(BORDER));
        wrap.add(sp, BorderLayout.CENTER);
        wrap.add(buildAddProgForm(dm), BorderLayout.SOUTH);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildAddProgForm(DefaultTableModel dm) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(new Color(0xF0F4FF));
        outer.setBorder(new CompoundBorder(new MatteBorder(2, 0, 0, 0, ACCENT), new EmptyBorder(14, 16, 14, 16)));

        JLabel heading = new JLabel("➕  Add New Aid Program — Fill all fields then click the button");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(ACCENT);
        heading.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField tn = fld(), tm = fld(), tb = fld(), tg = fld(), ti = fld(), tmj = fld();
        tmj.setText("ALL  (or enter comma-separated majors)");
        JComboBox<String> ct = new JComboBox<>(new String[] { "SCHOLARSHIP", "GRANT", "LOAN" });
        ct.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        Object[][] rows = {
                { "Program Name:", tn, "Type:", ct, "Max Award ($):", tm },
                { "Total Budget ($):", tb, "Min GPA (0-4):", tg, "Income Limit ($):", ti },
        };
        int r = 0;
        for (Object[] row : rows) {
            for (int col = 0; col < 3; col++) {
                g.gridy = r;
                g.gridx = col * 2;
                g.weightx = 0;
                JLabel lbl = new JLabel(row[col * 2].toString());
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(TEXT_DARK);
                fields.add(lbl, g);
                g.gridx = col * 2 + 1;
                g.weightx = 1;
                fields.add((Component) row[col * 2 + 1], g);
            }
            r++;
        }
        g.gridy = 2;
        g.gridx = 0;
        g.weightx = 0;
        JLabel mjl = new JLabel("Eligible Majors:");
        mjl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fields.add(mjl, g);
        g.gridx = 1;
        g.gridwidth = 5;
        g.weightx = 1;
        fields.add(tmj, g);

        JButton addBtn = actionBtn("➕  ADD PROGRAM NOW", "Click to save this new program to the database", BTN_GREEN,
                e -> {
                    try {
                        AidProgram pg = new AidProgram();
                        pg.setProgramName(tn.getText().trim());
                        pg.setProgramType((String) ct.getSelectedItem());
                        pg.setMaxAmount(new BigDecimal(tm.getText().trim()));
                        pg.setTotalBudget(new BigDecimal(tb.getText().trim()));
                        pg.setRemainingBudget(new BigDecimal(tb.getText().trim()));
                        pg.setMinGPA(Double.parseDouble(tg.getText().trim()));
                        String inc = ti.getText().trim();
                        pg.setIncomeThreshold(inc.isEmpty() ? BigDecimal.ZERO : new BigDecimal(inc));
                        String mj = tmj.getText().trim();
                        if (mj.contains("("))
                            mj = "ALL";
                        pg.setEligibleMajors(mj);
                        pg.setActive(true);
                        if (programDAO.insertProgram(pg)) {
                            JOptionPane.showMessageDialog(this, "✅ Program added successfully!");
                            refreshProgModel(dm);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "⚠ Please check all numeric fields (Budget, GPA, etc.)",
                                "Input Error", JOptionPane.ERROR_MESSAGE);
                    }
                });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.add(addBtn);

        outer.add(heading, BorderLayout.NORTH);
        outer.add(fields, BorderLayout.CENTER);
        outer.add(btnRow, BorderLayout.SOUTH);
        return outer;
    }

    // ═══════════════════════════════════════════════════
    // STUDENTS
    // ═══════════════════════════════════════════════════
    private JPanel buildStudents() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  This shows all registered students. To view a student's documents, go to the 📁 Documents tab."),
                BorderLayout.NORTH);

        String[] cols = { "ID", "Full Name", "Email", "Major", "GPA", "Family Income", "Cost of Attendance",
                "Username" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Student s : studentDAO.getAllStudents())
            dm.addRow(new Object[] { s.getStudentId(), s.getFullName(), s.getEmail(), s.getMajor(),
                    String.format("%.2f", s.getGpa()), "$" + s.getFamilyIncome(), "$" + s.getCostOfAttendance(),
                    s.getUsername() });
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

    // ═══════════════════════════════════════════════════
    // DOCUMENTS
    // ═══════════════════════════════════════════════════
    private JPanel buildDocs() {
        JPanel p = page();
        p.add(howToBanner(
                "📌  HOW TO VIEW A DOCUMENT:  1️⃣ Find the student's row in the table   →   2️⃣ Click it to select   →   3️⃣ Click the 👁 VIEW DOCUMENT button   →   4️⃣ File opens automatically!"),
                BorderLayout.NORTH);

        String[] cols = { "Doc ID", "Student Name", "Document Type", "File Name", "File Format", "Uploaded At" };
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        refreshDocModel(dm);

        JTable t = styledTable(dm);
        t.setRowHeight(38);
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);

        // BIG action buttons
        JPanel ab = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 14));
        ab.setBackground(new Color(0xF0F4FF));
        ab.setBorder(new MatteBorder(2, 0, 0, 0, new Color(0xC7D7FF)));
        ab.add(new JLabel("  👆  Select a row then:  "));
        ab.add(actionBtn("🔄  REFRESH LIST", "Reload the documents table", BTN_TEAL, e -> refreshDocModel(dm)));
        ab.add(actionBtn("👁  VIEW / OPEN FILE", "Open the selected document (PDF or Image)", BTN_PURPLE,
                e -> viewDoc(t, dm)));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CARD_BG);
        wrap.setBorder(BorderFactory.createLineBorder(BORDER));
        wrap.add(sp, BorderLayout.CENTER);
        wrap.add(ab, BorderLayout.SOUTH);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════
    // QUEUE ACTIONS
    // ═══════════════════════════════════════════════════
    private void loadQueue() {
        queueModel.setRowCount(0);
        String f = (String) filterBox.getSelectedItem();
        List<Award> list = "ALL".equals(f) ? awardDAO.getAllAwards() : awardDAO.getAwardsByStatus(f);
        for (Award a : list)
            queueModel.addRow(new Object[] { "#" + a.getAwardId(), a.getStudentName(), a.getProgramName(),
                    "$" + a.getAwardAmount(), "$" + a.getFallDisbursement(), "$" + a.getSpringDisbursement(),
                    a.getStatus(), a.getAcademicYear(), a.getApplicationDate() });
    }

    private Award getSelected() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠  Please click on a row in the table first, then click the button!",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = Integer.parseInt(queueModel.getValueAt(row, 0).toString().replace("#", ""));
        return awardDAO.getAllAwards().stream().filter(a -> a.getAwardId() == id).findFirst().orElse(null);
    }

    private void approveSelected() {
        Award a = getSelected();
        if (a == null)
            return;
        if (!Award.STATUS_APPLIED.equals(a.getStatus()) && !Award.STATUS_ELIGIBLE.equals(a.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "⚠  Only 'Applied' or 'Eligible' awards can be approved.\nCurrent status: " + a.getStatus(),
                    "Cannot Approve", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "✅  Approve award for:\n\nStudent: " + a.getStudentName() + "\nProgram: " + a.getProgramName()
                        + "\nAmount:  $" + a.getAwardAmount() + "\n\nAre you sure?",
                "Confirm Approval", JOptionPane.YES_NO_OPTION) == 0) {
            awardDAO.updateAwardStatus(a.getAwardId(), Award.STATUS_APPROVED);
            JOptionPane.showMessageDialog(this, "✅  Award approved successfully!", "Done",
                    JOptionPane.INFORMATION_MESSAGE);
            loadQueue();
        }
    }

    private void advanceSelected() {
        Award a = getSelected();
        if (a == null)
            return;
        if (Award.STATUS_APPLIED_TO_ACCOUNT.equals(a.getStatus()) || Award.STATUS_REJECTED.equals(a.getStatus())) {
            JOptionPane.showMessageDialog(this, "⚠  This award is already in a final state: " + a.getStatus());
            return;
        }
        if (eligSvc.advanceStatus(a.getAwardId(), a.getStatus())) {
            JOptionPane.showMessageDialog(this, "✅  Status advanced successfully!", "Done",
                    JOptionPane.INFORMATION_MESSAGE);
            loadQueue();
        }
    }

    private void rejectSelected() {
        Award a = getSelected();
        if (a == null)
            return;
        if (JOptionPane.showConfirmDialog(
                this, "✖  Reject this award and restore $" + a.getAwardAmount()
                        + " back to program budget?\n\nStudent: " + a.getStudentName(),
                "Confirm Rejection", JOptionPane.YES_NO_OPTION) == 0) {
            eligSvc.rejectAward(a.getAwardId(), a.getProgramId(), a.getAwardAmount());
            loadQueue();
        }
    }

    private void generateLetter() {
        Award a = getSelected();
        if (a == null)
            return;
        Student s = studentDAO.getStudentById(a.getStudentId());
        if (s == null)
            return;
        AwardLetterService svc = new AwardLetterService();
        String letter = svc.generateLetter(s, a);
        svc.saveLetterToFile(s, a);
        JTextArea ta = new JTextArea(letter, 28, 60);
        ta.setFont(new Font("Courier New", Font.PLAIN, 12));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "📄  Award Letter — " + s.getFullName(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private void refreshDocModel(DefaultTableModel dm) {
        dm.setRowCount(0);
        for (DocumentDAO.StudentDocument d : docDAO.getAllDocuments())
            dm.addRow(new Object[] { d.docId, d.studentName, d.docType, d.fileName, d.fileType.toUpperCase(),
                    d.uploadedAt });
    }

    private void viewDoc(JTable t, DefaultTableModel dm) {
        int row = t.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠  Please click on a document row first, then click View!",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) dm.getValueAt(row, 0);
        String fn = (String) dm.getValueAt(row, 3);
        File tmp = docDAO.saveToTemp(id, fn);
        if (tmp == null) {
            JOptionPane.showMessageDialog(this, "❌  Could not retrieve file from database.");
            return;
        }
        try {
            Desktop.getDesktop().open(tmp);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "File saved to:\n" + tmp.getAbsolutePath() + "\nOpen it manually.",
                    "File Ready", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshProgModel(DefaultTableModel dm) {
        dm.setRowCount(0);
        for (AidProgram pg : programDAO.getAllProgramsIncludingInactive())
            dm.addRow(new Object[] { pg.getProgramId(), pg.getProgramName(), pg.getProgramType(),
                    "$" + pg.getMaxAmount(), "$" + pg.getTotalBudget(), pg.getMinGPA(),
                    pg.getIncomeThreshold().compareTo(BigDecimal.ZERO) == 0 ? "No limit"
                            : "$" + pg.getIncomeThreshold(),
                    pg.getEligibleMajors(), pg.isActive() ? "✅ Yes" : "❌ No" });
    }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy  |  hh:mm:ss a");
        new Timer(1000, e -> clockLbl.setText(LocalDateTime.now().format(fmt))).start();
    }

    // ═══════════════════════════════════════════════════
    // UI HELPERS
    // ═══════════════════════════════════════════════════

    /** Page container with padding */
    private JPanel page() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(22, 24, 22, 24));
        return p;
    }

    /** How-to info banner */
    private JPanel howToBanner(String msg) {
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        b.setBackground(new Color(0xEFF6FF));
        b.setBorder(new MatteBorder(0, 4, 0, 0, ACCENT));
        JLabel l = new JLabel(msg);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(0x1E40AF));
        b.add(l);
        return b;
    }

    /** KPI stat card */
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
        c.setBorder(new EmptyBorder(16, 20, 16, 16));
        JLabel lv = new JLabel(val);
        lv.setFont(new Font("Segoe UI", Font.BOLD, 34));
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

    /** White card with title */
    private JPanel whiteCard(String title, Component content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        JPanel h = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        h.setBackground(CARD_BG);
        h.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.setForeground(TEXT_DARK);
        h.add(t);
        p.add(h, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    /**
     * BIG coloured action button with tooltip — the star of the show.
     * Height = 44px, bold font, rounded, full colour fill.
     */
    private JButton actionBtn(String label, String tooltip, Color bg, ActionListener al) {
        JButton b = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker().darker() : getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // white sheen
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

    /** Smaller pill button for toolbars */
    private JButton bigBtn(String label, Color bg, ActionListener al) {
        return actionBtn(label, label, bg, al);
    }

    /** Table styling */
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

    private JLabel badge(String text, Color color) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(color);
        l.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        l.setOpaque(true);
        l.setBorder(BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80), 1,
                true));
        return l;
    }

    private JLabel footerStat(String label, String value, Color color) {
        JLabel l = new JLabel(label + ":  " + value);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(color);
        return l;
    }

    private JTextField fld() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(0, 32));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return f;
    }
}