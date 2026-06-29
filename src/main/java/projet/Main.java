package projet;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import projet.ui.FenetrePrincipale;
import projet.ui.LoginDialog;
import projet.ui.Theme;

public class Main {
    public static void main(String[] args) {
        // System.out.println("Hello world!");

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

            // Apply Theme fonts globally
            Theme.applyGlobalFonts();
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            if (login.isAuthentifie()) {
                FenetrePrincipale mainFrame = new FenetrePrincipale();
                mainFrame.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}