package ma.est.agenda.web;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.est.agenda.dao.ContactDao;
import ma.est.agenda.dao.UtilisateurDao;
import ma.est.agenda.dao.impl.UtilisateurDaoImpl;
import ma.est.agenda.service.UtilisateurService;
import ma.est.agenda.service.impl.UtilisateurServiceImpl;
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
import ma.est.agenda.web.action.ApiContactsAction;
import ma.est.agenda.web.action.ClientAction;
import ma.est.agenda.web.action.ConnexionAction;
import ma.est.agenda.web.action.DeconnexionAction;
import ma.est.agenda.web.action.FormulaireConnexionAction;
import ma.est.agenda.web.action.FormulaireInscriptionAction;
import ma.est.agenda.web.action.InscriptionAction;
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

        UtilisateurDao utilisateurDao = new UtilisateurDaoImpl(connexions);
        UtilisateurService utilisateurs = new UtilisateurServiceImpl(utilisateurDao);

        // Clé secrète qui signe le cookie "souvenir". Variable d'environnement AGENDA_SECRET (conseillé) ;
        // sinon clé aléatoire : les cookies "souvenir" ne survivent alors pas à un redémarrage de Tomcat.
        String secretConfig = System.getenv("AGENDA_SECRET");
        byte[] secret = secretConfig != null && secretConfig.length() >= 16
                ? secretConfig.getBytes(java.nio.charset.StandardCharsets.UTF_8)
                : new SecureRandom().generateSeed(32);
        Authentification auth = new Authentification(utilisateurs, secret);

        // Photos sur disque : ~/agenda-photos (hors de l'application, elles survivent au redéploiement)
        StockagePhotos photos = new StockagePhotos(Path.of(System.getProperty("user.home"), "agenda-photos"));

        // Clé = "MÉTHODE /chemin" (lue par le FrontController)
        Map<String, Action> actions = new HashMap<>();
        actions.put("GET /connexion", new FormulaireConnexionAction(auth));
        actions.put("POST /connexion", new ConnexionAction(utilisateurs, auth));
        actions.put("POST /deconnexion", new DeconnexionAction(auth));
        actions.put("GET /inscription", new FormulaireInscriptionAction());
        actions.put("POST /inscription", new InscriptionAction(utilisateurs, auth));
        actions.put("GET /api", new ApiContactsAction(service));
        actions.put("GET /client", new ClientAction());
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
        ctx.setAttribute("authentification", auth);
    }
}
