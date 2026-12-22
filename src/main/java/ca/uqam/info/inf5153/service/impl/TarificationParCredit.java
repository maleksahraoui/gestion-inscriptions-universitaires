package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.service.PolitiqueTarification;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tarification par credit : prix = nombre de credits du cours x tarif par credit du statut
 * de l'etudiant.
 */
public class TarificationParCredit implements PolitiqueTarification {

    /**
     * Cree la politique de tarification par credit.
     */
    public TarificationParCredit() {
        // Aucun etat : les tarifs sont portes par StatutEtudiant.
    }

    @Override
    public BigDecimal calculerPrix(Inscription i) {
        BigDecimal tarif = i.getEtudiant().getStatut().getTarifParCredit();
        return tarif.multiply(BigDecimal.valueOf(i.getNbCredits()))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
