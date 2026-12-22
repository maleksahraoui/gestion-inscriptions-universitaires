package ca.uqam.info.inf5153.service;

import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Facture;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Services de facturation.
 */
public interface FacturationService {
    /**
     * Genere les factures d'une session.
     *
     * @param s session
     * @return une facture par etudiant ayant au moins une inscription active a la session
     */
    List<Facture> genererFactures(Session s);

    /**
     * Calcule le total facture pour un cours durant la session en cours.
     *
     * @param c cours
     * @return la somme des prix des inscriptions actives a ce cours, tous groupes confondus
     */
    BigDecimal calculerTotalCoursSessionCourante(Cours c);

    /**
     * Calcule le total facture aux etudiants d'un programme durant l'annee en cours.
     *
     * @param p programme
     * @return la somme des factures des etudiants du programme, pour l'annee universitaire
     */
    BigDecimal calculerTotalProgrammeAnneeCourante(Programme p);

    /**
     * Calcule le montant paye par chaque categorie (statut) d'etudiants d'un programme
     * durant une session.
     *
     * @param s session
     * @param p programme
     * @return le montant par statut ; les trois statuts sont toujours presents (0 si aucun)
     */
    Map<StatutEtudiant, BigDecimal> calculerMontantsParStatut(Session s, Programme p);

    /**
     * Calcule le total facture aux etudiants d'un programme durant un ensemble de sessions.
     *
     * @param p programme
     * @param sessions sessions a considerer (par exemple celles d'une annee universitaire)
     * @return la somme des factures des etudiants du programme pour ces sessions
     */
    BigDecimal calculerTotalProgramme(Programme p, List<Session> sessions);
}
