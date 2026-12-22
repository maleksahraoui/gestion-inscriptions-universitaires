package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.AnneeUniversitaire;
import ca.uqam.info.inf5153.domain.Facture;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires du service de facturation et de la tarification par crédit.
 *
 * <p>Vérifie la génération des factures, le total facturé pour un cours
 * durant la session courante (F4) et le total facturé pour un programme
 * durant l'année universitaire courante (F5).
 *
 * <p>Les tarifs du jeu de données sont de 100 dollars par crédit pour le statut
 * QUEBEC, 300 dollars pour CANADA_HORS_QUEBEC et 900 dollars pour INTERNATIONAL.
 * Un cours de trois crédits coûte donc respectivement 300, 900 ou 2 700 dollars.
 */
public class FacturationServiceImplTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Service utilisé pour préparer les inscriptions et les abandons. */
    private InscriptionService inscriptions;

    /** Service de facturation soumis aux tests. */
    private FacturationService facturation;

    /**
     * Prépare un nouveau jeu de données et récupère les services nécessaires
     * afin d'isoler les scénarios de test.
     */
    @Before
    public void setUp() {
        f = new Fixture();
        inscriptions = f.inscriptionService;
        facturation = f.facturationService;
    }

    // ------------------------------------------------------------------
    // Tarification
    // ------------------------------------------------------------------

    /**
     * Vérifie que le prix d'une inscription dépend du statut de l'étudiant
     * et du nombre de crédits du cours.
     *
     * <p>Un cours de trois crédits coûte 300 dollars pour Alice, 900 dollars
     * pour Bob et 2 700 dollars pour Chen. Le cours de quatre crédits
     * de Dina coûte 400 dollars au tarif québécois.
     */
    @Test
    public void prixDependDuStatutEtDesCredits() {
        LocalDate d = LocalDate.of(2026, 9, 1);
        assertEquals(new BigDecimal("300.00"), f.tarification.calculerPrix(new Inscription(f.alice, f.inf5153A, d)));
        assertEquals(new BigDecimal("900.00"), f.tarification.calculerPrix(new Inscription(f.bob, f.inf5153A, d)));
        assertEquals(new BigDecimal("2700.00"), f.tarification.calculerPrix(new Inscription(f.chen, f.inf5153A, d)));
        assertEquals(new BigDecimal("400.00"), f.tarification.calculerPrix(new Inscription(f.dina, f.mat1600A, d)));
    }

    // ------------------------------------------------------------------
    // Generation des factures
    // ------------------------------------------------------------------

    /**
     * Vérifie que les inscriptions actives sont regroupées en une facture
     * par étudiant pour la session demandée.
     *
     * <p>Seuls Alice et Bob doivent recevoir une facture, car Chen a abandonné
     * son unique inscription. La facture d'Alice doit contenir deux inscriptions
     * et totaliser 600 dollars.
     */
    @Test
    public void uneFactureParEtudiantInscritALaSession() {
        inscriptions.inscrire(f.alice, f.inf5153A);
        inscriptions.inscrire(f.alice, f.inf3135A);
        inscriptions.inscrire(f.bob, f.inf5153A);
        Inscription abandon = inscriptions.inscrire(f.chen, f.inf5153A);
        inscriptions.abandonner(abandon, Fixture.AUJOURDHUI); // Chen n'a plus d'inscription active

        List<Facture> factures = facturation.genererFactures(f.automne2026);

        assertEquals(2, factures.size());
        Facture factureAlice = factures.stream().filter(fa -> fa.getEtudiant().equals(f.alice)).findFirst().orElseThrow();
        assertEquals(2, factureAlice.getInscriptions().size());
        assertEquals(new BigDecimal("600.00"), factureAlice.getMontantTotal(f.tarification));
    }

    /**
     * Vérifie que la génération des factures retourne une liste vide
     * lorsqu'aucune inscription n'existe pour la session demandée.
     */
    @Test
    public void aucuneInscriptionAucuneFacture() {
        assertTrue(facturation.genererFactures(f.automne2026).isEmpty());
    }

    // ------------------------------------------------------------------
    // F4 : total facture pour un cours durant la session en cours
    // ------------------------------------------------------------------

    /**
     * Vérifie que F4 additionne les montants des inscriptions actives
     * à un même cours, dans les différents groupes de la session courante.
     *
     * <p>Les inscriptions retenues pour INF5153 totalisent 3 900 dollars :
     * 300 pour Alice, 900 pour Bob et 2 700 pour Chen. Les autres cours,
     * les inscriptions abandonnées et celles d'une autre session sont exclus.
     */
    @Test
    public void f4TotalPourUnCoursSessionCourante() {
        // INF5153 a l'automne 2026, deux groupes confondus
        inscriptions.inscrire(f.alice, f.inf5153A);  // 300
        inscriptions.inscrire(f.bob, f.inf5153B);    // 900
        inscriptions.inscrire(f.chen, f.inf5153A);   // 2700
        // Exclus : autre cours, abandon, autre session
        inscriptions.inscrire(f.alice, f.inf3135A);
        Inscription abandon = inscriptions.inscrire(f.bob, f.inf3135A);
        inscriptions.abandonner(abandon, Fixture.AUJOURDHUI);
        inscriptions.abandonner(inscriptions.inscrire(f.gabriel, f.inf5153A), Fixture.AUJOURDHUI);
        inscriptions.inscrire(f.alice, f.inf5153Hiver27);

        assertEquals(new BigDecimal("3900.00"), facturation.calculerTotalCoursSessionCourante(f.inf5153));
    }

    /**
     * Vérifie que F4 retourne un montant numériquement égal à zéro
     * pour un cours sans inscription.
     *
     * <p>La comparaison avec compareTo() ne dépend pas du nombre de décimales
     * du BigDecimal retourné.
     */
    @Test
    public void f4CoursSansInscriptionDonneZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(facturation.calculerTotalCoursSessionCourante(f.inf5190)));
    }

    // ------------------------------------------------------------------
    // F5 : total facture pour un programme durant l'annee universitaire en cours
    // ------------------------------------------------------------------

    /**
     * Vérifie que F5 additionne les montants par programme sur les sessions
     * de l'année universitaire courante représentées dans le scénario :
     * l'automne 2026 et l'hiver 2027.
     *
     * <p>Le programme d'informatique doit totaliser 4 300 dollars et celui
     * de mathématiques 400 dollars. Les inscriptions de l'année précédente
     * et les inscriptions abandonnées sont exclues. Les montants des deux
     * programmes doivent être comptabilisés séparément.
     */
    @Test
    public void f5TotalProgrammeAnneeCourante() {
        // Annee 2026-2027 = automne 2026 + hiver 2027
        inscriptions.inscrire(f.alice, f.inf5153A);       // automne : 300
        inscriptions.inscrire(f.alice, f.mat1600A);       // automne : 400 (4 cr)
        inscriptions.inscrire(f.chen, f.inf3135A);        // automne : 2700
        inscriptions.inscrire(f.bob, f.inf5153Hiver27);   // hiver 2027 : 900
        // Exclus : etudiant d'un autre programme, session de l'annee 2025-2026, abandon
        inscriptions.inscrire(f.dina, f.mat1600A);
        f.inscriptionPassee(f.alice, f.inf2050Ete);
        inscriptions.abandonner(inscriptions.inscrire(f.bob, f.inf5190A), Fixture.AUJOURDHUI);

        assertEquals(new BigDecimal("4300.00"), facturation.calculerTotalProgrammeAnneeCourante(f.informatique));
        assertEquals(new BigDecimal("400.00"), facturation.calculerTotalProgrammeAnneeCourante(f.mathematiques));
    }

    /**
     * Vérifie que F5 retourne un montant numériquement égal à zéro
     * pour un programme sans inscription.
     */
    @Test
    public void f5ProgrammeSansInscriptionDonneZero() {
        Programme vide = new Programme(9999, "Vide");
        assertEquals(0, BigDecimal.ZERO.compareTo(facturation.calculerTotalProgrammeAnneeCourante(vide)));
    }

    // ------------------------------------------------------------------
    // F3 : montant paye par categorie d'etudiants (programme, session)
    // ------------------------------------------------------------------

    /**
     * Vérifie que les montants sont regroupés par statut d'étudiant, pour le
     * programme demandé seulement, et que les abandons sont exclus.
     *
     * <p>À l'automne 2026, en informatique : Alice (Québec) paie 300 + 400,
     * Bob (Canada) 900 et Chen (international) 2 700. L'inscription de Dina
     * (mathématiques) et l'abandon de Gabriel ne sont pas comptés.
     */
    @Test
    public void f3MontantsParStatutPourUnProgramme() {
        inscriptions.inscrire(f.alice, f.inf5153A);   // 300
        inscriptions.inscrire(f.alice, f.mat1600A);   // 400
        inscriptions.inscrire(f.bob, f.inf5153A);     // 900
        inscriptions.inscrire(f.chen, f.inf3135A);    // 2700
        inscriptions.inscrire(f.dina, f.mat1600A);    // autre programme
        inscriptions.abandonner(inscriptions.inscrire(f.gabriel, f.inf5153A), Fixture.AUJOURDHUI);

        Map<StatutEtudiant, BigDecimal> montants =
                facturation.calculerMontantsParStatut(f.automne2026, f.informatique);

        assertEquals(new BigDecimal("700.00"), montants.get(StatutEtudiant.QUEBEC));
        assertEquals(new BigDecimal("900.00"), montants.get(StatutEtudiant.CANADA_HORS_QUEBEC));
        assertEquals(new BigDecimal("2700.00"), montants.get(StatutEtudiant.INTERNATIONAL));
    }

    /**
     * Vérifie que les trois statuts sont toujours présents, à zéro, quand
     * aucune inscription n'existe pour la session.
     */
    @Test
    public void f3SessionSansInscriptionDonneTroisZeros() {
        Map<StatutEtudiant, BigDecimal> montants =
                facturation.calculerMontantsParStatut(f.hiver2026, f.informatique);

        assertEquals(3, montants.size());
        for (BigDecimal montant : montants.values()) {
            assertEquals(0, BigDecimal.ZERO.compareTo(montant));
        }
    }

    // ------------------------------------------------------------------
    // F4 : total facture par programme pour une annee donnee
    // ------------------------------------------------------------------

    /**
     * Vérifie que le total d'un programme ne compte que les sessions données
     * (ici l'année 2025-2026 : hiver et été 2026), et pas l'année en cours.
     */
    @Test
    public void f4TotalProgrammePourLesSessionsDUneAnnee() {
        f.inscriptionPassee(f.alice, f.inf2050Ete);   // ete 2026 : 300
        f.inscriptionPassee(f.chen, f.inf2050Ete);    // ete 2026 : 2700
        inscriptions.inscrire(f.bob, f.inf5153A);     // automne 2026 : autre annee

        List<Session> annee2025 = f.sessionService
                .getSessionsAnnee(AnneeUniversitaire.depuisAnneeDebut(2025));

        assertEquals(List.of(f.hiver2026, f.ete2026), annee2025);
        assertEquals(new BigDecimal("3000.00"),
                facturation.calculerTotalProgramme(f.informatique, annee2025));
        assertEquals(0, BigDecimal.ZERO.compareTo(
                facturation.calculerTotalProgramme(f.mathematiques, annee2025)));
    }
}
