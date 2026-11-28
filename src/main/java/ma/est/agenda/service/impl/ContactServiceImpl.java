package ma.est.agenda.service.impl;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import ma.est.agenda.dao.ContactDao;
import ma.est.agenda.exception.ValidationException;
import ma.est.agenda.model.Contact;
import ma.est.agenda.service.ContactService;

public class ContactServiceImpl implements ContactService {

    private static final Pattern TELEPHONE = Pattern.compile("[0-9+ .\\-()]{6,20}");

    private final ContactDao dao;

    public ContactServiceImpl(ContactDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Contact> lister() throws SQLException {
        return Collections.unmodifiableList(dao.lister());
    }

    @Override
    public void ajouter(String nom, String telephone, String ville, String photo)
            throws ValidationException, SQLException {
        Contact contact = valider(nom, telephone, ville);
        contact.setPhoto(photo);
        dao.ajouter(contact);
    }

    @Override
    public Optional<Contact> trouver(int id) throws SQLException {
        return dao.trouver(id);
    }

    @Override
    public void modifier(int id, String nom, String telephone, String ville, String photo)
            throws ValidationException, SQLException {
        Contact contact = valider(nom, telephone, ville);
        contact.setId(id);
        // null = on garde la photo actuelle
        contact.setPhoto(photo != null ? photo
                : dao.trouver(id).map(Contact::getPhoto).orElse(""));
        dao.modifier(contact);
    }

    @Override
    public List<Contact> rechercher(String terme) throws SQLException {
        String t = nettoyer(terme).toLowerCase();
        if (t.isEmpty()) {
            return lister();
        }
        return dao.lister().stream()
                .filter(c -> c.getNom().toLowerCase().contains(t)
                        || c.getTelephone().toLowerCase().contains(t)
                        || c.getVille().toLowerCase().contains(t))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public List<Contact> listerParVille(String ville) throws SQLException {
        String v = nettoyer(ville);
        return dao.lister().stream()
                .filter(c -> c.getVille().equalsIgnoreCase(v))
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public Map<String, Integer> compterParVille() throws SQLException {
        Map<String, Integer> villes = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Contact c : dao.lister()) {
            if (!c.getVille().isEmpty()) {
                villes.merge(c.getVille(), 1, Integer::sum);
            }
        }
        return Collections.unmodifiableMap(villes);
    }

    /** Nettoie les valeurs et construit le contact, ou refuse si le nom est vide. */
    private static Contact valider(String nom, String telephone, String ville)
            throws ValidationException {
        String n = nettoyer(nom);
        if (n.isEmpty()) {
            throw new ValidationException("Le nom est obligatoire.");
        }
        String tel = nettoyer(telephone);
        if (!tel.isEmpty() && !TELEPHONE.matcher(tel).matches()) {
            throw new ValidationException("Téléphone invalide (chiffres, espaces, + . - ( ) ; 6 à 20 caractères).");
        }
        return new Contact(n, tel, nettoyer(ville));
    }

    @Override
    public void supprimer(int id) throws SQLException {
        dao.supprimer(id);
    }

    private static String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }
}
