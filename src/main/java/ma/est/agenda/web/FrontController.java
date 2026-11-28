package ma.est.agenda.web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.est.agenda.web.action.Action;

/** Front Controller : point d'entrée unique, choisit l'action selon « MÉTHODE /chemin ». */
@WebServlet("/contacts/*")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class FrontController extends HttpServlet {

    private Map<String, Action> actions;

    /** Les actions sont créées par le listener Demarrage et lues ici dans le ServletContext. */
    @Override
    @SuppressWarnings("unchecked")
    public void init() throws ServletException {
        actions = (Map<String, Action>) getServletContext().getAttribute("actions");
        if (actions == null) {
            throw new ServletException("actions absentes du ServletContext");
        }
    }

    /** Une seule méthode pour tout : la clé de l'action contient déjà GET ou POST. */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String chemin = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Action action = actions.get(req.getMethod() + " " + chemin);
        if (action == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Action inconnue : " + chemin);
            return;
        }
        String resultat;
        try {
            resultat = action.executer(req, resp);
        } catch (ErreurHttp e) {
            resp.sendError(e.getCode(), e.getMessage());
            return;
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        if (resultat == null) {
            return; // l'action a écrit la réponse elle-même
        }
        if (resultat.startsWith(Action.REDIRECTION)) {
            resp.sendRedirect(req.getContextPath() + resultat.substring(Action.REDIRECTION.length()));
        } else {
            // Message "flash" : posé en session avant une redirection, affiché une seule fois
            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("flash") != null) {
                req.setAttribute("flash", session.getAttribute("flash"));
                session.removeAttribute("flash");
            }
            req.getRequestDispatcher("/WEB-INF/vues/" + resultat + ".jsp").forward(req, resp);
        }
    }
}
