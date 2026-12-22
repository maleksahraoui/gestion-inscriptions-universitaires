package ca.uqam.info.inf5153.service.impl;

import ca.uqam.info.inf5153.depot.Depot;
import ca.uqam.info.inf5153.domain.AnneeUniversitaire;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.service.SessionService;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Implementation de {@link SessionService}.
 *
 * <p>La date du jour vient d'une {@link Clock} injectee, ce qui permet aux tests
 * de fixer la session en cours.</p>
 */
public class SessionServiceImpl implements SessionService {
    private final Depot<Session, Integer> depot;
    private final Clock horloge;

    /**
     * Cree le service.
     *
     * @param depot depot des sessions
     * @param horloge horloge donnant la date du jour
     */
    public SessionServiceImpl(Depot<Session, Integer> depot, Clock horloge) {
        this.depot = Objects.requireNonNull(depot, "depot");
        this.horloge = Objects.requireNonNull(horloge, "horloge");
    }

    @Override
    public Session getSessionCourante() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        return depot.lister().stream()
                .filter(s -> s.contient(aujourdhui))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucune session en cours le " + aujourdhui));
    }

    @Override
    public List<Session> getSessionsAnneeCourante() {
        return getSessionsAnnee(getSessionCourante().getAnneeUniversitaire());
    }

    @Override
    public List<Session> getSessionsAnnee(AnneeUniversitaire annee) {
        Objects.requireNonNull(annee, "annee");
        return depot.lister().stream()
                .filter(s -> s.getAnneeUniversitaire().equals(annee))
                .sorted(Comparator.comparingInt(Session::getCodeSession))
                .toList();
    }
}
