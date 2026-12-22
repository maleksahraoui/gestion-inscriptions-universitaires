package ca.uqam.info.inf5153.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import java.time.LocalDate;
import org.junit.Test;

/**
 * Tests du patron Factory Method : {@link FabriqueSession} et ses fabriques concretes.
 */
public class FabriqueSessionTest {

    /**
     * Chaque type de session est confie a sa propre fabrique concrete.
     */
    @Test
    public void chaqueTypeASaFabrique() {
        assertTrue(FabriqueSession.pour(TypeSession.HIVER) instanceof FabriqueSessionHiver);
        assertTrue(FabriqueSession.pour(TypeSession.ETE) instanceof FabriqueSessionEte);
        assertTrue(FabriqueSession.pour(TypeSession.AUTOMNE) instanceof FabriqueSessionAutomne);
    }

    /**
     * Le code AAAAS choisit la fabrique, qui fixe le code, le type et les dates.
     */
    @Test
    public void depuisCodeCreeLaBonneSession() {
        Session hiver = FabriqueSession.depuisCode(20271);
        assertEquals(20271, hiver.getCodeSession());
        assertEquals(TypeSession.HIVER, hiver.getType());
        assertEquals(LocalDate.of(2027, 1, 6), hiver.getDateDebut());
        assertEquals(LocalDate.of(2027, 4, 23), hiver.getDateFin());

        Session ete = FabriqueSession.depuisCode(20262);
        assertEquals(TypeSession.ETE, ete.getType());
        assertEquals(LocalDate.of(2026, 5, 4), ete.getDateDebut());
        assertEquals(LocalDate.of(2026, 8, 21), ete.getDateFin());

        Session automne = FabriqueSession.depuisCode(20263);
        assertEquals(TypeSession.AUTOMNE, automne.getType());
        assertEquals(LocalDate.of(2026, 9, 2), automne.getDateDebut());
        assertEquals(LocalDate.of(2026, 12, 21), automne.getDateFin());
    }

    /**
     * La session produite est identique a celle du jeu de donnees et garde son comportement.
     */
    @Test
    public void sessionCreeeIdentiqueAuJeuDeDonnees() {
        Fixture f = new Fixture();
        Session automne = FabriqueSession.pour(TypeSession.AUTOMNE).creerSession(2026);

        assertEquals(f.automne2026, automne);
        assertEquals(f.automne2026.getDateDebut(), automne.getDateDebut());
        assertEquals(f.automne2026.getDateFin(), automne.getDateFin());
        assertTrue(automne.contient(Fixture.AUJOURDHUI));
        assertEquals("2026-2027", automne.getAnneeUniversitaire().toString());
    }

    /**
     * Les codes et les annees invalides sont refuses avant toute creation.
     */
    @Test
    public void refuseLesCodesInvalides() {
        assertThrows(IllegalArgumentException.class, () -> FabriqueSession.depuisCode(20264));
        assertThrows(IllegalArgumentException.class, () -> FabriqueSession.depuisCode(20260));
        assertThrows(IllegalArgumentException.class, () -> FabriqueSession.depuisCode(2026));
        assertThrows(IllegalArgumentException.class, () -> FabriqueSession.depuisCode(202631));
        assertThrows(IllegalArgumentException.class,
                () -> FabriqueSession.pour(TypeSession.ETE).creerSession(999));
    }

    /**
     * Une fabrique qui produirait une session d'un autre type est detectee.
     */
    @Test
    public void detecteUneFabriqueIncoherente() {
        FabriqueSession fautive = new FabriqueSession() {
            @Override
            public TypeSession getType() {
                return TypeSession.HIVER;
            }

            @Override
            protected Session fabriquer(int annee) {
                return new FabriqueSessionAutomne().fabriquer(annee);
            }
        };

        assertThrows(IllegalStateException.class, () -> fautive.creerSession(2026));
    }
}
