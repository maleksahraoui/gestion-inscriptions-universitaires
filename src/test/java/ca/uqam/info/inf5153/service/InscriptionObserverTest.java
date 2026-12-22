package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.service.impl.AvisPlaceLiberee;
import ca.uqam.info.inf5153.service.impl.DateLimiteAbandon;
import ca.uqam.info.inf5153.service.impl.InscriptionServiceImpl;
import ca.uqam.info.inf5153.service.impl.JournalInscriptions;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests du patron Observer : le service d'inscription avertit ses
 * observateurs apres chaque inscription ou abandon reussi.
 */
public class InscriptionObserverTest {

    /** Jeu de donnees reinitialise avant chaque test (on est le 9 octobre 2026). */
    private Fixture f;

    /** Sujet observe. */
    private InscriptionServiceImpl service;

    /** Observateur concret qui garde l'historique. */
    private JournalInscriptions journal;

    /** Observateur concret qui reagit seulement aux abandons. */
    private AvisPlaceLiberee avis;

    /**
     * Prepare la Fixture et abonne les deux observateurs au service.
     */
    @Before
    public void setUp() {
        f = new Fixture();
        service = f.inscriptionService;
        journal = new JournalInscriptions();
        avis = new AvisPlaceLiberee();
        service.ajouterObservateur(journal);
        service.ajouterObservateur(avis);
    }

    /**
     * Une inscription puis un abandon : chaque observateur recoit les evenements
     * qui le concernent, dans l'ordre.
     */
    @Test
    public void lesObservateursSontAvertis() {
        Inscription alice = service.inscrire(f.alice, f.inf5153B);
        service.abandonner(alice, LocalDate.of(2026, 10, 9));

        assertEquals(List.of(
                "INSCRIPTION ALIA01019901 -> INF5153-20263-PK-1610",
                "ABANDON ALIA01019901 -> INF5153-20263-PK-1610"), journal.getEntrees());
        assertEquals(List.of("Une place s'est liberee dans le groupe INF5153-20263-PK-1610"),
                avis.getAvis());
    }

    /**
     * Une inscription refusee par une regle d'affaires ne produit aucune
     * notification : le groupe INF5153-B (2 places) est complet.
     */
    @Test
    public void aucuneNotificationSiLOperationEchoue() {
        service.inscrire(f.alice, f.inf5153B);
        service.inscrire(f.bob, f.inf5153B);

        assertThrows(RegleInscriptionException.class,
                () -> service.inscrire(f.chen, f.inf5153B));

        assertEquals(2, journal.getEntrees().size());
        assertTrue(avis.getAvis().isEmpty());
    }

    /**
     * Un observateur retire n'est plus averti; l'autre continue de l'etre.
     * Un observateur ajoute deux fois n'est averti qu'une fois.
     */
    @Test
    public void ajoutEtRetraitDObservateurs() {
        service.ajouterObservateur(journal);
        service.retirerObservateur(avis);

        Inscription alice = service.inscrire(f.alice, f.inf5153A);
        service.abandonner(alice, LocalDate.of(2026, 10, 9));

        assertEquals(2, journal.getEntrees().size());
        assertTrue(avis.getAvis().isEmpty());
    }

    /**
     * Les notifications passent aussi a travers les decorateurs : un abandon fait
     * par le portail est rapporte; un abandon refuse par le portail ne l'est pas.
     */
    @Test
    public void notificationATraversLePortail() {
        InscriptionService portail = new DateLimiteAbandon(service, 60);
        Inscription alice = service.inscrire(f.alice, f.inf5153A);
        Inscription bob = service.inscrire(f.bob, f.inf5153A);

        portail.abandonner(alice, LocalDate.of(2026, 10, 9));
        assertThrows(RegleInscriptionException.class,
                () -> portail.abandonner(bob, LocalDate.of(2026, 12, 1)));

        assertEquals(1, avis.getAvis().size());
    }
}
