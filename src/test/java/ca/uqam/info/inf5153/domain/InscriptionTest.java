package ca.uqam.info.inf5153.domain;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires de la classe {@link Inscription}.
 *
 * <p>Vérifie l'état initial d'une inscription, les règles d'abandon,
 * l'attribution d'une note et la construction de son identifiant.
 */
public class InscriptionTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Inscription utilisée dans le scénario de test courant. */
    private Inscription inscription;

    /**
     * Prépare un nouveau jeu de données et une inscription d'Alice
     * au groupe INF5153 de l'automne 2026 avant chaque test.
     */
    @Before
    public void setUp() {
        f = new Fixture();
        inscription = new Inscription(f.alice, f.inf5153A, LocalDate.of(2026, 9, 1));
    }

    /**
     * Vérifie qu'une nouvelle inscription est active, sans date d'abandon
     * et sans note.
     *
     * <p>Vérifie également qu'elle expose la session de son groupe-cours
     * et les trois crédits du cours associé.
     */
    @Test
    public void nouvelleInscriptionEstActiveSansNote() {
        assertTrue(inscription.estActive());
        assertFalse(inscription.getDateAbandon().isPresent());
        assertFalse(inscription.getNote().isPresent());
        assertEquals(f.automne2026, inscription.getSession());
        assertEquals(3, inscription.getNbCredits());
    }

    /**
     * Vérifie qu'un abandon rend l'inscription inactive
     * et conserve la date d'abandon fournie.
     */
    @Test
    public void abandonnerRendLInscriptionInactive() {
        inscription.abandonner(LocalDate.of(2026, 10, 1));
        assertFalse(inscription.estActive());
        assertEquals(LocalDate.of(2026, 10, 1), inscription.getDateAbandon().orElseThrow());
    }

    /**
     * Vérifie qu'un second abandon de la même inscription est refusé
     * par une {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void onNePeutPasAbandonnerDeuxFois() {
        inscription.abandonner(LocalDate.of(2026, 10, 1));
        inscription.abandonner(LocalDate.of(2026, 10, 2));
    }

    /**
     * Vérifie qu'une date d'abandon antérieure à la date d'inscription
     * est refusée par une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void abandonAvantInscriptionRefuse() {
        inscription.abandonner(LocalDate.of(2026, 8, 1));
    }

    /**
     * Vérifie qu'une note valide de 87,5 est enregistrée et peut être
     * récupérée avec une tolérance de comparaison de 0,0001.
     */
    @Test
    public void attribuerNote() {
        inscription.attribuerNote(87.5);
        assertEquals(87.5, inscription.getNote().orElseThrow(), 0.0001);
    }

    /**
     * Vérifie qu'un abandon conserve la note existante et empêche de la modifier.
     */
    @Test
    public void abandonConserveLaNoteEtInterditDeLaModifier() {
        inscription.attribuerNote(87.5);
        inscription.abandonner(LocalDate.of(2026, 10, 1));

        assertThrows(IllegalStateException.class, () -> inscription.attribuerNote(90));
        assertEquals(87.5, inscription.getNote().orElseThrow(), 0.0001);
    }

    /**
     * Vérifie qu'une note de 120, supérieure à la borne maximale de 100,
     * est refusée par une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void noteHorsBornesRefusee() {
        inscription.attribuerNote(120);
    }

    /**
     * Vérifie que l'identifiant combine le code permanent de l'étudiant
     * et l'identifiant du groupe-cours, séparés par une barre verticale.
     */
    @Test
    public void identifiantCombineEtudiantEtGroupe() {
        assertEquals("ALIA01019901|INF5153-20263-PK-1140", inscription.getIdentifiant());
    }
}
