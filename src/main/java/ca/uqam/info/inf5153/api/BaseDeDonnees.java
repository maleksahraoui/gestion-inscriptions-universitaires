package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.depot.Depot;
import ca.uqam.info.inf5153.depot.DepotEnMemoire;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.service.FacturationService;
import ca.uqam.info.inf5153.service.SessionService;
import ca.uqam.info.inf5153.service.impl.FacturationServiceImpl;
import ca.uqam.info.inf5153.service.impl.InscriptionServiceImpl;
import ca.uqam.info.inf5153.service.impl.SessionServiceImpl;
import ca.uqam.info.inf5153.service.impl.TarificationParCredit;
import jakarta.inject.Singleton;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Classe chargee de la persistance en memoire de toutes les entites de l'API.
 *
 * <p>Une seule instance est partagee par toutes les ressources Jersey (voir
 * {@code DependencyBinder}). Elle regroupe les depots et les services
 * qui appliquent les regles d'affaires.</p>
 */
@Singleton
public class BaseDeDonnees {
    /** Date du jour fixe, pour que la session en cours soit toujours l'automne 2026. */
    public static final LocalDate DATE_DU_JOUR = LocalDate.of(2026, 11, 23);

    private final Clock horloge;
    private final Depot<Programme, Integer> programmes =
            new DepotEnMemoire<>(Programme::getCode);
    private final Depot<Cours, String> cours = new DepotEnMemoire<>(Cours::getSigle);
    private final Depot<Enseignant, String> enseignants =
            new DepotEnMemoire<>(Enseignant::getCodeEnseignant);
    private final Depot<Etudiant, String> etudiants =
            new DepotEnMemoire<>(Etudiant::getCodePermanent);
    private final Depot<Session, Integer> sessions =
            new DepotEnMemoire<>(Session::getCodeSession);
    private final Depot<GroupeCours, String> groupesCours =
            new DepotEnMemoire<>(GroupeCours::getIdentifiant);
    private final Depot<Inscription, String> inscriptions =
            new DepotEnMemoire<>(Inscription::getIdentifiant);

    private final SessionService sessionService;
    private final InscriptionServiceImpl inscriptionService;
    private final FacturationService facturationService;

    /**
     * Cree une base de donnees vide et branche les services.
     */
    public BaseDeDonnees() {
        ZoneId zone = ZoneId.of("America/Toronto");
        this.horloge = Clock.fixed(DATE_DU_JOUR.atStartOfDay(zone).toInstant(), zone);
        this.sessionService = new SessionServiceImpl(sessions, horloge);
        this.inscriptionService =
                new InscriptionServiceImpl(inscriptions, groupesCours, sessionService, horloge);
        this.facturationService = new FacturationServiceImpl(
                inscriptionService, sessionService, new TarificationParCredit());
    }

    /**
     * Retourne l'horloge de l'API (date du jour fixe).
     *
     * @return horloge
     */
    public Clock getHorloge() {
        return horloge;
    }

    /**
     * Retourne le depot des programmes.
     *
     * @return programmes
     */
    public Depot<Programme, Integer> getProgrammes() {
        return programmes;
    }

    /**
     * Retourne le depot des cours.
     *
     * @return cours
     */
    public Depot<Cours, String> getCours() {
        return cours;
    }

    /**
     * Retourne le depot des enseignants.
     *
     * @return enseignants
     */
    public Depot<Enseignant, String> getEnseignants() {
        return enseignants;
    }

    /**
     * Retourne le depot des etudiants.
     *
     * @return etudiants
     */
    public Depot<Etudiant, String> getEtudiants() {
        return etudiants;
    }

    /**
     * Retourne le depot des sessions.
     *
     * @return sessions
     */
    public Depot<Session, Integer> getSessions() {
        return sessions;
    }

    /**
     * Retourne le depot des groupes-cours.
     *
     * @return groupesCours
     */
    public Depot<GroupeCours, String> getGroupesCours() {
        return groupesCours;
    }

    /**
     * Retourne le depot des inscriptions.
     *
     * @return inscriptions
     */
    public Depot<Inscription, String> getInscriptions() {
        return inscriptions;
    }

    /**
     * Retourne le service des sessions (session en cours, annee courante).
     *
     * @return sessionService
     */
    public SessionService getSessionService() {
        return sessionService;
    }

    /**
     * Retourne le service des inscriptions, qui applique les regles d'affaires.
     *
     * @return inscriptionService
     */
    public InscriptionServiceImpl getInscriptionService() {
        return inscriptionService;
    }

    /**
     * Retourne le service de facturation.
     *
     * @return facturationService
     */
    public FacturationService getFacturationService() {
        return facturationService;
    }
}
