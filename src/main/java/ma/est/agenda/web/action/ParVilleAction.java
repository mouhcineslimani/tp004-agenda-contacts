package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.ErreurHttp;

/** GET /contacts/ville?nom=Tanger : contacts d'une ville. */
public class ParVilleAction implements Action {

    private final ContactService service;

    public ParVilleAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp {
        String nom = req.getParameter("nom");
        if (nom == null || nom.isBlank()) {
            throw new ErreurHttp(400, "Paramètre nom (ville) manquant.");
        }
        req.setAttribute("titre", "Contacts de " + nom.trim());
        req.setAttribute("contacts", service.listerParVille(nom));
        return "liste";
    }
}
