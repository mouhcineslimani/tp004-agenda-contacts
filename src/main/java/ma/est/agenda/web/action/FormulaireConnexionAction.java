package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.web.Authentification;

/** GET /contacts/connexion : formulaire de connexion (déjà connecté → retour à la liste). */
public class FormulaireConnexionAction implements Action {

    private final Authentification auth;

    public FormulaireConnexionAction(Authentification auth) {
        this.auth = auth;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws java.sql.SQLException {
        if (auth.courant(req) != null) {
            return REDIRECTION + "/contacts";
        }
        req.setAttribute("retour", Requetes.retour(req.getParameter("retour")));
        return "connexion";
    }

    @Override
    public boolean publique() {
        return true;
    }
}
