package ma.est.agenda.dao.bridge;

/** Connexion MySQL. */
public class MysqlConnexion extends ConnexionJdbc {

    public MysqlConnexion(String hote, int port, String base, String utilisateur, String motDePasse) {
        super("com.mysql.cj.jdbc.Driver",
                "jdbc:mysql://" + hote + ":" + port + "/" + base + "?characterEncoding=UTF-8",
                utilisateur, motDePasse);
    }
}
