package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.UtilisateurService;
import ma.est.agenda.web.Authentification;

/** POST /contacts/connexion : vérifie le mot de passe, ouvre la session (+ cookie "souvenir" si coché). */
public class ConnexionAction implements Action {

    private final UtilisateurService service;
    private final Authentification auth;

    public ConnexionAction(UtilisateurService service, Authentification auth) {
        this.service = service;
        this.auth = auth;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws SQLException {
        String login = req.getParameter("login");
        String retour = Requetes.retour(req.getParameter("retour"));
        if (service.authentifier(login, req.getParameter("motDePasse")).isEmpty()) {
            req.setAttribute("erreur", "Identifiant ou mot de passe incorrect.");
            req.setAttribute("login", login);
            req.setAttribute("retour", retour);
            return "connexion";
        }
        auth.connecter(req, resp, login.trim().toLowerCase(), req.getParameter("souvenir") != null);
        Requetes.flash(req, "Bienvenue " + login.trim().toLowerCase() + ".");
        return REDIRECTION + retour;
    }

    @Override
    public boolean publique() {
        return true;
    }
}
