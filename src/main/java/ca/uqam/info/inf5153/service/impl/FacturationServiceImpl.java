package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.Facture;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import ca.uqam.info.inf5153.service.FacturationService;
import ca.uqam.info.inf5153.service.InscriptionService;
import ca.uqam.info.inf5153.service.PolitiqueTarification;
import ca.uqam.info.inf5153.service.SessionService;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation de {@link FacturationService}.
 *
 * <p>Seules les inscriptions actives sont facturees.</p>
 */
public class FacturationServiceImpl implements FacturationService {
    private final InscriptionService inscriptionService;
    private final SessionService sessionService;
    private final PolitiqueTarification politique;

    /**
     * Cree le service.
     *
     * @param inscriptionService service des inscriptions
     * @param sessionService service des sessions
     * @param politique politique de tarification a appliquer
     */
    public FacturationServiceImpl(InscriptionService inscriptionService,
                                  SessionService sessionService,
                                  PolitiqueTarification politique) {
        this.inscriptionService = Objects.requireNonNull(inscriptionService, "inscriptionService");
        this.sessionService = Objects.requireNonNull(sessionService, "sessionService");
        this.politique = Objects.requireNonNull(politique, "politique");
    }

    @Override
    public List<Facture> genererFactures(Session s) {
        Objects.requireNonNull(s, "session");
        Map<Etudiant, List<Inscription>> parEtudiant =
                inscriptionService.getInscriptionsActives(s).stream()
                        .collect(Collectors.groupingBy(Inscription::getEtudiant,
                                LinkedHashMap::new, Collectors.toList()));

        return parEtudiant.entrySet().stream()
                .map(en -> new Facture(en.getKey(), s, en.getValue()))
                .toList();
    }

    @Override
    public BigDecimal calculerTotalCoursSessionCourante(Cours c) {
        Objects.requireNonNull(c, "cours");
        Session courante = sessionService.getSessionCourante();
        return genererFactures(courante).stream()
                .flatMap(f -> f.getInscriptions().stream())
                .filter(i -> i.getGroupeCours().getCours().equals(c))
                .map(politique::calculerPrix)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal calculerTotalProgrammeAnneeCourante(Programme p) {
        return calculerTotalProgramme(p, sessionService.getSessionsAnneeCourante());
    }

    @Override
    public Map<StatutEtudiant, BigDecimal> calculerMontantsParStatut(Session s, Programme p) {
        Objects.requireNonNull(s, "session");
        Objects.requireNonNull(p, "programme");
        Map<StatutEtudiant, BigDecimal> montants = new EnumMap<>(StatutEtudiant.class);
        for (StatutEtudiant statut : StatutEtudiant.values()) {
            montants.put(statut, BigDecimal.ZERO.setScale(2));
        }
        for (Facture f : genererFactures(s)) {
            if (f.getEtudiant().getProgramme().equals(p)) {
                montants.merge(f.getEtudiant().getStatut(), f.getMontantTotal(politique),
                        BigDecimal::add);
            }
        }
        return montants;
    }

    @Override
    public BigDecimal calculerTotalProgramme(Programme p, List<Session> sessions) {
        Objects.requireNonNull(p, "programme");
        Objects.requireNonNull(sessions, "sessions");
        return sessions.stream()
                .flatMap(s -> genererFactures(s).stream())
                .filter(f -> f.getEtudiant().getProgramme().equals(p))
                .map(f -> f.getMontantTotal(politique))
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
