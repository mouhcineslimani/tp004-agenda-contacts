package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import ma.est.agenda.web.ErreurHttp;

/** Petits utilitaires partagés par les actions. */
final class Requetes {

    private Requetes() {
    }

    /** Lit le paramètre "id" : 400 s'il est absent ou invalide. */
    static int id(HttpServletRequest req) throws ErreurHttp {
        String valeur = req.getParameter("id");
        if (valeur == null) {
            throw new ErreurHttp(400, "Paramètre id manquant.");
        }
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new ErreurHttp(400, "Paramètre id invalide : " + valeur);
        }
    }

    /** Message affiché une seule fois sur la prochaine page (stocké en session). */
    static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    /** Chemin de retour après connexion : uniquement une page de /contacts (jamais un autre site). */
    static String retour(String valeur) {
        if (valeur != null && valeur.matches("/contacts(/[A-Za-z0-9_.\\-/]*)?(\\?[A-Za-z0-9_.\\-=&%+]*)?")) {
            return valeur;
        }
        return "/contacts";
    }
}
