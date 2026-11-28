package ma.est.agenda.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import ma.est.agenda.dao.UtilisateurDao;
import ma.est.agenda.dao.bridge.FournisseurConnexion;
import ma.est.agenda.model.Utilisateur;

/** Implémentation JDBC (même bridge que ContactDaoImpl : PostgreSQL ou MySQL). */
public class UtilisateurDaoImpl implements UtilisateurDao {

    private static final String SQL_TROUVER =
            "SELECT id, login, mot_de_passe FROM utilisateur WHERE login = ?";
    private static final String SQL_AJOUTER =
            "INSERT INTO utilisateur (login, mot_de_passe) VALUES (?, ?)";

    private final FournisseurConnexion connexions;

    public UtilisateurDaoImpl(FournisseurConnexion connexions) {
        this.connexions = connexions;
    }

    @Override
    public Optional<Utilisateur> trouverParLogin(String login) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_TROUVER)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Utilisateur(
                            rs.getInt("id"), rs.getString("login"), rs.getString("mot_de_passe")));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void ajouter(String login, String empreinteMotDePasse) throws SQLException {
        try (Connection cnx = connexions.ouvrir();
             PreparedStatement ps = cnx.prepareStatement(SQL_AJOUTER)) {
            ps.setString(1, login);
            ps.setString(2, empreinteMotDePasse);
            ps.executeUpdate();
        }
    }
}
