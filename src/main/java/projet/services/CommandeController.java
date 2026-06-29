package projet.services;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import projet.dao.CommandeDAO;
import projet.entities.Commande;
import projet.entities.LigneCommande;
import projet.entities.EtatCommande;

public class CommandeController {
    
    private CommandeDAO commandeDAO;

    public CommandeController() {
        this.commandeDAO = new CommandeDAO();
    }

    // Créer une commande complète d'un coup
    public void enregistrerCommande(java.util.List<LigneCommande> lignes) throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("La commande doit contenir au moins un article.");
        }

        double total = 0;
        for (LigneCommande l : lignes) {
            total += l.getMontantLigne();
        }

        Commande c = new Commande();
        c.setDateCommande(new Date());
        c.setEtat(EtatCommande.VALIDÉE); // Simplification TP: validation directe
        c.setTotal(total);
        c.setLignes(lignes);

        commandeDAO.enregistrerCommande(c);
    }

    public java.util.List<Commande> listerCommandes() {
        try {
            return commandeDAO.listerTout();
        } catch (SQLException e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    public List<LigneCommande> getLignesCommande(int commandeId) {
        try {
            return commandeDAO.chargerLignes(commandeId);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
