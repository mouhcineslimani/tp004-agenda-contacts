package ma.est.agenda.web.action;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;

/** GET /contacts/api?q=texte : les contacts en JSON (q facultatif), pour le code JavaScript du navigateur. */
public class ApiContactsAction implements Action {

    private final ContactService service;

    public ApiContactsAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        List<Contact> contacts = service.rechercher(req.getParameter("q"));
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();
        out.print("[");
        for (int i = 0; i < contacts.size(); i++) {
            Contact c = contacts.get(i);
            String photo = c.getPhoto().isEmpty() ? ""
                    : req.getContextPath() + "/contacts/photo?id=" + c.getId() + "&v=" + c.getPhoto();
            out.print((i > 0 ? "," : "")
                    + "{\"id\":" + c.getId()
                    + ",\"nom\":" + texte(c.getNom())
                    + ",\"telephone\":" + texte(c.getTelephone())
                    + ",\"ville\":" + texte(c.getVille())
                    + ",\"photo\":" + texte(photo) + "}");
        }
        out.print("]");
        return null; // réponse déjà écrite
    }

    /** Chaîne JSON : guillemets, antislash et caractères de contrôle échappés. */
    private static String texte(String valeur) {
        StringBuilder sb = new StringBuilder("\"");
        for (char ch : valeur.toCharArray()) {
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20 || ch == '\u2028' || ch == '\u2029') {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
