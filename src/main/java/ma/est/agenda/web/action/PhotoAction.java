package ma.est.agenda.web.action;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.ErreurHttp;
import ma.est.agenda.web.StockagePhotos;

/** GET /contacts/photo?id=N : envoie l'image du contact (404 s'il n'en a pas). */
public class PhotoAction implements Action {

    private final ContactService service;
    private final StockagePhotos photos;

    public PhotoAction(ContactService service, StockagePhotos photos) {
        this.service = service;
        this.photos = photos;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp, IOException {
        int id = Requetes.id(req);
        Contact contact = service.trouver(id)
                .orElseThrow(() -> new ErreurHttp(404, "Contact " + id + " introuvable."));
        Path fichier = photos.chemin(contact.getPhoto());
        if (fichier == null || !Files.exists(fichier)) {
            throw new ErreurHttp(404, "Pas de photo.");
        }
        resp.setContentType(StockagePhotos.typeMime(contact.getPhoto()));
        resp.setContentLengthLong(Files.size(fichier));
        // L'URL contient le nom du fichier (&v=...) : il change si la photo change, donc cache sans risque.
        resp.setHeader("Cache-Control", "private, max-age=86400");
        Files.copy(fichier, resp.getOutputStream());
        return null; // réponse déjà écrite
    }
}
