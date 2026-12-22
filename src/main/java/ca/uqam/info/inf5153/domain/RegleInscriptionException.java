package ca.uqam.info.inf5153.domain;

/**
 * Levee quand une inscription viole une regle d'affaires.
 */
public class RegleInscriptionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Cree l'exception.
     *
     * @param message description de la regle violee
     */
    public RegleInscriptionException(String message) {
        super(message);
    }
}
