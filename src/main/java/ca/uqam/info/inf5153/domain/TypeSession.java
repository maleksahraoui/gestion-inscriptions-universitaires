package ca.uqam.info.inf5153.domain;

/**
 * Type de session, deduit du dernier chiffre du code de session (format AAAAS).
 */
public enum TypeSession {
    /** Session d'hiver (chiffre 1). */
    HIVER,
    /** Session d'ete (chiffre 2). */
    ETE,
    /** Session d'automne (chiffre 3). */
    AUTOMNE;

    /**
     * Convertit le dernier chiffre d'un code de session en type de session.
     *
     * @param c chiffre de la session : 1, 2 ou 3
     * @return le type de session correspondant
     * @throws IllegalArgumentException si le chiffre n'est pas 1, 2 ou 3
     */
    public static TypeSession depuisChiffre(int c) {
        return switch (c) {
            case 1 -> HIVER;
            case 2 -> ETE;
            case 3 -> AUTOMNE;
            default -> throw new IllegalArgumentException(
                    "Chiffre de session invalide : " + c + " (attendu 1, 2 ou 3)");
        };
    }
}
