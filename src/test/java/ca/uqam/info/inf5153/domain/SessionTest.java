package ca.uqam.info.inf5153.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import org.junit.Test;

/**
 * Tests unitaires de la classe {@link Session}.
 *
 * <p>Vérifie le décodage du code de session, les bornes des dates,
 * le refus de paramètres invalides et la détermination de l'année universitaire.
 */
public class SessionTest {

    /** Session d'automne 2026 utilisée comme référence dans les tests. */
    private final Session automne2026 = new Session(20263, LocalDate.of(2026, 9, 2), LocalDate.of(2026, 12, 21));

    /**
     * Vérifie que le code 20263 correspond à l'année 2026 et à l'automne.
     *
     * <p>Vérifie également que les chiffres 1 et 2 correspondent
     * respectivement aux types HIVER et ETE.
     */
    @Test
    public void decodeAnneeEtTypeDuCode() {
        assertEquals(2026, automne2026.getAnnee());
        assertEquals(TypeSession.AUTOMNE, automne2026.getType());
        assertEquals(TypeSession.HIVER, TypeSession.depuisChiffre(1));
        assertEquals(TypeSession.ETE, TypeSession.depuisChiffre(2));
    }

    /**
     * Vérifie que les dates de début et de fin appartiennent à la session.
     *
     * <p>Le jour précédant le début et le jour suivant la fin
     * doivent être exclus.
     */
    @Test
    public void contientIncluLesBornes() {
        assertTrue(automne2026.contient(LocalDate.of(2026, 9, 2)));
        assertTrue(automne2026.contient(LocalDate.of(2026, 12, 21)));
        assertFalse(automne2026.contient(LocalDate.of(2026, 9, 1)));
        assertFalse(automne2026.contient(LocalDate.of(2026, 12, 22)));
    }

    /**
     * Vérifie qu'un code se terminant par 4, qui ne correspond à aucun
     * type de session accepté, provoque une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void refuseUnChiffreDeSessionInvalide() {
        new Session(20264, LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 1));
    }

    /**
     * Vérifie que le constructeur refuse une date de fin antérieure
     * à la date de début en levant une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void refuseUneFinAvantLeDebut() {
        new Session(20263, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 9, 1));
    }

    /**
     * Vérifie la convention selon laquelle l'année universitaire
     * commence à l'automne.
     *
     * <p>L'automne 2026 et l'hiver 2027 appartiennent à l'année 2026-2027,
     * tandis que l'été 2026 appartient à l'année 2025-2026.
     * Vérifie les représentations textuelles et la comparaison
     * des objets {@link AnneeUniversitaire}.
     */
    @Test
    public void anneeUniversitaireCommenceAlAutomne() {
        Session hiver2027 = new Session(20271, LocalDate.of(2027, 1, 6), LocalDate.of(2027, 4, 23));
        Session ete2026 = new Session(20262, LocalDate.of(2026, 5, 4), LocalDate.of(2026, 8, 21));

        assertEquals("2026-2027", automne2026.getAnneeUniversitaire().toString());
        assertEquals(automne2026.getAnneeUniversitaire(), hiver2027.getAnneeUniversitaire());
        assertEquals("2025-2026", ete2026.getAnneeUniversitaire().toString());
        assertNotEquals(automne2026.getAnneeUniversitaire(), ete2026.getAnneeUniversitaire());
    }
}
