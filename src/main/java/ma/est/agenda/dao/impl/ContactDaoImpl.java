package ma.est.agenda.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ma.est.agenda.dao.ContactDao;
import ma.est.agenda.dao.bridge.FournisseurConnexion;
import ma.est.agenda.model.Contact;

/** Implémentation JDBC : chaque méthode ouvre sa connexion et la ferme. */
public class ContactDaoImpl implements ContactDao {

    private static final String SQL_LISTER =
            "SELECT id, nom, telephone, ville, photo FROM contact ORDER BY nom";
    private static final String SQL_AJOUTER =
            "INSERT INTO contact (nom, telephone, ville, photo) VALUES (?, ?, ?, ?)";

    private static final String SQL_TROUVER =
            "SELECT id, nom, telephone, ville, photo FROM contact WHERE id = ?";
    private static final String SQL_MODIFIER =
            "UPDATE contact SET nom = ?, telephone = ?, ville = ?, photo = ? WHERE id = ?";
    private static final String SQL_SUPPRIMER =
            "DELETE FROM contact WHERE id = ?";

    // Bridge : le DAO (abstraction) délègue l'accès au SGBD à un FournisseurConnexion.
    private final FournisseurConnexion connexions;

    public ContactDaoImpl(FournisseurConnexion connexions) {
        this.connexions = connexions;
    }

    @Override
    public List<Contact> lister() throws SQLException {
        List<Contact> contacts = new ArrayList<>();
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_LISTER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                contacts.add(ligne(rs));
            }
        }
        return contacts;
    }

    @Override
    public void ajouter(Contact contact) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_AJOUTER)) {
            ps.setString(1, contact.getNom());
            ps.setString(2, contact.getTelephone());
            ps.setString(3, contact.getVille());
            ps.setString(4, contact.getPhoto());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_SUPPRIMER)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Contact> trouver(int id) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_TROUVER)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(ligne(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void modifier(Contact contact) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_MODIFIER)) {
            ps.setString(1, contact.getNom());
            ps.setString(2, contact.getTelephone());
            ps.setString(3, contact.getVille());
            ps.setString(4, contact.getPhoto());
            ps.setInt(5, contact.getId());
            ps.executeUpdate();
        }
    }

    private static Contact ligne(ResultSet rs) throws SQLException {
        Contact c = new Contact(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("telephone"),
                rs.getString("ville"));
        c.setPhoto(rs.getString("photo"));
        return c;
    }
}
