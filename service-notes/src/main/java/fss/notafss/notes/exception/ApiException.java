package fss.notafss.notes.exception;

/** Erreur métier portant le code de statut HTTP à renvoyer au client (400, 404, 409, 422, 503...). */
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
