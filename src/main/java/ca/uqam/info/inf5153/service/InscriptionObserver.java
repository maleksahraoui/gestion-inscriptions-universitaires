package ca.uqam.info.inf5153.service;

import ca.uqam.info.inf5153.domain.Inscription;

/**
 * Observateur des evenements d'inscription (patron Observer).
 *
 * <p>Un observateur s'abonne a un {@link InscriptionSujet} et est averti
 * chaque fois qu'une inscription est creee ou abandonnee avec succes.</p>
 */
public interface InscriptionObserver {
    /**
     * Appelee apres la creation d'une inscription.
     *
     * @param inscription l'inscription qui vient d'etre creee
     */
    void inscriptionCreee(Inscription inscription);

    /**
     * Appelee apres l'abandon d'une inscription.
     *
     * @param inscription l'inscription qui vient d'etre abandonnee
     */
    void inscriptionAbandonnee(Inscription inscription);
}
