package ma.est.agenda.web.action;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.ErreurHttp;
import ma.est.agenda.web.StockagePhotos;

/** POST /contacts/supprimer : supprime le contact et sa photo, puis retourne à la liste. */
public class SupprimerAction implements Action {

    private final ContactService service;
    private final StockagePhotos photos;

    public SupprimerAction(ContactService service, StockagePhotos photos) {
        this.service = service;
        this.photos = photos;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp {
        int id = Requetes.id(req);
        service.trouver(id).ifPresent(c -> photos.supprimer(c.getPhoto()));
        service.supprimer(id);
        Requetes.flash(req, "Contact supprimé.");
        return REDIRECTION + "/contacts";
    }
}
