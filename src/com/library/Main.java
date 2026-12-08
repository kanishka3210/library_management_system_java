package com.library;

import com.library.gui.LoginDialog;
import com.library.gui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);

            if (loginDialog.isAuthenticated()) {
                MainFrame frame = new MainFrame(loginDialog.getAuthenticatedRole());
                frame.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}