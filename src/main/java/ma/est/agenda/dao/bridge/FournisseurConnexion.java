package ma.est.agenda.dao.bridge;

import java.sql.Connection;
import java.sql.SQLException;

/** Bridge : côté "implémentation" = comment ouvrir une connexion vers un SGBD donné. */
public interface FournisseurConnexion {

    Connection ouvrir() throws SQLException;
}
