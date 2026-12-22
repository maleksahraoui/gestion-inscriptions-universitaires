package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.externe.CalendrierRegistrariat;
import ca.uqam.info.inf5153.service.impl.CalendrierRegistrariatAdapter;
import ca.uqam.info.inf5153.service.impl.FacturationServiceImpl;
import ca.uqam.info.inf5153.service.impl.InscriptionServiceImpl;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests du patron Adapter : {@link CalendrierRegistrariatAdapter}.
 */
public class CalendrierRegistrariatAdapterTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Calendrier du Registrariat (l'adapté). */
    private CalendrierRegistrariat calendrier;

    /** Adaptateur vu comme un SessionService, au 9 octobre 2026. */
    private SessionService adaptateur;

    /**
     * Publie quatre trimestres dans le calendrier du Registrariat.
     */
    @Before
    public void setUp() {
        f = new Fixture();
        calendrier = new CalendrierRegistrariat();
        calendrier.publierTrimestre("E2026", "2026-05-04", "2026-08-21");
        calendrier.publierTrimestre("A2026", "2026-09-02", "2026-12-21");
        calendrier.publierTrimestre("H2027", "2027-01-06", "2027-04-23");
        calendrier.publierTrimestre("E2027", "2027-05-03", "2027-08-20");
        adaptateur = new CalendrierRegistrariatAdapter(calendrier, f.horloge);
    }

    /**
     * Vérifie que A2026, H2027 et E2027 deviennent les sessions 20263, 20271
     * et 20272 de l'année 2026-2027, avec les bonnes dates. E2026 fait partie
     * de l'année précédente et ne doit pas apparaître.
     */
    @Test
    public void lesTrimestresDeviennentDesSessions() {
        List<Session> sessions = adaptateur.getSessionsAnneeCourante();

        assertEquals(3, sessions.size());
        assertEquals(20263, sessions.get(0).getCodeSession());
        assertEquals(20271, sessions.get(1).getCodeSession());
        assertEquals(20272, sessions.get(2).getCodeSession());
        assertEquals(LocalDate.of(2026, 9, 2), sessions.get(0).getDateDebut());
        assertEquals(LocalDate.of(2026, 12, 21), sessions.get(0).getDateFin());
    }

    /**
     * Vérifie que le 25 décembre, entre deux trimestres, le null du calendrier
     * devient une IllegalStateException, comme avec SessionServiceImpl.
     */
    @Test(expected = IllegalStateException.class)
    public void aucuneSessionEntreDeuxTrimestres() {
        Clock noel = Clock.fixed(Instant.parse("2026-12-25T12:00:00Z"), Fixture.ZONE);
        new CalendrierRegistrariatAdapter(calendrier, noel).getSessionCourante();
    }

    /**
     * Vérifie que les services d'inscription et de facturation marchent avec
     * l'adaptateur sans aucune modification : Alice (300 $) et Chen (2 700 $)
     * donnent 3 000 $ pour INF5153.
     */
    @Test
    public void lesServicesMarchentAvecLAdaptateur() {
        InscriptionService inscriptions = new InscriptionServiceImpl(
                f.depotInscriptions, f.depotGroupes, adaptateur, f.horloge);
        FacturationService facturation =
                new FacturationServiceImpl(inscriptions, adaptateur, f.tarification);

        inscriptions.inscrire(f.alice, f.inf5153A);
        inscriptions.inscrire(f.chen, f.inf5153A);

        assertEquals(new BigDecimal("3000.00"),
                facturation.calculerTotalCoursSessionCourante(f.inf5153));
    }
}
