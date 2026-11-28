package ma.est.agenda.web.action;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;

/** GET /contacts/exporter : télécharge tous les contacts en CSV (séparateur ; pour Excel). */
public class ExporterAction implements Action {

    private final ContactService service;

    public ExporterAction(ContactService service) {
        this.service = service;
    }

    @Override
    public String executer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, IOException {
        resp.setContentType("text/csv");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"contacts.csv\"");
        PrintWriter out = resp.getWriter();
        out.print('\uFEFF'); // BOM : Excel reconnaît l'UTF-8
        out.print("Nom;Téléphone;Ville\r\n");
        for (Contact c : service.lister()) {
            out.print(champ(c.getNom()) + ";" + champ(c.getTelephone()) + ";" + champ(c.getVille()) + "\r\n");
        }
        return null; // réponse déjà écrite
    }

    /** Entoure de guillemets, double les guillemets, neutralise =,+,-,@ en début (injection de formule). */
    private static String champ(String valeur) {
        String v = valeur;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0 && !v.matches("[+]?[0-9 .\\-()]+")) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
