package ma.est.agenda.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import ma.est.agenda.model.Contact;

/** Accès à la table contact. */
public interface ContactDao {

    /** Tous les contacts, triés par nom. */
    List<Contact> lister() throws SQLException;

    /** Insère le contact ; l'id est donné par la base. */
    void ajouter(Contact contact) throws SQLException;

    /** Supprime le contact ; sans effet si l'id n'existe pas. */
    void supprimer(int id) throws SQLException;

    /** Le contact d'identifiant id, ou vide s'il n'existe pas. */
    Optional<Contact> trouver(int id) throws SQLException;

    /** Met à jour nom, téléphone et ville du contact portant cet id. */
    void modifier(Contact contact) throws SQLException;
}
