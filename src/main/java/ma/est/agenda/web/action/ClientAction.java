package ma.est.agenda.web.action;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /contacts/client : page exemple, la liste est construite côté navigateur (JavaScript + /contacts/api). */
public class ClientAction implements Action {

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp) {
        return "client";
    }
}
