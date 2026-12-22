package ca.uqam.info.inf5153.domain;

import ca.uqam.info.inf5153.service.PolitiqueTarification;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Facture d'un etudiant pour une session.
 *
 * <p>Regroupe les inscriptions de l'etudiant a cette session. Le montant total est
 * la somme des prix par groupe-cours.</p>
 */
public class Facture {
    /** Nombre maximal d'inscriptions sur une facture (4 cours par session). */
    public static final int MAX_INSCRIPTIONS = 4;

    private final Etudiant etudiant;
    private final Session session;
    private final List<Inscription> inscriptions;

    /**
     * Cree une facture.
     *
     * @param etudiant etudiant facture
     * @param session session facturee
     * @param inscriptions inscriptions de l'etudiant a cette session
     * @throws IllegalArgumentException si une inscription n'appartient pas a l'etudiant
     *     ou a la session, ou si le nombre d'inscriptions est invalide
     */
    public Facture(Etudiant etudiant, Session session, List<Inscription> inscriptions) {
        this.etudiant = Objects.requireNonNull(etudiant, "etudiant");
        this.session = Objects.requireNonNull(session, "session");
        Objects.requireNonNull(inscriptions, "inscriptions");
        if (inscriptions.isEmpty() || inscriptions.size() > MAX_INSCRIPTIONS) {
            throw new IllegalArgumentException(
                    "Une facture contient entre 1 et " + MAX_INSCRIPTIONS + " inscriptions");
        }
        for (Inscription i : inscriptions) {
            if (!i.getEtudiant().equals(etudiant) || !i.getSession().equals(session)) {
                throw new IllegalArgumentException("L'inscription " + i.getIdentifiant()
                        + " n'appartient pas a cet etudiant pour cette session");
            }
        }
        this.inscriptions = List.copyOf(inscriptions);
    }

    /**
     * Retourne l'etudiant facture.
     *
     * @return etudiant
     */
    public Etudiant getEtudiant() {
        return etudiant;
    }

    /**
     * Retourne la session facturee.
     *
     * @return session
     */
    public Session getSession() {
        return session;
    }

    /**
     * Retourne les inscriptions facturees.
     *
     * @return inscriptions
     */
    public List<Inscription> getInscriptions() {
        return inscriptions;
    }

    /**
     * Calcule le montant total de la facture.
     *
     * @param p politique de tarification a appliquer a chaque inscription
     * @return la somme des prix des inscriptions
     */
    public BigDecimal getMontantTotal(PolitiqueTarification p) {
        return inscriptions.stream()
                .map(p::calculerPrix)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return "Facture{etudiant=" + etudiant.getCodePermanent() + ", session="
                + session.getCodeSession() + ", nbInscriptions=" + inscriptions.size() + "}";
    }
}
