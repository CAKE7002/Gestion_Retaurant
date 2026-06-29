package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import projet.entities.Commande;
import projet.entities.EtatCommande;
import projet.entities.LigneCommande;
import projet.entities.Produit;
import projet.utils.ConnexionDB;

public class CommandeDAO {
    
    public void enregistrerCommande(Commande commande) throws SQLException {
        Connection conn = null;
        PreparedStatement psCommande = null;
        PreparedStatement psLigne = null;
        PreparedStatement psStock = null;

        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false);

            // 1. Créer la commande
            String sqlCmd = "INSERT INTO orders (date_commande, etat, total) VALUES (?, ?, ?)";
            psCommande = conn.prepareStatement(sqlCmd, Statement.RETURN_GENERATED_KEYS);
            psCommande.setTimestamp(1, new java.sql.Timestamp(commande.getDateCommande().getTime()));
            psCommande.setString(2, commande.getEtat().name());
            psCommande.setDouble(3, commande.getTotal());
            psCommande.executeUpdate();

            ResultSet rsKeys = psCommande.getGeneratedKeys();
            int commandeId = -1;
            if (rsKeys.next()) {
                commandeId = rsKeys.getInt(1);
            }

            // 2. Insérer les lignes et décrémenter le stock
            String sqlLigne = "INSERT INTO order_lines (order_id, product_id, quantite, prix_unitaire, montant_ligne) VALUES (?, ?, ?, ?, ?)";
            String sqlStock = "UPDATE products SET stock_actuel = stock_actuel - ? WHERE id = ?";

            psLigne = conn.prepareStatement(sqlLigne);
            psStock = conn.prepareStatement(sqlStock);

            for (LigneCommande ligne : commande.getLignes()) {
                // Ligne
                psLigne.setInt(1, commandeId);
                psLigne.setInt(2, ligne.getProduit().getId());
                psLigne.setInt(3, ligne.getQuantite());
                psLigne.setDouble(4, ligne.getPrixUnitaire());
                psLigne.setDouble(5, ligne.getMontantLigne());
                psLigne.addBatch();

                // Mouvement Stock (si Commande VALIDÉE)
                // Note: Dans ce TP, supposons que 'VALIDÉE' décrémente directement.
                if (commande.getEtat() == EtatCommande.VALIDÉE) {
                    psStock.setInt(1, ligne.getQuantite());
                    psStock.setInt(2, ligne.getProduit().getId());
                    psStock.addBatch();
                }
            }

            psLigne.executeBatch();
            if (commande.getEtat() == EtatCommande.VALIDÉE) {
                psStock.executeBatch();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null)
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            throw e;
        } finally {
            if (conn != null)
                conn.setAutoCommit(true);
        }
    }

    public List<Commande> listerTout() throws SQLException {

        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY date_commande DESC";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Commande c = new Commande();
                c.setId(rs.getInt("id"));
                c.setDateCommande(rs.getTimestamp("date_commande"));
                c.setTotal(rs.getDouble("total"));
                // Conversion String -> Enum
                try {
                    c.setEtat(EtatCommande.valueOf(rs.getString("etat")));
                } catch (Exception e) {
                    c.setEtat(EtatCommande.EN_COURS);
                }
                commandes.add(c);
            }
        }
        return commandes;
    }

    public List<LigneCommande> chargerLignes(int commandeId) throws SQLException {
        
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT l.*, p.nom, p.prix_vente FROM order_lines l " +
                "JOIN products p ON l.product_id = p.id " +
                "WHERE l.order_id = ?";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produit p = new Produit();
                    p.setId(rs.getInt("product_id"));
                    p.setNom(rs.getString("nom"));
                    p.setPrixVente(rs.getDouble("prix_vente"));

                    LigneCommande ligne = new LigneCommande();
                    ligne.setId(rs.getInt("id"));
                    ligne.setProduit(p);
                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                    ligne.setMontantLigne(rs.getDouble("montant_ligne"));

                    lignes.add(ligne);
                }
            }
        }
         
        return lignes;
    }
}
    
