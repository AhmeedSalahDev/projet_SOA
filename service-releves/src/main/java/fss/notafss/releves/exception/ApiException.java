package fss.notafss.releves.exception;

/** Erreur portant le code de statut HTTP à renvoyer (400, 404, 500, 503...). */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
