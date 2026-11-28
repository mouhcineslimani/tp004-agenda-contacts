package ma.est.agenda.web;

/** Erreur à renvoyer au navigateur avec un code HTTP (400, 404...). */
public class ErreurHttp extends Exception {

    private final int code;

    public ErreurHttp(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
