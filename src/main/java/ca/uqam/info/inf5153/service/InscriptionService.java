package ca.uqam.info.inf5153.service;

import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Services lies aux inscriptions.
 */
public interface InscriptionService {
    /**
     * Inscrit un etudiant a un groupe-cours en appliquant les regles d'affaires.
     *
     * @param e etudiant
     * @param gc groupe-cours
     * @return l'inscription creee
     * @throws ca.uqam.info.inf5153.domain.RegleInscriptionException si une regle est violee
     */
    Inscription inscrire(Etudiant e, GroupeCours gc);

    /**
     * Abandonne une inscription.
     *
     * @param i inscription a abandonner
     * @param date date de l'abandon
     */
    void abandonner(Inscription i, LocalDate date);

    /**
     * Retourne les inscriptions d'un etudiant a une session (actives ou non).
     *
     * @param e etudiant
     * @param s session
     * @return les inscriptions correspondantes
     */
    List<Inscription> getInscriptions(Etudiant e, Session s);

    /**
     * Retourne les inscriptions a un groupe-cours (actives ou non).
     *
     * @param gc groupe-cours
     * @return les inscriptions correspondantes
     */
    List<Inscription> getInscriptions(GroupeCours gc);

    /**
     * Retourne les inscriptions actives d'une session.
     *
     * @param s session
     * @return les inscriptions actives de la session
     */
    List<Inscription> getInscriptionsActives(Session s);

    /**
     * Retourne les cours d'un programme enseignes durant la session en cours.
     *
     * @param p programme
     * @return les cours du programme ayant au moins un groupe cette session, tries par sigle
     */
    List<Cours> getCoursProgrammeSessionCourante(Programme p);

    /**
     * Compte les etudiants inscrits a un groupe-cours durant la session en cours.
     *
     * @param gc groupe-cours
     * @return le nombre d'inscriptions actives, ou 0 si le groupe n'est pas de la session en cours
     */
    int compterInscritsSessionCourante(GroupeCours gc);

    /**
     * Trouve le programme ayant le plus d'inscriptions durant la session en cours.
     *
     * @return le programme, ou vide s'il n'y a aucune inscription active
     */
    Optional<Programme> getProgrammePlusInscritsSessionCourante();
}
