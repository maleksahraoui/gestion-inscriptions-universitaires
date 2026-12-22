package ca.uqam.info.inf5153.service;

/**
 * Sujet observable des evenements d'inscription (patron Observer).
 */
public interface InscriptionSujet {
    /**
     * Abonne un observateur. Un meme observateur n'est abonne qu'une fois.
     *
     * @param observateur observateur a abonner
     */
    void ajouterObservateur(InscriptionObserver observateur);

    /**
     * Desabonne un observateur. Sans effet s'il n'etait pas abonne.
     *
     * @param observateur observateur a desabonner
     */
    void retirerObservateur(InscriptionObserver observateur);
}
