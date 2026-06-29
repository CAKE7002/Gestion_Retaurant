package projet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import projet.entities.MouvementStock;
import projet.utils.ConnexionDB;
import projet.entities.TypeMouvement;
import projet.entities.Produit;

public class MouvementStockDAO {
    
        public void enregistrerMouvement(MouvementStock mv) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        PreparedStatement psUpdate = null;

        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false); // Transaction begin

            // Enregistrer le mouvement
            String sqlInsert = "INSERT INTO stock_movements (product_id, type, quantite, motif, date_mouvement) VALUES (?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sqlInsert);
            ps.setInt(1, mv.getProduit().getId());
            ps.setString(2, mv.getType().name());
            ps.setInt(3, mv.getQuantite());
            ps.setString(4, mv.getMotif());
            // Utiliser Timestamp pour la date/heure
            ps.setTimestamp(5, new java.sql.Timestamp(mv.getDateMouvement().getTime()));
            ps.executeUpdate();

            // Mettre à jour le stock du produit
            String sqlUpdate = "UPDATE products SET stock_actuel = stock_actuel + ? WHERE id = ?";
            // Si c'est une sortie, on soustrait
            int quantiteAjustee = (mv.getType() == TypeMouvement.SORTIE) ? -mv.getQuantite()
                    : mv.getQuantite();

            psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, quantiteAjustee);
            psUpdate.setInt(2, mv.getProduit().getId());
            psUpdate.executeUpdate();

            conn.commit(); // Transaction commit

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null)
                conn.setAutoCommit(true);
            if (ps != null)
                ps.close();
            if (psUpdate != null)
                psUpdate.close();
        }
    }

    public List<MouvementStock> listerHistorique() throws SQLException {
        List<MouvementStock> liste = new ArrayList<>();
        String sql = "SELECT m.*, p.nom FROM stock_movements m " +
                "JOIN products p ON m.product_id = p.id " +
                "ORDER BY m.date_mouvement DESC";

        try (Connection conn = ConnexionDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                MouvementStock m = new MouvementStock();
                m.setId(rs.getInt("id"));
                m.setType(TypeMouvement.valueOf(rs.getString("type")));
                m.setQuantite(rs.getInt("quantite"));
                m.setMotif(rs.getString("motif"));
                m.setDateMouvement(rs.getTimestamp("date_mouvement"));

                Produit p = new Produit();
                p.setId(rs.getInt("product_id"));
                p.setNom(rs.getString("nom"));
                m.setProduit(p);

                liste.add(m);
            }
        }
        return liste;
    }
}
