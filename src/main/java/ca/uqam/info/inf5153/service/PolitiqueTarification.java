package ca.uqam.info.inf5153.service;

import ca.uqam.info.inf5153.domain.Inscription;
import java.math.BigDecimal;

/**
 * Strategie de calcul du prix d'une inscription.
 */
public interface PolitiqueTarification {
    /**
     * Calcule le prix a payer pour une inscription.
     *
     * @param i inscription
     * @return le prix, en dollars
     */
    BigDecimal calculerPrix(Inscription i);
}
