package projet.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Map;
import java.awt.Font;
import java.util.Date;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import projet.services.StatistiqueController;

public class PanelStatistiques extends JPanel {
    
    private StatistiqueController controller;
    private JTable tableTopProduits;
    private DefaultTableModel modelTopProduits;
    private JTable tableCaJour;
    private DefaultTableModel modelCaJour;
    private JLabel lblCaPeriode;

    // Pour la période
    private JSpinner spinDebut;
    private JSpinner spinFin;

    public PanelStatistiques() {
        this.controller = new StatistiqueController();
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);

        // Tab 1: Dashboard général
        tabs.addTab("Dashboard", createDashboardPanel());

        // Tab 2: Analyse Période
        tabs.addTab("Analyse Période", createPeriodePanel());

        add(tabs, BorderLayout.CENTER);

        // Bouton Rafraichir global
        JButton btnRefresh = new JButton("Rafraîchir les données");
        btnRefresh.addActionListener(e -> rafraichirDonnees());
        add(btnRefresh, BorderLayout.SOUTH);

        rafraichirDonnees();
    }

    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 10));

        // Top Produits
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Top 5 Produits",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));
        modelTopProduits = new DefaultTableModel(new String[] { "Produit", "Ventes" }, 0);
        tableTopProduits = new JTable(modelTopProduits);
        tableTopProduits.setRowHeight(30);
        tableTopProduits.setFont(Theme.FONT_REGULAR);
        tableTopProduits.getTableHeader().setFont(Theme.FONT_BOLD);
        pTop.add(new JScrollPane(tableTopProduits));

        // CA par Jour
        JPanel pCa = new JPanel(new BorderLayout());
        pCa.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY),
                "CA par Jour (30 derniers jours)",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));
        modelCaJour = new DefaultTableModel(new String[] { "Date", "Chiffre d'Affaires" }, 0);
        tableCaJour = new JTable(modelCaJour);
        tableCaJour.setRowHeight(30);
        tableCaJour.setFont(Theme.FONT_REGULAR);
        tableCaJour.getTableHeader().setFont(Theme.FONT_BOLD);
        pCa.add(new JScrollPane(tableCaJour));

        p.add(pTop);
        p.add(pCa);
        return p;
    }

    private JTable tableDetailsPeriode;
    private DefaultTableModel modelDetailsPeriode;

    private JPanel createPeriodePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout());

        top.add(new JLabel("Du :"));
        spinDebut = new JSpinner(new SpinnerDateModel());
        spinDebut.setFont(Theme.FONT_REGULAR);
        JSpinner.DateEditor editorDebut = new JSpinner.DateEditor(spinDebut, "dd/MM/yyyy");
        editorDebut.getTextField().setFont(Theme.FONT_REGULAR);
        spinDebut.setEditor(editorDebut);
        top.add(spinDebut);

        top.add(new JLabel("Au :"));
        spinFin = new JSpinner(new SpinnerDateModel());
        spinFin.setFont(Theme.FONT_REGULAR);
        JSpinner.DateEditor editorFin = new JSpinner.DateEditor(spinFin, "dd/MM/yyyy");
        editorFin.getTextField().setFont(Theme.FONT_REGULAR);
        spinFin.setEditor(editorFin);
        top.add(spinFin);

        JButton btnCalc = new JButton("Calculer CA");
        btnCalc.addActionListener(e -> calculerCaPeriode());
        top.add(btnCalc);

        p.add(top, BorderLayout.NORTH);

        // Center: Info CA + Table Détails
        JPanel centerPanel = new JPanel(new BorderLayout());

        lblCaPeriode = new JLabel("CA sur la période : -", SwingConstants.CENTER);
        lblCaPeriode.setFont(new Font("Arial", Font.BOLD, 24));
        lblCaPeriode.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        centerPanel.add(lblCaPeriode, BorderLayout.NORTH);

        // Table détails
        modelDetailsPeriode = new DefaultTableModel(new String[] { "Produit", "Quantité Vendue", "Total (FCFA)" }, 0);
        tableDetailsPeriode = new JTable(modelDetailsPeriode);
        tableDetailsPeriode.setRowHeight(30);
        tableDetailsPeriode.setFont(Theme.FONT_REGULAR);
        tableDetailsPeriode.getTableHeader().setFont(Theme.FONT_BOLD);

        JPanel pTable = new JPanel(new BorderLayout());
        pTable.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY), "Détails des ventes",
                0, 0, Theme.FONT_BOLD, Theme.PRIMARY));
        pTable.add(new JScrollPane(tableDetailsPeriode));

        centerPanel.add(pTable, BorderLayout.CENTER);
        p.add(centerPanel, BorderLayout.CENTER);

        return p;
    }

    private void rafraichirDonnees() {
        // Top Produits
        modelTopProduits.setRowCount(0);
        Map<String, Integer> top = controller.getTopProduits();
        top.forEach((k, v) -> modelTopProduits.addRow(new Object[] { k, v }));

        // CA Jour
        modelCaJour.setRowCount(0);
        Map<String, Double> ca = controller.getCaParJour();
        ca.forEach((k, v) -> modelCaJour.addRow(new Object[] { k, v }));
    }

    private void calculerCaPeriode() {
        Date d1 = (Date) spinDebut.getValue();
        Date d2 = (Date) spinFin.getValue();

        // CA Total
        double res = controller.getCaPeriode(d1, d2);
        lblCaPeriode.setText("CA sur la période : " + String.format("%.2f FCFA", res));

        // Détails
        modelDetailsPeriode.setRowCount(0);
        java.util.List<Map<String, Object>> details = controller.getDetailsVentesPeriode(d1, d2);
        for (Map<String, Object> map : details) {
            modelDetailsPeriode.addRow(new Object[] {
                    map.get("produit"),
                    map.get("quantite"),
                    map.get("total")
            });
        }
    }
}
