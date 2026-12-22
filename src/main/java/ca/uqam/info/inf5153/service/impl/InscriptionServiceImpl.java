package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.depot.Depot;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import ca.uqam.info.inf5153.service.InscriptionObserver;
import ca.uqam.info.inf5153.service.InscriptionService;
import ca.uqam.info.inf5153.service.InscriptionSujet;
import ca.uqam.info.inf5153.service.SessionService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation de {@link InscriptionService}.
 *
 * <p>{@link #inscrire(Etudiant, GroupeCours)} applique les regles : cours du programme, 4 cours
 * au maximum par session et capacite du groupe.</p>
 *
 * <p>Patron Observer : le service est le sujet. Apres chaque inscription ou abandon
 * reussi, il avertit les {@link InscriptionObserver} abonnes.</p>
 */
public class InscriptionServiceImpl implements InscriptionService, InscriptionSujet {
    private static final int MAX_COURS_PAR_SESSION = 4;

    private final Depot<Inscription, String> inscriptions;
    private final Depot<GroupeCours, String> groupesCours;
    private final SessionService sessionService;
    private final Clock horloge;
    private final List<InscriptionObserver> observateurs = new ArrayList<>();

    /**
     * Cree le service.
     *
     * @param inscriptions depot des inscriptions
     * @param groupesCours depot des groupes-cours
     * @param sessionService service donnant la session en cours
     * @param horloge horloge utilisee pour dater les inscriptions
     */
    public InscriptionServiceImpl(Depot<Inscription, String> inscriptions,
                                  Depot<GroupeCours, String> groupesCours,
                                  SessionService sessionService,
                                  Clock horloge) {
        this.inscriptions = Objects.requireNonNull(inscriptions, "inscriptions");
        this.groupesCours = Objects.requireNonNull(groupesCours, "groupesCours");
        this.sessionService = Objects.requireNonNull(sessionService, "sessionService");
        this.horloge = Objects.requireNonNull(horloge, "horloge");
    }

    @Override
    public Inscription inscrire(Etudiant e, GroupeCours gc) {
        return inscrire(e, gc, LocalDate.now(horloge));
    }

    /**
     * Inscrit un etudiant avec une date explicite en appliquant les memes regles metier.
     *
     * @param e etudiant a inscrire
     * @param gc groupe-cours vise
     * @param dateInscription date de l'inscription
     * @return inscription creee
     * @throws RegleInscriptionException si une regle d'inscription est violee
     */
    public Inscription inscrire(Etudiant e, GroupeCours gc, LocalDate dateInscription) {
        Objects.requireNonNull(e, "etudiant");
        Objects.requireNonNull(gc, "groupeCours");

        Inscription inscription = new Inscription(e, gc, dateInscription);
        if (inscriptions.trouver(inscription.getIdentifiant()).isPresent()) {
            throw new RegleInscriptionException("L'etudiant " + e.getCodePermanent()
                    + " a deja une inscription au groupe " + gc.getIdentifiant());
        }
        verifierCoursDuProgramme(e, gc);
        verifierMaxCoursParSession(e, gc.getSession());
        verifierPlacesDisponibles(gc);

        inscriptions.ajouter(inscription);
        for (InscriptionObserver o : List.copyOf(observateurs)) {
            o.inscriptionCreee(inscription);
        }
        return inscription;
    }

    @Override
    public void abandonner(Inscription i, LocalDate date) {
        Objects.requireNonNull(i, "inscription");
        i.abandonner(date);
        for (InscriptionObserver o : List.copyOf(observateurs)) {
            o.inscriptionAbandonnee(i);
        }
    }

    /**
     * Met a jour une inscription et avertit les observateurs en cas de nouvel abandon.
     *
     * @param inscription inscription a modifier
     * @param note nouvelle note, ou null
     * @param dateAbandon date d'abandon, ou null
     * @throws IllegalArgumentException si les nouvelles donnees sont invalides
     * @throws IllegalStateException si une inscription abandonnee serait modifiee
     */
    public void mettreAJour(Inscription inscription, Double note, LocalDate dateAbandon) {
        Objects.requireNonNull(inscription, "inscription");
        boolean etaitActive = inscription.estActive();
        inscription.mettreAJour(note, dateAbandon);
        if (etaitActive && !inscription.estActive()) {
            for (InscriptionObserver observateur : List.copyOf(observateurs)) {
                observateur.inscriptionAbandonnee(inscription);
            }
        }
    }

    @Override
    public void ajouterObservateur(InscriptionObserver observateur) {
        Objects.requireNonNull(observateur, "observateur");
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    @Override
    public void retirerObservateur(InscriptionObserver observateur) {
        observateurs.remove(observateur);
    }

    @Override
    public List<Inscription> getInscriptions(Etudiant e, Session s) {
        return inscriptions.lister().stream()
                .filter(i -> i.getEtudiant().equals(e) && i.getSession().equals(s))
                .toList();
    }

    @Override
    public List<Inscription> getInscriptions(GroupeCours gc) {
        return inscriptions.lister().stream()
                .filter(i -> i.getGroupeCours().equals(gc))
                .toList();
    }

    @Override
    public List<Inscription> getInscriptionsActives(Session s) {
        return inscriptions.lister().stream()
                .filter(i -> i.getSession().equals(s) && i.estActive())
                .toList();
    }

    @Override
    public List<Cours> getCoursProgrammeSessionCourante(Programme p) {
        Objects.requireNonNull(p, "programme");
        Session courante = sessionService.getSessionCourante();
        return groupesCours.lister().stream()
                .filter(gc -> gc.getSession().equals(courante))
                .map(GroupeCours::getCours)
                .filter(p::offreCours)
                .distinct()
                .sorted(Comparator.comparing(Cours::getSigle))
                .toList();
    }

    @Override
    public int compterInscritsSessionCourante(GroupeCours gc) {
        Objects.requireNonNull(gc, "groupeCours");
        Session courante = sessionService.getSessionCourante();
        if (!gc.getSession().equals(courante)) {
            return 0;
        }
        return (int) getInscriptions(gc).stream()
                .filter(Inscription::estActive)
                .count();
    }

    /**
     * {@inheritDoc}
     *
     * <p>En cas d'egalite, le programme au plus petit code est retenu (resultat
     * deterministe).</p>
     */
    @Override
    public Optional<Programme> getProgrammePlusInscritsSessionCourante() {
        Session courante = sessionService.getSessionCourante();
        Map<Programme, Long> parProgramme = getInscriptionsActives(courante).stream()
                .collect(Collectors.groupingBy(i -> i.getEtudiant().getProgramme(),
                        Collectors.counting()));

        Comparator<Map.Entry<Programme, Long>> parNombre = Map.Entry.comparingByValue();
        Comparator<Map.Entry<Programme, Long>> parCodeInverse = Comparator
                .comparing((Map.Entry<Programme, Long> en) -> en.getKey().getCode())
                .reversed();

        return parProgramme.entrySet().stream()
                .max(parNombre.thenComparing(parCodeInverse))
                .map(Map.Entry::getKey);
    }

    /**
     * Retourne les inscriptions internationales d'une session et d'un programme (F2).
     *
     * <p>Les inscriptions abandonnees sont conservees dans le resultat.</p>
     *
     * @param session session recherchee
     * @param programme programme recherche
     * @return inscriptions correspondantes, ou liste vide
     */
    public List<Inscription> getInscriptionsInternationales(Session session, Programme programme) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(programme, "programme");
        return inscriptions.lister().stream()
                .filter(i -> i.getSession().equals(session))
                .filter(i -> i.getEtudiant().getProgramme().equals(programme))
                .filter(i -> i.getEtudiant().getStatut() == StatutEtudiant.INTERNATIONAL)
                .toList();
    }

    private void verifierMaxCoursParSession(Etudiant e, Session s) {
        long actives = getInscriptions(e, s).stream().filter(Inscription::estActive).count();
        if (actives >= MAX_COURS_PAR_SESSION) {
            throw new RegleInscriptionException("L'etudiant " + e.getCodePermanent()
                    + " est deja inscrit a " + MAX_COURS_PAR_SESSION + " cours a la session "
                    + s.getCodeSession());
        }
    }

    private void verifierPlacesDisponibles(GroupeCours gc) {
        long actives = getInscriptions(gc).stream().filter(Inscription::estActive).count();
        if (actives >= gc.getMaxInscriptions()) {
            throw new RegleInscriptionException(
                    "Le groupe " + gc.getIdentifiant() + " est complet");
        }
    }

    private void verifierCoursDuProgramme(Etudiant e, GroupeCours gc) {
        if (!e.getProgramme().offreCours(gc.getCours())) {
            throw new RegleInscriptionException("Le cours " + gc.getCours().getSigle()
                    + " ne fait pas partie du programme " + e.getProgramme().getCode());
        }
    }
}
