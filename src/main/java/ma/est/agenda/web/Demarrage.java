package ma.est.agenda.web;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.est.agenda.dao.ContactDao;
import ma.est.agenda.dao.bridge.FournisseurConnexion;
import ma.est.agenda.dao.bridge.PostgresConnexion;
import ma.est.agenda.dao.impl.ContactDaoImpl;
import ma.est.agenda.web.action.Action;
import ma.est.agenda.web.action.AjouterAction;
import ma.est.agenda.web.action.ConfirmerSuppressionAction;
import ma.est.agenda.web.action.DetailAction;
import ma.est.agenda.web.action.FormulaireAjoutAction;
import ma.est.agenda.web.action.FormulaireModificationAction;
import ma.est.agenda.web.action.ListerAction;
import ma.est.agenda.web.action.ModifierAction;
import ma.est.agenda.web.action.ParVilleAction;
import ma.est.agenda.web.action.RechercherAction;
import ma.est.agenda.web.action.PhotoAction;
import ma.est.agenda.web.action.SupprimerAction;
import ma.est.agenda.web.action.VillesAction;
import ma.est.agenda.web.action.ExporterAction;
import ma.est.agenda.service.ContactService;
import ma.est.agenda.service.impl.ContactServiceImpl;

/** Au démarrage : crée le DAO, le service, puis les actions, et publie les actions dans le ServletContext. */
@WebListener
public class Demarrage implements ServletContextListener {

    // Bridge : on choisit le SGBD ici, le DAO ne change pas.
    // PostgreSQL dans Docker (réseau bridge, port 5432 publié sur l'hôte -> localhost).
    private final FournisseurConnexion connexions =
            new PostgresConnexion("localhost", 5432, "contacts", "postgres", "wonderful");

    // MySQL (désactivé) :
    // private final FournisseurConnexion connexions =
    //         new MysqlConnexion("localhost", 3306, "agenda", "app", "secret");

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ContactDao dao = new ContactDaoImpl(connexions);
        ContactService service = new ContactServiceImpl(dao);

        // Photos sur disque : ~/agenda-photos (hors de l'application, elles survivent au redéploiement)
        StockagePhotos photos = new StockagePhotos(Path.of(System.getProperty("user.home"), "agenda-photos"));

        // Clé = "MÉTHODE /chemin" (lue par le FrontController)
        Map<String, Action> actions = new HashMap<>();
        actions.put("GET /", new ListerAction(service));
        actions.put("GET /detail", new DetailAction(service));
        actions.put("GET /rechercher", new RechercherAction(service));
        actions.put("GET /ville", new ParVilleAction(service));
        actions.put("GET /photo", new PhotoAction(service, photos));
        actions.put("GET /villes", new VillesAction(service));
        actions.put("GET /exporter", new ExporterAction(service));
        actions.put("GET /nouveau", new FormulaireAjoutAction());
        actions.put("POST /ajouter", new AjouterAction(service, photos));
        actions.put("GET /modifier", new FormulaireModificationAction(service));
        actions.put("POST /modifier", new ModifierAction(service, photos));
        actions.put("GET /supprimer", new ConfirmerSuppressionAction(service));
        actions.put("POST /supprimer", new SupprimerAction(service, photos));

        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute("actions", actions);
    }
}
