package main;

import javax.swing.*;
import view.FormLogin;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception e) { System.err.println(e.getMessage()); }
            new FormLogin().setVisible(true);
        });
    }
}
