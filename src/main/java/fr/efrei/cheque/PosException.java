package fr.efrei.cheque;

/**
 * Exception métier de base pour toutes les erreurs de communication avec la caisse.
 */
public class PosException extends Exception {

    private final String code;

    public PosException(String code, String message) {
        super(message);
        this.code = code;
    }

    public PosException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** Code d'erreur explicite (ex: ERR_BUSY, ERR_TIMEOUT). */
    public String getCode() {
        return code;
    }
}
