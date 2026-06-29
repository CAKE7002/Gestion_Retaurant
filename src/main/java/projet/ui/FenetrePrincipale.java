package projet.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

public class FenetrePrincipale extends JFrame {
    
    private JPanel contentArea;

    public FenetrePrincipale() {
        setTitle("Gestion Restaurant - Accueil");
        setSize(1000, 700); // Slightly larger for sidebar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main Container
        JPanel mainContainer = new JPanel(new BorderLayout());
        setContentPane(mainContainer);

        // Sidebar
        initSidebar(mainContainer);

        // Content Area
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BACKGROUND);
        mainContainer.add(contentArea, BorderLayout.CENTER);

        // Default View
        showWelcomeScreen();
    }

    private void initSidebar(JPanel container) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(45, 52, 54)); // Darker Charcoal
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Title / Logo Placeholder
        JLabel lblTitle = new JLabel("RESTO IAI");
        lblTitle.setFont(Theme.FONT_TITLE.deriveFont(24f));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createVerticalStrut(30));

        // Navigation Items
        addSidebarSection(sidebar, "DONNÉES");
        addSidebarButton(sidebar, "Catégories", e -> showView(new PanelCategories()));
        addSidebarButton(sidebar, "Produits", e -> showView(new PanelProduits()));

        sidebar.add(Box.createVerticalStrut(15));
        addSidebarSection(sidebar, "OPÉRATIONS");
        addSidebarButton(sidebar, "Nouvelle Commande", e -> showView(new PanelCommandes()));
        addSidebarButton(sidebar, "Mouvements Stock", e -> showView(new PanelStock()));

        sidebar.add(Box.createVerticalStrut(15));
        addSidebarSection(sidebar, "SUIVI");
        addSidebarButton(sidebar, "Historique Commandes", e -> showView(new PanelHistoriqueCommandes()));
        addSidebarButton(sidebar, "Tableau de Bord", e -> showView(new PanelStatistiques()));

        sidebar.add(Box.createVerticalStrut(15));
        addSidebarSection(sidebar, "ADMINISTRATION");
        addSidebarButton(sidebar, "Utilisateurs", e -> showView(new PanelUtilisateurs()));

        sidebar.add(Box.createVerticalGlue()); // Push quit to bottom
        addSidebarButton(sidebar, "Quitter", e -> System.exit(0));

        container.add(sidebar, BorderLayout.WEST);
    }

    private void addSidebarSection(JPanel sidebar, String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD));
        lbl.setForeground(new Color(200, 200, 200));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lbl);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private void addSidebarButton(JPanel sidebar, String text, ActionListener action) {
        // Custom Flat Button for Sidebar
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_REGULAR);
        btn.setForeground(Color.WHITE);
        // Slightly lighter than sidebar for contrast
        btn.setBackground(new Color(99, 110, 114));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        // btn.setContentAreaFilled(false); // Make transparent if desired, or keep
        // generic flat look
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Simple hover effect could be added here similar to StyledButton but simpler
        // for list

        btn.addActionListener(action);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private void showView(JPanel view) {
        contentArea.removeAll();
        contentArea.add(view, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void showWelcomeScreen() {
        JPanel accueil = new JPanel(new BorderLayout());
        accueil.setBackground(Theme.BACKGROUND);

        JLabel lbl = new JLabel("Bienvenue dans le Système", SwingConstants.CENTER);
        lbl.setFont(Theme.FONT_TITLE.deriveFont(28f));
        lbl.setForeground(Theme.PRIMARY);

        accueil.add(lbl, BorderLayout.CENTER);
        showView(accueil);
    }
}
