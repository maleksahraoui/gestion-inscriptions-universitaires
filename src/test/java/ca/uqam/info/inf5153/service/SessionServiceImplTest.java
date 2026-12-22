package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.depot.DepotEnMemoire;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.service.impl.SessionServiceImpl;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires de la classe {@link SessionServiceImpl}.
 *
 * <p>Vérifie la recherche de la session courante à partir d'une horloge
 * contrôlée, la sélection des sessions de l'année universitaire
 * et le comportement lorsqu'aucune session ne correspond.
 */
public class SessionServiceImplTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /**
     * Prépare un nouveau jeu de données dont l'horloge fixe
     * situe la date courante à l'automne 2026.
     */
    @Before
    public void setUp() {
        f = new Fixture();
    }

    /**
     * Vérifie que le service retourne l'automne 2026 comme session courante
     * pour la date fixée par l'horloge du jeu de données.
     */
    @Test
    public void sessionCouranteContientLaDateDuJour() {
        assertEquals(f.automne2026, f.sessionService.getSessionCourante());
    }

    /**
     * Vérifie qu'une {@link IllegalStateException} est levée lorsque la date
     * courante se trouve entre deux sessions.
     *
     * <p>L'horloge est fixée au 28 décembre 2026, après la fin de l'automne
     * et avant le début de l'hiver dans le jeu de données.
     */
    @Test(expected = IllegalStateException.class)
    public void aucuneSessionEnCoursLeveUneException() {
        // 28 decembre 2026 : entre la fin de l'automne et le debut de l'hiver
        Clock entreDeuxSessions = Clock.fixed(
                LocalDate.of(2026, 12, 28).atStartOfDay(Fixture.ZONE).toInstant(), Fixture.ZONE);
        new SessionServiceImpl(f.depotSessions, entreDeuxSessions).getSessionCourante();
    }

    /**
     * Vérifie que la recherche des sessions de l'année universitaire courante
     * exclut celles de l'année précédente.
     *
     * <p>Les sessions présentes pour l'année 2026-2027 dans le jeu de données
     * doivent être retournées dans l'ordre : automne 2026, puis hiver 2027.
     */
    @Test
    public void sessionsAnneeCouranteExcluentLAnneePrecedente() {
        List<Session> annee = f.sessionService.getSessionsAnneeCourante();
        assertEquals(List.of(f.automne2026, f.hiver2027), annee);
    }

    /**
     * Vérifie qu'une date située à l'hiver 2027 permet de retrouver
     * cette session comme session courante.
     *
     * <p>La sélection de l'année universitaire doit également inclure
     * l'automne 2026, bien qu'il appartienne à l'année civile précédente.
     */
    @Test
    public void sessionsAnneeCouranteVuesDepuisLHiver() {
        Clock enFevrier = Clock.fixed(LocalDate.of(2027, 2, 15).atStartOfDay(Fixture.ZONE).toInstant(), Fixture.ZONE);
        SessionServiceImpl service = new SessionServiceImpl(f.depotSessions, enFevrier);
        assertEquals(f.hiver2027, service.getSessionCourante());
        assertEquals(List.of(f.automne2026, f.hiver2027), service.getSessionsAnneeCourante());
    }

    /**
     * Vérifie que la recherche de la session courante dans un dépôt vide
     * provoque une {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void depotVide() {
        new SessionServiceImpl(new DepotEnMemoire<>(Session::getCodeSession), f.horloge).getSessionCourante();
    }
}
