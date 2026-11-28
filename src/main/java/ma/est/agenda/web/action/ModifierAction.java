package ma.est.agenda.web.action;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.ErreurHttp;
import ma.est.agenda.web.StockagePhotos;

/**
 * POST /contacts/modifier : met à jour le contact.
 * Photo : nouveau fichier = remplace ; case "supprimer la photo" = retire ; sinon on garde l'ancienne.
 */
public class ModifierAction implements Action {

    private final ContactService service;
    private final StockagePhotos photos;

    public ModifierAction(ContactService service, StockagePhotos photos) {
        this.service = service;
        this.photos = photos;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ErreurHttp, IOException {
        int id = Requetes.id(req);
        Contact ancien = service.trouver(id)
                .orElseThrow(() -> new ErreurHttp(404, "Contact " + id + " introuvable."));
        String nom = req.getParameter("nom");
        String telephone = req.getParameter("telephone");
        String ville = req.getParameter("ville");
        String nouvelle = null;
        try {
            nouvelle = photos.enregistrer(req);
            String photo = nouvelle;
            if (photo == null && req.getParameter("supprimerPhoto") != null) {
                photo = ""; // retirer
            }
            service.modifier(id, nom, telephone, ville, photo);
            if (photo != null) {
                photos.supprimer(ancien.getPhoto()); // l'ancien fichier ne sert plus
            }
        } catch (ValidationException e) {
            photos.supprimer(nouvelle);
            Contact contact = new Contact(id, nom, telephone, ville);
            contact.setPhoto(ancien.getPhoto());
            req.setAttribute("titre", "Modifier un contact");
            req.setAttribute("cible", "modifier");
            req.setAttribute("contact", contact);
            req.setAttribute("erreur", e.getMessage());
            return "formulaire";
        }
        Requetes.flash(req, "Contact modifié.");
        return REDIRECTION + "/contacts/detail?id=" + id;
    }
}
