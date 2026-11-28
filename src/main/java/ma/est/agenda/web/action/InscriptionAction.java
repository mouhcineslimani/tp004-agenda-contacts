package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.service.UtilisateurService;
import ma.est.agenda.web.Authentification;

/** POST /contacts/inscription : crée le compte puis connecte directement l'utilisateur. */
public class InscriptionAction implements Action {

    private final UtilisateurService service;
    private final Authentification auth;

    public InscriptionAction(UtilisateurService service, Authentification auth) {
        this.service = service;
        this.auth = auth;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws SQLException {
        String login = req.getParameter("login");
        try {
            service.inscrire(login, req.getParameter("motDePasse"), req.getParameter("confirmation"));
        } catch (ValidationException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("login", login);
            return "inscription";
        }
        auth.connecter(req, resp, login.trim().toLowerCase(), false);
        Requetes.flash(req, "Compte créé. Bienvenue " + login.trim().toLowerCase() + ".");
        return REDIRECTION + "/contacts";
    }

    @Override
    public boolean publique() {
        return true;
    }
}
