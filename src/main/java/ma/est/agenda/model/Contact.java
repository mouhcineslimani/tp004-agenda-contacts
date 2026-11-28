package ma.est.agenda.model;

/** Une ligne de la table contact. */
public class Contact {

    private int id;
    private String nom;
    private String telephone;
    private String ville;
    /** Nom du fichier de la photo (vide = pas de photo). */
    private String photo = "";

    public Contact() {
    }

    public Contact(String nom, String telephone, String ville) {
        this.nom = nom;
        this.telephone = telephone;
        this.ville = ville;
    }

    public Contact(int id, String nom, String telephone, String ville) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.ville = ville;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo == null ? "" : photo;
    }
}
