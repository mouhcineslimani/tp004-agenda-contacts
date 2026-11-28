package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.ErreurHttp;

/** GET /contacts/supprimer?id=N : page « Êtes-vous sûr ? ». */
public class ConfirmerSuppressionAction implements Action {

    private final ContactService service;

    public ConfirmerSuppressionAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp {
        int id = Requetes.id(req);
        Contact contact = service.trouver(id)
                .orElseThrow(() -> new ErreurHttp(404, "Contact " + id + " introuvable."));
        req.setAttribute("contact", contact);
        return "confirmation";
    }
}
