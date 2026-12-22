package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.service.impl.DateLimiteAbandon;
import ca.uqam.info.inf5153.service.impl.DateLimiteInscription;
import ca.uqam.info.inf5153.service.impl.OuvertureInscriptions;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests du patron Decorator : le portail étudiant ajoute les dates du calendrier
 * autour du service d'inscription.
 *
 * <p>Automne 2026 : début le 2 septembre, inscriptions ouvertes du 3 août au
 * 16 septembre, abandon jusqu'au 1er novembre.
 */
public class DecorateurInscriptionTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Service du Registrariat, sans dates limites. */
    private InscriptionService registrariat;

    /**
     * Prépare la Fixture (on est le 9 octobre 2026).
     */
    @Before
    public void setUp() {
        f = new Fixture();
        registrariat = f.inscriptionService;
    }

    /**
     * Construit le portail étudiant : les trois décorateurs empilés autour du
     * service du Registrariat.
     */
    private InscriptionService portail(Clock horloge) {
        return new DateLimiteAbandon(
                new DateLimiteInscription(
                        new OuvertureInscriptions(registrariat, 30, horloge), 14, horloge),
                60);
    }

    /**
     * Le 10 septembre, on est dans la période d'inscription : les trois
     * décorateurs laissent passer l'appel et l'inscription est bien créée
     * par le vrai service.
     */
    @Test
    public void inscriptionAccepteeDansLaPeriode() {
        Clock dixSeptembre = Clock.fixed(Instant.parse("2026-09-10T12:00:00Z"), Fixture.ZONE);

        portail(dixSeptembre).inscrire(f.alice, f.inf5153A);

        assertEquals(1, registrariat.getInscriptions(f.inf5153A).size());
    }

    /**
     * Le 9 octobre, le portail refuse l'automne (trop tard) et l'hiver 2027
     * (pas encore ouvert). Le Registrariat, lui, peut encore inscrire l'étudiante.
     */
    @Test
    public void inscriptionRefuseeHorsPeriode() {
        InscriptionService portail = portail(f.horloge);

        assertThrows(RegleInscriptionException.class,
                () -> portail.inscrire(f.alice, f.inf5153A));
        assertThrows(RegleInscriptionException.class,
                () -> portail.inscrire(f.alice, f.inf5153Hiver27));

        registrariat.inscrire(f.alice, f.inf5153A);
        assertEquals(1, registrariat.getInscriptions(f.inf5153A).size());
    }

    /**
     * Un abandon le 9 octobre est accepté. Un abandon le 1er décembre, après la
     * date limite, est refusé et l'inscription reste active.
     */
    @Test
    public void abandonRefuseApresLaDateLimite() {
        InscriptionService portail = portail(f.horloge);
        Inscription alice = registrariat.inscrire(f.alice, f.inf5153A);
        Inscription bob = registrariat.inscrire(f.bob, f.inf5153A);

        portail.abandonner(alice, LocalDate.of(2026, 10, 9));
        assertFalse(alice.estActive());

        assertThrows(RegleInscriptionException.class,
                () -> portail.abandonner(bob, LocalDate.of(2026, 12, 1)));
        assertTrue(bob.estActive());
    }
}
