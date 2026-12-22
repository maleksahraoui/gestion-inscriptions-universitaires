package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.service.InscriptionObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Observateur concret : garde l'historique des inscriptions et des abandons.
 */
public class JournalInscriptions implements InscriptionObserver {
    private final List<String> entrees = new ArrayList<>();

    /**
     * Cree un observateur sans aucune entree.
     */
    public JournalInscriptions() {
        // Liste initialement vide.
    }

    @Override
    public void inscriptionCreee(Inscription inscription) {
        entrees.add("INSCRIPTION " + inscription.getEtudiant().getCodePermanent()
                + " -> " + inscription.getGroupeCours().getIdentifiant());
    }

    @Override
    public void inscriptionAbandonnee(Inscription inscription) {
        entrees.add("ABANDON " + inscription.getEtudiant().getCodePermanent()
                + " -> " + inscription.getGroupeCours().getIdentifiant());
    }

    /**
     * Retourne les entrees du journal, dans l'ordre ou elles ont ete recues.
     *
     * @return copie non modifiable des entrees
     */
    public List<String> getEntrees() {
        return List.copyOf(entrees);
    }
}
