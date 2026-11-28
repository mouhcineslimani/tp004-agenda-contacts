package ma.est.agenda.service;

import java.sql.SQLException;
import java.util.Optional;

import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Utilisateur;

/** Comptes et authentification. */
public interface UtilisateurService {

    /**
     * Crée un compte. Le login est mis en minuscules.
     *
     * @throws ValidationException login invalide ou déjà pris, mot de passe trop court,
     *                             confirmation différente
     */
    void inscrire(String login, String motDePasse, String confirmation)
            throws ValidationException, SQLException;

    /** Vérifie login + mot de passe ; vide si l'un des deux est faux (même réponse dans les deux cas). */
    Optional<Utilisateur> authentifier(String login, String motDePasse) throws SQLException;

    /** Le compte existe-t-il encore ? (utilisé pour valider le cookie « se souvenir de moi ») */
    boolean existe(String login) throws SQLException;
}
