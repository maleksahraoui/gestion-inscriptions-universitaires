package ca.uqam.info.inf5153.service;

import ca.uqam.info.inf5153.domain.AnneeUniversitaire;
import ca.uqam.info.inf5153.domain.Session;
import java.util.List;

/**
 * Services lies aux sessions et a la date du jour.
 */
public interface SessionService {
    /**
     * Retourne la session en cours.
     *
     * @return la session qui contient la date du jour
     * @throws IllegalStateException si aucune session n'est en cours
     */
    Session getSessionCourante();

    /**
     * Retourne les sessions de l'annee universitaire en cours.
     *
     * @return les sessions de l'annee universitaire de la session courante, triees par code
     */
    List<Session> getSessionsAnneeCourante();

    /**
     * Retourne les sessions d'une annee universitaire donnee.
     *
     * @param annee annee universitaire (automne N, hiver N+1, ete N+1)
     * @return les sessions de cette annee presentes dans le depot, triees par code
     *     (donc automne, hiver, puis ete), possiblement vide
     */
    List<Session> getSessionsAnnee(AnneeUniversitaire annee);
}
