package ca.uqam.info.inf5153.depot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.domain.Cours;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires de la classe {@link DepotEnMemoire}.
 *
 * <p>Vérifie le comportement d'un dépôt vide, les opérations d'ajout,
 * de recherche et de suppression, le refus des clés dupliquées
 * et la protection de la liste retournée.
 */
public class DepotEnMemoireTest {

    /** Dépôt de cours réinitialisé avant chaque test. */
    private Depot<Cours, String> depot;

    /** Cours utilisé pour vérifier les opérations du dépôt. */
    private final Cours inf5153 = new Cours("INF5153", "Conception", "", 3);

    /**
     * Crée un dépôt vide utilisant le sigle du cours comme clé.
     */
    @Before
    public void setUp() {
        depot = new DepotEnMemoire<>(Cours::getSigle);
    }

    /**
     * Vérifie qu'un dépôt vide retourne une liste vide utilisable
     * et que la recherche d'un cours absent retourne un Optional vide.
     */
    @Test
    public void depotVideRetourneUneListeVideEtNonNull() {
        assertTrue(depot.lister().isEmpty());
        assertFalse(depot.trouver("INF5153").isPresent());
    }

    /**
     * Vérifie qu'un cours ajouté peut être retrouvé par son sigle
     * et apparaît dans la liste du dépôt.
     *
     * <p>Vérifie ensuite que sa suppression retourne true, qu'une seconde
     * suppression retourne false et que le dépôt est de nouveau vide.
     */
    @Test
    public void ajouterTrouverSupprimer() {
        depot.ajouter(inf5153);
        assertEquals(inf5153, depot.trouver("INF5153").orElseThrow());
        assertEquals(1, depot.lister().size());

        assertTrue(depot.supprimer("INF5153"));
        assertFalse(depot.supprimer("INF5153"));
        assertTrue(depot.lister().isEmpty());
    }

    /**
     * Vérifie que deux cours ayant le même sigle ne peuvent pas être ajoutés,
     * même si leurs titres sont différents.
     *
     * <p>Le second ajout doit lever une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void cleEnDoubleRefusee() {
        depot.ajouter(inf5153);
        depot.ajouter(new Cours("INF5153", "Autre titre", "", 3));
    }

    /**
     * Vérifie que la liste retournée par lister() ne peut pas être modifiée.
     *
     * <p>La tentative de suppression de son contenu doit lever une
     * {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void listerRetourneUneCopieNonModifiable() {
        depot.ajouter(inf5153);
        depot.lister().clear();
    }
}
