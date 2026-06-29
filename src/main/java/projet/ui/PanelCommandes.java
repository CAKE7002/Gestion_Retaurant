package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import projet.entities.LigneCommande;
import projet.entities.Produit;
import projet.services.CommandeController;
import projet.services.ProduitController;

public class PanelCommandes extends JPanel {
    private CommandeController commandeController;
    private ProduitController produitController;

    private JComboBox<Produit> comboProduits;
    private JTextField txtQuantite;
    private JTable tablePanier;
    private DefaultTableModel modelPanier;
    private JLabel lblTotal;

    private List<LigneCommande> panier; // Panier temporaire en mémoire

    public PanelCommandes() {
        this.commandeController = new CommandeController();
        this.produitController = new ProduitController();
        this.panier = new ArrayList<>();

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Haut : Ajout article ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Theme.PANEL_BG);
        topPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Ajouter au panier",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));

        comboProduits = new JComboBox<>();
        comboProduits.setFont(Theme.FONT_REGULAR);
        chargerProduits();

        JLabel lblProd = new JLabel("Produit :");
        lblProd.setFont(Theme.FONT_REGULAR);
        topPanel.add(lblProd);
        topPanel.add(comboProduits);

        JLabel lblQte = new JLabel("Quantité :");
        lblQte.setFont(Theme.FONT_REGULAR);
        topPanel.add(lblQte);

        txtQuantite = new JTextField(5);
        txtQuantite.setText("1");
        txtQuantite.setFont(Theme.FONT_REGULAR);
        topPanel.add(txtQuantite);

        StyledButton btnAjouter = new StyledButton("Ajouter", Theme.PRIMARY);
        btnAjouter.addActionListener(e -> ajouterAuPanier());
        topPanel.add(btnAjouter);

        add(topPanel, BorderLayout.NORTH);

        // --- Centre : Table Panier ---
        String[] cols = { "Produit", "Prix U.", "Qté", "Sous-Total" };
        modelPanier = new DefaultTableModel(cols, 0);
        tablePanier = new JTable(modelPanier);
        tablePanier.setRowHeight(25);
        tablePanier.setFont(Theme.FONT_REGULAR);
        tablePanier.getTableHeader().setFont(Theme.FONT_BOLD);
        tablePanier.getTableHeader().setBackground(Theme.BACKGROUND);

        add(new JScrollPane(tablePanier), BorderLayout.CENTER);

        // --- Bas : Validation ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Theme.BACKGROUND);

        lblTotal = new JLabel("Total : 0.00 FCFA");
        lblTotal.setFont(Theme.FONT_TITLE);
        lblTotal.setForeground(Theme.PRIMARY_DARK);
        bottomPanel.add(lblTotal);

        StyledButton btnValider = new StyledButton("VALIDER LA COMMANDE", Theme.SUCCESS);
        btnValider.addActionListener(e -> validerCommande());
        bottomPanel.add(btnValider);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void chargerProduits() {
        comboProduits.removeAllItems();
        for (Produit p : produitController.listerProduits()) {
            if (p.getStockActuel() > 0) { // On n'affiche que ce qu'on peut vendre
                comboProduits.addItem(p);
            }
        }
    }

    private void ajouterAuPanier() {
        try {
            Produit p = (Produit) comboProduits.getSelectedItem();
            int qte = Integer.parseInt(txtQuantite.getText());

            if (p == null)
                return;
            if (qte <= 0) {
                JOptionPane.showMessageDialog(this, "Quantité doit être positive");
                return;
            }
            if (qte > p.getStockActuel()) {
                JOptionPane.showMessageDialog(this, "Stock insuffisant ! Disponible : " + p.getStockActuel());
                return;
            }

            // Créer une ligne temporaire (id=0 car pas encore en BD)
            // On utilise p.getPrixVente() comme prix unitaire actuel
            LigneCommande ligne = new LigneCommande(0, 0, p, qte, p.getPrixVente());

            panier.add(ligne);
            rafraichirTable();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Erreur quantité");
        }
    }

    private void rafraichirTable() {
        modelPanier.setRowCount(0);
        double total = 0;
        for (LigneCommande l : panier) {
            modelPanier.addRow(new Object[] {
                    l.getProduit().getNom(),
                    l.getPrixUnitaire(),
                    l.getQuantite(),
                    l.getMontantLigne()
            });
            total += l.getMontantLigne();
        }
        lblTotal.setText("Total : " + String.format("%.2f", total) + " FCFA");
    }

    private void validerCommande() {
        if (panier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Panier vide !");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Confirmer la commande ?", "Validation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                commandeController.enregistrerCommande(panier);
                JOptionPane.showMessageDialog(this, "Commande validée avec succès !");
                panier.clear();
                rafraichirTable();
                chargerProduits(); // Recharger pour maj stocks affichés
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la validation : " + e.getMessage());
            }
        }
    }
}
