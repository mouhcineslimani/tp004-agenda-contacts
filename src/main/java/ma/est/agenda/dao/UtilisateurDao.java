package ma.est.agenda.dao;

import java.sql.SQLException;
import java.util.Optional;

import ma.est.agenda.model.Utilisateur;

/** Accès à la table utilisateur. */
public interface UtilisateurDao {

    /** L'utilisateur portant ce login (déjà en minuscules), ou vide. */
    Optional<Utilisateur> trouverParLogin(String login) throws SQLException;

    /** Insère le compte ; l'id est donné par la base. */
    void ajouter(String login, String empreinteMotDePasse) throws SQLException;
}
