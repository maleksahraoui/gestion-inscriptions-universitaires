package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.service.impl.AvisPlaceLiberee;
import java.time.LocalDate;
import org.junit.Test;

/**
 * Verifie l'absence de modification partielle et les transitions d'etat lors d'une mise a jour.
 */
public class InscriptionMiseAJourTest {

    /**
     * Une date d'abandon invalide ne doit pas modifier une note existante.
     */
    @Test
    public void dateInvalideNeModifiePasLaNote() {
        Fixture f = new Fixture();
        Inscription inscription = f.inscriptionService.inscrire(f.alice, f.inf5153A);
        inscription.attribuerNote(85.5);

        assertThrows(IllegalArgumentException.class,
                () -> f.inscriptionService.mettreAJour(
                        inscription, 90.0, Fixture.AUJOURDHUI.minusDays(1)));

        assertEquals(Double.valueOf(85.5), inscription.getNote().orElseThrow());
        assertTrue(inscription.estActive());
    }

    /**
     * Repeter la meme mise a jour d'abandon ne doit pas publier un second avis.
     */
    @Test
    public void abandonRepeteNeNotifieQuUneFois() {
        Fixture f = new Fixture();
        AvisPlaceLiberee avis = new AvisPlaceLiberee();
        f.inscriptionService.ajouterObservateur(avis);
        Inscription inscription = f.inscriptionService.inscrire(f.alice, f.inf5153A);

        f.inscriptionService.mettreAJour(inscription, 85.5, Fixture.AUJOURDHUI);
        f.inscriptionService.mettreAJour(inscription, 85.5, Fixture.AUJOURDHUI);

        assertFalse(inscription.estActive());
        assertEquals(Double.valueOf(85.5), inscription.getNote().orElseThrow());
        assertEquals(1, avis.getAvis().size());
    }

    /**
     * Une inscription abandonnee refuse une nouvelle note et une reactivation.
     */
    @Test
    public void abandonProtegeLaNoteEtLEtat() {
        Fixture f = new Fixture();
        Inscription inscription = f.inscriptionService.inscrire(f.alice, f.inf5153A);
        LocalDate date = Fixture.AUJOURDHUI;
        f.inscriptionService.mettreAJour(inscription, 85.5, date);

        assertThrows(IllegalStateException.class,
                () -> f.inscriptionService.mettreAJour(inscription, 90.0, date));
        assertThrows(IllegalStateException.class,
                () -> f.inscriptionService.mettreAJour(inscription, 85.5, null));

        assertEquals(Double.valueOf(85.5), inscription.getNote().orElseThrow());
        assertEquals(date, inscription.getDateAbandon().orElseThrow());
        assertFalse(inscription.estActive());
    }
}
