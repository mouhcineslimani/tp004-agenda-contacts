package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.ContactService;

/** GET /contacts : tous les contacts. */
public class ListerAction implements Action {

    private final ContactService service;

    public ListerAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws SQLException {
        req.setAttribute("titre", "Agenda de contacts");
        req.setAttribute("contacts", service.lister());
        return "liste";
    }
}
