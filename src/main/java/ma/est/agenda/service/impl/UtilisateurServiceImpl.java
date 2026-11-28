package ma.est.agenda.service.impl;

import java.sql.SQLException;
import java.util.Optional;
import java.util.regex.Pattern;

import ma.est.agenda.dao.UtilisateurDao;
import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Utilisateur;
import ma.est.agenda.service.UtilisateurService;

public class UtilisateurServiceImpl implements UtilisateurService {

    private static final Pattern LOGIN = Pattern.compile("[a-z0-9._-]{3,30}");
    private static final int MOT_DE_PASSE_MIN = 8;

    /** Empreinte factice : on fait le même calcul pour un login inconnu (ne révèle pas quels logins existent). */
    private static final String FAUSSE_EMPREINTE = MotDePasse.hacher("faux-mot-de-passe");

    private final UtilisateurDao dao;

    public UtilisateurServiceImpl(UtilisateurDao dao) {
        this.dao = dao;
    }

    @Override
    public void inscrire(String login, String motDePasse, String confirmation)
            throws ValidationException, SQLException {
        String l = normaliser(login);
        if (!LOGIN.matcher(l).matches()) {
            throw new ValidationException(
                    "Identifiant : 3 à 30 caractères (lettres, chiffres, point, tiret, souligné).");
        }
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new ValidationException("Mot de passe : " + MOT_DE_PASSE_MIN + " caractères minimum.");
        }
        if (!motDePasse.equals(confirmation)) {
            throw new ValidationException("Les deux mots de passe ne correspondent pas.");
        }
        if (dao.trouverParLogin(l).isPresent()) {
            throw new ValidationException("Cet identifiant est déjà pris.");
        }
        dao.ajouter(l, MotDePasse.hacher(motDePasse));
    }

    @Override
    public Optional<Utilisateur> authentifier(String login, String motDePasse) throws SQLException {
        String mdp = motDePasse == null ? "" : motDePasse;
        Optional<Utilisateur> u = dao.trouverParLogin(normaliser(login));
        boolean ok = MotDePasse.verifier(mdp, u.map(Utilisateur::getMotDePasse).orElse(FAUSSE_EMPREINTE));
        return ok ? u : Optional.empty();
    }

    @Override
    public boolean existe(String login) throws SQLException {
        return dao.trouverParLogin(normaliser(login)).isPresent();
    }

    private static String normaliser(String login) {
        return login == null ? "" : login.trim().toLowerCase();
    }
}
