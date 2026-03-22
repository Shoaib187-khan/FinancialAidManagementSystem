package com.university.aid;

import com.university.aid.gui.LoginFrame;
import com.university.aid.util.DatabaseManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            DatabaseManager db = DatabaseManager.getInstance();
            if (db.getConnection() == null) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to the database.\n" +
                                "Please check:\n" +
                                "  1. MySQL 8.0 is running\n" +
                                "  2. Your password in DatabaseManager.java\n" +
                                "  3. The database 'financial_aid_db' exists",
                        "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}