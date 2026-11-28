package ma.est.agenda.dao.bridge;

/** Connexion PostgreSQL. */
public class PostgresConnexion extends ConnexionJdbc {

    public PostgresConnexion(String hote, int port, String base, String utilisateur, String motDePasse) {
        super("org.postgresql.Driver",
                "jdbc:postgresql://" + hote + ":" + port + "/" + base + "?charSet=UTF-8",
                utilisateur, motDePasse);
    }
}
