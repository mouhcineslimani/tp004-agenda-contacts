package ma.est.agenda.exception;

/** Donnée refusée par une règle métier. */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
