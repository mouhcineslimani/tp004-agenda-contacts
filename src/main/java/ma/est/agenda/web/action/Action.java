package ma.est.agenda.web.action;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.web.ErreurHttp;

/**
 * Pattern Command : une action = une requête traitée par le FrontController.
 *
 * <p>Retourne soit le nom d'une vue ("liste" → /WEB-INF/vues/liste.jsp),
 * soit "redirect:/chemin" pour une redirection (chemin relatif à l'application),
 * soit null si l'action a déjà écrit la réponse elle-même (ex. : export CSV).
 */
public interface Action {

    String REDIRECTION = "redirect:";

    String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp, IOException;

    /** Vrai si l'action est accessible sans être connecté (connexion, inscription). */
    default boolean publique() {
        return false;
    }
}
