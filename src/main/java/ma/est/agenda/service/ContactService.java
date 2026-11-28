package ma.est.agenda.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Contact;

/** Règles métier de l'agenda. */
public interface ContactService {

    /** Tous les contacts ; la liste renvoyée n'est pas modifiable. */
    List<Contact> lister() throws SQLException;

    /**
     * Ajoute un contact : espaces avant/après supprimés, valeur absente = chaîne vide.
     * photo = nom du fichier déjà enregistré (null ou vide = pas de photo).
     *
     * @throws ValidationException si le nom est vide
     */
    void ajouter(String nom, String telephone, String ville, String photo)
            throws ValidationException, SQLException;

    /** Supprime le contact d'identifiant id. */
    void supprimer(int id) throws SQLException;

    /** Le contact d'identifiant id, ou vide s'il n'existe pas. */
    Optional<Contact> trouver(int id) throws SQLException;

    /**
     * Modifie un contact (mêmes règles de nettoyage et de validation que ajouter).
     * photo : null = garder l'ancienne, "" = retirer, sinon le nouveau nom de fichier.
     *
     * @throws ValidationException si le nom est vide
     */
    void modifier(int id, String nom, String telephone, String ville, String photo)
            throws ValidationException, SQLException;

    /** Contacts dont le nom, le téléphone ou la ville contient le terme (sans tenir compte de la casse). */
    List<Contact> rechercher(String terme) throws SQLException;

    /** Contacts d'une ville (sans tenir compte de la casse). */
    List<Contact> listerParVille(String ville) throws SQLException;

    /** Nombre de contacts par ville (villes vides ignorées), triées par nom sans tenir compte de la casse. */
    Map<String, Integer> compterParVille() throws SQLException;
}
