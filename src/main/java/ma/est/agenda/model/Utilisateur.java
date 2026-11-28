package ma.est.agenda.model;

/** Un compte qui peut se connecter à l'agenda. */
public class Utilisateur {

    private final int id;
    private final String login;
    private final String motDePasse; // empreinte PBKDF2, jamais le mot de passe en clair

    public Utilisateur(int id, String login, String motDePasse) {
        this.id = id;
        this.login = login;
        this.motDePasse = motDePasse;
    }

    public int getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
}
