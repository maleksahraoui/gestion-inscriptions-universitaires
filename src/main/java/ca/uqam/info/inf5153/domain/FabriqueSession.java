package ca.uqam.info.inf5153.domain;

/**
 * Patron Factory Method : createur abstrait des sessions.
 *
 * <p>{@link #creerSession(int)} valide l'annee, appelle la methode de fabrication
 * {@link #fabriquer(int)}, puis verifie que la session produite est bien du type
 * annonce. Chaque sous-classe ({@link FabriqueSessionHiver}, {@link FabriqueSessionEte},
 * {@link FabriqueSessionAutomne}) decide du code et du calendrier de sa session.</p>
 *
 * <p>{@link #depuisCode(int)} lit un code AAAAS, choisit la bonne fabrique et cree la
 * session : {@code FabriqueSession.depuisCode(20263)} donne l'automne 2026.</p>
 */
public abstract class FabriqueSession {
    /** Plus petite annee acceptee (quatre chiffres). */
    public static final int ANNEE_MIN = 1000;
    /** Plus grande annee acceptee (quatre chiffres). */
    public static final int ANNEE_MAX = 9999;

    /**
     * Constructeur pour les sous-classes.
     */
    protected FabriqueSession() {
        // Les fabriques concretes n'ont pas d'etat.
    }

    /**
     * Methode de fabrication : cree la session de cette fabrique pour une annee deja validee.
     *
     * @param annee annee civile AAAA
     * @return la session creee
     */
    protected abstract Session fabriquer(int annee);

    /**
     * Retourne le type de session que produit cette fabrique.
     *
     * @return hiver, ete ou automne
     */
    public abstract TypeSession getType();

    /**
     * Cree la session de cette fabrique pour une annee.
     *
     * @param annee annee civile AAAA
     * @return la session creee
     * @throws IllegalArgumentException si l'annee est hors de l'intervalle accepte
     * @throws IllegalStateException si la fabrique produit une session d'un autre type
     */
    public final Session creerSession(int annee) {
        if (annee < ANNEE_MIN || annee > ANNEE_MAX) {
            throw new IllegalArgumentException("Annee de session invalide : " + annee
                    + " (attendu entre " + ANNEE_MIN + " et " + ANNEE_MAX + ")");
        }
        Session session = fabriquer(annee);
        if (session.getType() != getType() || session.getAnnee() != annee) {
            throw new IllegalStateException("La fabrique " + getType()
                    + " a produit une session inattendue : " + session.getCodeSession());
        }
        return session;
    }

    /**
     * Retourne la fabrique concrete d'un type de session.
     *
     * @param type hiver, ete ou automne
     * @return la fabrique qui produit ce type de session
     */
    public static FabriqueSession pour(TypeSession type) {
        return switch (type) {
            case HIVER -> new FabriqueSessionHiver();
            case ETE -> new FabriqueSessionEte();
            case AUTOMNE -> new FabriqueSessionAutomne();
        };
    }

    /**
     * Cree une session a partir de son code AAAAS.
     *
     * @param codeSession code a cinq chiffres, par exemple 20263
     * @return la session correspondante, avec le calendrier de sa fabrique
     * @throws IllegalArgumentException si le code n'a pas le format AAAAS, si son dernier
     *     chiffre n'est pas 1, 2 ou 3, ou si son annee est hors de l'intervalle accepte
     */
    public static Session depuisCode(int codeSession) {
        if (codeSession < 10000 || codeSession > 99999) {
            throw new IllegalArgumentException(
                    "Code de session invalide : " + codeSession + " (format attendu AAAAS)");
        }
        TypeSession type = TypeSession.depuisChiffre(codeSession % 10);
        return pour(type).creerSession(codeSession / 10);
    }

    /**
     * Calcule le code AAAAS d'une session.
     *
     * @param annee annee civile AAAA
     * @param chiffre 1 (hiver), 2 (ete) ou 3 (automne)
     * @return le code de session
     */
    protected static int code(int annee, int chiffre) {
        return annee * 10 + chiffre;
    }
}
