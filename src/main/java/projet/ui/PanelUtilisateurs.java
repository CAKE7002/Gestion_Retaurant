package projet.ui;

import java.awt.*;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import projet.entities.Utilisateur;
import projet.services.UtilisateurController;

public class PanelUtilisateurs extends JPanel {
    
    private JTable table;
    private DefaultTableModel model;
    private UtilisateurController controller;
    private JTextField txtLogin;
    private JPasswordField txtPass;
    private JComboBox<String> comboRole;
    private int selectedId = -1;

    public PanelUtilisateurs() {
        this.controller = new UtilisateurController();
        setLayout(new BorderLayout());

        // --- Formulaire (Haut) ---
        JPanel formPanel = new JPanel(new FlowLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Gestion Utilisateur"));

        formPanel.add(new JLabel("Login:"));
        txtLogin = new JTextField(12);
        formPanel.add(txtLogin);

        formPanel.add(new JLabel("Mot de passe:"));
        txtPass = new JPasswordField(12);
        formPanel.add(txtPass);

        formPanel.add(new JLabel("Rôle:"));
        comboRole = new JComboBox<>(new String[] { "USER", "ADMIN" });
        formPanel.add(comboRole);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnVider = new JButton("Effacer");

        formPanel.add(btnAjouter);
        formPanel.add(btnModifier);
        formPanel.add(btnSupprimer);
        formPanel.add(btnVider);

        add(formPanel, BorderLayout.NORTH);

        // --- Table (Centre) ---
        String[] colonnes = { "ID", "Login", "Rôle" };
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table non éditable directement
            }
        };
        table = new JTable(model);
        table.getSelectionModel().addListSelectionListener(e -> selectionnerUtilisateur());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions ---
        btnAjouter.addActionListener(e -> ajouterUtilisateur());
        btnModifier.addActionListener(e -> modifierUtilisateur());
        btnSupprimer.addActionListener(e -> supprimerUtilisateur());
        btnVider.addActionListener(e -> viderFormulaire());

        chargerUtilisateurs();
    }

    private void chargerUtilisateurs() {
        model.setRowCount(0);
        List<Utilisateur> users = controller.listerTout();
        for (Utilisateur u : users) {
            model.addRow(new Object[] { u.getId(), u.getLogin(), u.getRole() });
        }
    }

    private void selectionnerUtilisateur() {
        int row = table.getSelectedRow();
        if (row != -1) {
            selectedId = (int) model.getValueAt(row, 0);
            txtLogin.setText((String) model.getValueAt(row, 1));
            txtPass.setText("");
            comboRole.setSelectedItem(model.getValueAt(row, 2));
        }
    }

    private void viderFormulaire() {
        txtLogin.setText("");
        txtPass.setText("");
        comboRole.setSelectedIndex(0);
        selectedId = -1;
        table.clearSelection();
    }

    private void ajouterUtilisateur() {
        try {
            String login = txtLogin.getText();
            String pass = new String(txtPass.getPassword());
            String role = (String) comboRole.getSelectedItem();

            controller.ajouter(login, pass, role);
            chargerUtilisateurs();
            viderFormulaire();
            JOptionPane.showMessageDialog(this, "Utilisateur ajouté.");

        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        }
    }

    private void modifierUtilisateur() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur à modifier.");
            return;
        }
        try {
            String login = txtLogin.getText();
            String pass = new String(txtPass.getPassword());
            String role = (String) comboRole.getSelectedItem();

            // Si pass vide, on suppose qu'on change pas (mais ici controller demande un pass,
            // pour simplifier on demande de resaisir ou on changerait la logique controller)
            if (pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez saisir le mot de passe.");
                return;
            }

            controller.modifier(selectedId, login, pass, role);
            chargerUtilisateurs();
            viderFormulaire();
            JOptionPane.showMessageDialog(this, "Utilisateur modifié.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
        }
    }

    private void supprimerUtilisateur() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous vraiment supprimer cet utilisateur ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.supprimer(selectedId);
                chargerUtilisateurs();
                viderFormulaire();
            } catch (SQLException | IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            }
        }
    }
}
