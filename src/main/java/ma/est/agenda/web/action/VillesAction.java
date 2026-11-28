package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.ContactService;

/** GET /contacts/villes : nombre de contacts par ville. */
public class VillesAction implements Action {

    private final ContactService service;

    public VillesAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) throws SQLException {
        req.setAttribute("villes", service.compterParVille());
        return "villes";
    }
}
