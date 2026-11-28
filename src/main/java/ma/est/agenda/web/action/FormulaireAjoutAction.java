package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.model.Contact;

/** GET /contacts/nouveau : formulaire vide. */
public class FormulaireAjoutAction implements Action {

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        req.setAttribute("titre", "Ajouter un contact");
        req.setAttribute("cible", "ajouter");
        req.setAttribute("contact", new Contact("", "", ""));
        return "formulaire";
    }
}
