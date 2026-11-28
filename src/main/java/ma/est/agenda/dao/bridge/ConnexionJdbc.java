package ma.est.agenda.dao.bridge;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Base commune : charge le driver (WEB-INF/lib) puis ouvre la connexion avec DriverManager. */
abstract class ConnexionJdbc implements FournisseurConnexion {

    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    protected ConnexionJdbc(String classeDriver, String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
        // Dans Tomcat, DriverManager ne voit pas les drivers de WEB-INF/lib : chargement explicite.
        try {
            Class.forName(classeDriver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC introuvable dans WEB-INF/lib : " + classeDriver, e);
        }
    }

    @Override
    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}
