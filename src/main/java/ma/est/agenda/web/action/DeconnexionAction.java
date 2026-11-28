package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.web.Authentification;

/** POST /contacts/deconnexion : détruit la session et efface le cookie "souvenir". */
public class DeconnexionAction implements Action {

    private final Authentification auth;

    public DeconnexionAction(Authentification auth) {
        this.auth = auth;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        auth.deconnecter(req, resp);
        Requetes.flash(req, "Vous êtes déconnecté."); // nouvelle session, pour afficher ce message
        return REDIRECTION + "/contacts/connexion";
    }

    @Override
    public boolean publique() {
        return true;
    }
}
