package projet.ui;

import java.awt.*;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import projet.dao.UtilisateurDAO;

public class LoginDialog extends JDialog {
    
    private JTextField txtLogin;
    private JPasswordField txtPass;
    private boolean succeeded;
    private UtilisateurDAO utilisateurDAO; // Added back for chkLogin

    public LoginDialog(Frame parent) {
        super(parent, "Connexion", true);
        this.utilisateurDAO = new UtilisateurDAO(); // Initialize DAO

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        GridBagConstraints cs = new GridBagConstraints();

        cs.fill = GridBagConstraints.HORIZONTAL;
        cs.insets = new Insets(5, 5, 5, 5); // Add some padding

        JLabel lbLogin = new JLabel("Login: ");
        lbLogin.setFont(Theme.FONT_REGULAR);
        cs.gridx = 0;
        cs.gridy = 0;
        cs.gridwidth = 1;
        panel.add(lbLogin, cs);

        txtLogin = new JTextField(20);
        txtLogin.setFont(Theme.FONT_REGULAR);
        cs.gridx = 1;
        cs.gridy = 0;
        cs.gridwidth = 2;
        panel.add(txtLogin, cs);

        JLabel lbPass = new JLabel("Mot de passe: ");
        lbPass.setFont(Theme.FONT_REGULAR);
        cs.gridx = 0;
        cs.gridy = 1;
        cs.gridwidth = 1;
        panel.add(lbPass, cs);

        txtPass = new JPasswordField(20);
        txtPass.setFont(Theme.FONT_REGULAR);
        cs.gridx = 1;
        cs.gridy = 1;
        cs.gridwidth = 2;
        panel.add(txtPass, cs);

        // Espacement
        cs.gridy = 2;
        panel.add(Box.createVerticalStrut(10), cs);

        StyledButton btnLogin = new StyledButton("Se connecter", Theme.PRIMARY);
        btnLogin.addActionListener(e -> {
            // Original logic adapted to new fields and DAO instance
            if (utilisateurDAO.chkLogin(getUsername(), getPassword()) != null) { // Use instance and check for null
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginDialog.this,
                        "Identifiants invalides",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                // Reset password
                txtPass.setText("");
                succeeded = false;
            }
        });

        JButton btnCancel = new JButton("Annuler");
        btnCancel.setFont(Theme.FONT_REGULAR);
        btnCancel.addActionListener(e -> dispose());

        JPanel bp = new JPanel();
        bp.setBackground(Theme.BACKGROUND);
        bp.add(btnLogin);
        bp.add(btnCancel);

        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(bp, BorderLayout.PAGE_END);
        getContentPane().setBackground(Theme.BACKGROUND);

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    // Added getters for username and password to make the code syntactically
    // correct
    public String getUsername() {
        return txtLogin.getText();
    }

    public String getPassword() {
        return new String(txtPass.getPassword());
    }

    // Renamed from isAuthentifie to isSucceeded as per the new field name
    public boolean isAuthentifie() {
        return succeeded;
    }
}
