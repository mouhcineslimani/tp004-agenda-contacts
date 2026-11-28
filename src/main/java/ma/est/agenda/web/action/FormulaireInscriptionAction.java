package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /contacts/inscription : formulaire de création de compte. */
public class FormulaireInscriptionAction implements Action {

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        return "inscription";
    }

    @Override
    public boolean publique() {
        return true;
    }
}
