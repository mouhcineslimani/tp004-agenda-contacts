package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.ContactService;

/** GET /contacts/rechercher?q=texte : recherche dans nom, téléphone et ville. */
public class RechercherAction implements Action {

    private final ContactService service;

    public RechercherAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws SQLException {
        String q = req.getParameter("q");
        req.setAttribute("titre", "Recherche : " + (q == null ? "" : q.trim()));
        req.setAttribute("recherche", q == null ? "" : q.trim());
        req.setAttribute("contacts", service.rechercher(q));
        return "liste";
    }
}
