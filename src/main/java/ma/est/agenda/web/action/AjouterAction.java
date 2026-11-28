package ma.est.agenda.web.action;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.web.StockagePhotos;

/** POST /contacts/ajouter : crée le contact (avec photo facultative), ou réaffiche le formulaire avec l'erreur. */
public class AjouterAction implements Action {

    private final ContactService service;
    private final StockagePhotos photos;

    public AjouterAction(ContactService service, StockagePhotos photos) {
        this.service = service;
        this.photos = photos;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        String nom = req.getParameter("nom");
        String telephone = req.getParameter("telephone");
        String ville = req.getParameter("ville");
        String photo = null;
        try {
            photo = photos.enregistrer(req);
            service.ajouter(nom, telephone, ville, photo);
        } catch (ValidationException e) {
            photos.supprimer(photo); // pas de fichier orphelin si le nom est refusé
            req.setAttribute("titre", "Ajouter un contact");
            req.setAttribute("cible", "ajouter");
            req.setAttribute("contact", new Contact(nom, telephone, ville));
            req.setAttribute("erreur", e.getMessage());
            return "formulaire";
        }
        Requetes.flash(req, "Contact ajouté.");
        return REDIRECTION + "/contacts";
    }
}
