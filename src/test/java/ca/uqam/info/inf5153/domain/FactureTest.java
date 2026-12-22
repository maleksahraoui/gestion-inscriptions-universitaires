package ca.uqam.info.inf5153.domain;

import static org.junit.Assert.assertEquals;

import ca.uqam.info.inf5153.Fixture;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires de la classe {@link Facture}.
 *
 * <p>Vérifie le calcul du montant total et les contraintes de construction :
 * une facture doit contenir entre une et quatre inscriptions, toutes associées
 * à l'étudiant et à la session facturés.
 */
public class FactureTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Date utilisée pour créer les inscriptions des scénarios de test. */
    private final LocalDate date = LocalDate.of(2026, 9, 1);

    /**
     * Prépare un nouveau jeu de données avant chaque test afin d'éviter
     * que les modifications d'un scénario influencent les autres.
     */
    @Before
    public void setUp() {
        f = new Fixture();
    }

    /**
     * Vérifie que le total correspond à la somme des prix des inscriptions,
     * selon les crédits de chaque cours et le statut de l'étudiant.
     *
     * <p>Bob bénéficie du tarif hors Québec de 300 dollars par crédit.
     * Ses deux cours de trois et quatre crédits doivent produire un total
     * de 2 100 dollars.
     */
    @Test
    public void montantTotalEstLaSommeDesPrixParGroupeCours() {
        // Bob (hors Quebec, 300 $/credit) : INF5153 (3 cr) + MAT1600 (4 cr) = 900 + 1200
        Facture facture = new Facture(f.bob, f.automne2026, List.of(
                new Inscription(f.bob, f.inf5153A, date),
                new Inscription(f.bob, f.mat1600A, date)));

        assertEquals(new BigDecimal("2100.00"), facture.getMontantTotal(f.tarification));
    }

    /**
     * Vérifie que le constructeur refuse une facture sans inscription
     * en levant une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void factureVideRefusee() {
        new Facture(f.alice, f.automne2026, List.of());
    }

    /**
     * Vérifie que le constructeur refuse une facture contenant cinq inscriptions,
     * au-delà de la limite de quatre, en levant une
     * {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void plusDeQuatreInscriptionsRefusees() {
        new Facture(f.alice, f.automne2026, List.of(
                new Inscription(f.alice, f.inf5153A, date),
                new Inscription(f.alice, f.inf3135A, date),
                new Inscription(f.alice, f.inf5190A, date),
                new Inscription(f.alice, f.inf1070A, date),
                new Inscription(f.alice, f.mat1600A, date)));
    }

    /**
     * Vérifie qu'une facture destinée à Alice ne peut pas contenir
     * une inscription de Bob.
     *
     * <p>Le constructeur doit lever une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void inscriptionDUnAutreEtudiantRefusee() {
        new Facture(f.alice, f.automne2026, List.of(new Inscription(f.bob, f.inf5153A, date)));
    }

    /**
     * Vérifie qu'une facture de l'automne 2026 ne peut pas contenir
     * une inscription à un groupe-cours de l'hiver 2027.
     *
     * <p>Le constructeur doit lever une {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void inscriptionDUneAutreSessionRefusee() {
        new Facture(f.alice, f.automne2026, List.of(new Inscription(f.alice, f.inf5153Hiver27, date)));
    }
}
