package projet.services;

import java.sql.SQLException;
import java.util.List;

import projet.dao.UtilisateurDAO;
import projet.entities.Utilisateur;

public class UtilisateurController {
    
    private UtilisateurDAO utilisateurDAO;

    public UtilisateurController() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public List<Utilisateur> listerTout() {
        return utilisateurDAO.listerTout();
    }

    public void ajouter(String login, String password, String role) throws SQLException {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Le login ne peut pas être vide.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide.");
        }
        // Ici on pourrait ajouter du hachage de mot de passe
        Utilisateur u = new Utilisateur(0, login, password, role);
        utilisateurDAO.ajouter(u);
    }

    public void modifier(int id, String login, String password, String role) throws SQLException {
        if (id <= 0)
            throw new IllegalArgumentException("ID invalide");
        // Validation similaire...
        Utilisateur u = new Utilisateur(id, login, password, role);
        utilisateurDAO.modifier(u);
    }

    public void supprimer(int id) throws SQLException {
        if (id <= 0)
            throw new IllegalArgumentException("ID invalide");
        utilisateurDAO.supprimer(id);
    }
}
