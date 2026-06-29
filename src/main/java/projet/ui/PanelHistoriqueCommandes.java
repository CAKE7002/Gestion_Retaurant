package projet.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import projet.entities.Commande;
import projet.entities.LigneCommande;
import projet.services.CommandeController;

public class PanelHistoriqueCommandes extends JPanel {
	
    private CommandeController controller;
    private JTable tableCommandes;
    private DefaultTableModel modelCommandes;
    private JTextArea txtDetails;

    public PanelHistoriqueCommandes() {
        this.controller = new CommandeController();
        setLayout(new BorderLayout(10, 10));

        // Liste Commandes (Gauche)
        String[] cols = { "ID", "Date", "Total", "Etat" };
        modelCommandes = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableCommandes = new JTable(modelCommandes);
        tableCommandes.setRowHeight(30); // Plus grand
        tableCommandes.setFont(Theme.FONT_REGULAR);
        tableCommandes.getTableHeader().setFont(Theme.FONT_BOLD);
        tableCommandes.getSelectionModel().addListSelectionListener(e -> afficherDetails());

        JPanel pLeft = new JPanel(new BorderLayout());
        pLeft.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Historique des Commandes",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));
        pLeft.add(new JScrollPane(tableCommandes));
        pLeft.setPreferredSize(new Dimension(450, 0));

        // Détails (Droite)
        txtDetails = new JTextArea();
        txtDetails.setEditable(false);
        txtDetails.setFont(new Font("Monospaced", Font.PLAIN, 16)); // Plus grand pour la facture

        JPanel pRight = new JPanel(new BorderLayout());
        pRight.setBorder(BorderFactory.createTitledBorder("Détails de la commande"));
        pRight.add(new JScrollPane(txtDetails));

        // SplitPane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pLeft, pRight);
        split.setDividerLocation(450);
        add(split, BorderLayout.CENTER);

        // Refresh btn
        JButton btnRef = new JButton("Rafraîchir");
        btnRef.addActionListener(e -> chargerCommandes());
        add(btnRef, BorderLayout.NORTH);

        chargerCommandes();
    }

    private void chargerCommandes() {
        modelCommandes.setRowCount(0);
        List<Commande> list = controller.listerCommandes();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (Commande c : list) {
            modelCommandes.addRow(new Object[] {
                    c.getId(),
                    sdf.format(c.getDateCommande()),
                    c.getTotal(),
                    c.getEtat()
            });
        }
    }

    private void afficherDetails() {
        int row = tableCommandes.getSelectedRow();
        if (row == -1) {
            txtDetails.setText("");
            return;
        }

        int id = (int) modelCommandes.getValueAt(row, 0);
        List<LigneCommande> lignes = controller.getLignesCommande(id);

        StringBuilder sb = new StringBuilder();
        sb.append("Commande N°: ").append(id).append("\n");
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-20s | %5s | %10s\n", "Produit", "Qté", "Total"));
        sb.append("------------------------------------------------\n");

        for (LigneCommande l : lignes) {
            sb.append(String.format("%-20s | %5d | %10.2f\n",
                    l.getProduit().getNom(),
                    l.getQuantite(),
                    l.getMontantLigne()));
        }
        sb.append("------------------------------------------------\n");
        txtDetails.setText(sb.toString());
    }
}
