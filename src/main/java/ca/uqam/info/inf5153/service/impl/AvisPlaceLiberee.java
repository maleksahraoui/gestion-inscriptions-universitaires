package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.service.InscriptionObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Observateur concret : publie un avis chaque fois qu'un abandon libere une place
 * dans un groupe-cours. Les nouvelles inscriptions sont ignorees.
 */
public class AvisPlaceLiberee implements InscriptionObserver {
    private final List<String> avis = new ArrayList<>();

    /**
     * Cree un observateur sans aucune entree.
     */
    public AvisPlaceLiberee() {
        // Liste initialement vide.
    }

    @Override
    public void inscriptionCreee(Inscription inscription) {
        // Une nouvelle inscription ne libere aucune place.
    }

    @Override
    public void inscriptionAbandonnee(Inscription inscription) {
        GroupeCours gc = inscription.getGroupeCours();
        avis.add("Une place s'est liberee dans le groupe " + gc.getIdentifiant());
    }

    /**
     * Retourne les avis publies, dans l'ordre.
     *
     * @return copie non modifiable des avis
     */
    public List<String> getAvis() {
        return List.copyOf(avis);
    }
}
