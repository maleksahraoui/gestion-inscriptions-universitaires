package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import java.util.List;
import org.junit.Test;

/**
 * Tests de F2 : inscriptions internationales par session et programme.
 */
public class InscriptionsInternationalesTest {

    /**
     * Les trois filtres sont combines et les inscriptions abandonnees restent consultables.
     */
    @Test
    public void filtreStatutSessionEtProgrammeEnConservantLesAbandons() {
        Fixture f = new Fixture();
        Inscription chen = f.inscriptionService.inscrire(f.chen, f.inf5153A);
        f.inscriptionService.inscrire(f.alice, f.inf5153A);
        f.inscriptionService.inscrire(f.chen, f.inf5153Hiver27);
        Etudiant autreProgramme = new Etudiant("INTM01019901", "Test", "International",
                f.mathematiques, StatutEtudiant.INTERNATIONAL);
        f.inscriptionService.inscrire(autreProgramme, f.mat1600A);
        Inscription abandon = f.inscriptionService.inscrire(f.gabriel, f.inf3135A);
        f.inscriptionService.abandonner(abandon, Fixture.AUJOURDHUI);

        assertEquals(List.of(chen, abandon), f.inscriptionService
                .getInscriptionsInternationales(f.automne2026, f.informatique));
    }

    /**
     * Un programme sans inscription internationale retourne une liste vide.
     */
    @Test
    public void aucuneCorrespondanceRetourneListeVide() {
        Fixture f = new Fixture();
        f.inscriptionService.inscrire(f.dina, f.mat1600A);

        assertTrue(f.inscriptionService
                .getInscriptionsInternationales(f.automne2026, f.mathematiques).isEmpty());
    }
}
