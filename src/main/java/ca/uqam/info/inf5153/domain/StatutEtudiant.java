package ca.uqam.info.inf5153.domain;

import java.math.BigDecimal;

/**
 * Statut de residence et de citoyennete d'un etudiant.
 *
 * <p>Remplace l'ancien {@code int statut}. Chaque statut porte son tarif par credit
 * (montants illustratifs).</p>
 */
public enum StatutEtudiant {
    /** Citoyen canadien ou resident permanent domicilie au Quebec. */
    QUEBEC(new BigDecimal("100.00")),
    /** Citoyen canadien ou resident permanent domicilie dans une autre province. */
    CANADA_HORS_QUEBEC(new BigDecimal("300.00")),
    /** Etudiant international. */
    INTERNATIONAL(new BigDecimal("900.00"));

    private final BigDecimal tarifParCredit;

    StatutEtudiant(BigDecimal tarifParCredit) {
        this.tarifParCredit = tarifParCredit;
    }

    /**
     * Retourne le tarif par credit associe au statut en dollars.
     *
     * @return tarifParCredit
     */
    public BigDecimal getTarifParCredit() {
        return tarifParCredit;
    }
}
