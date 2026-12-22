package ca.uqam.info.inf5153.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ca.uqam.info.inf5153.Fixture;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires du service d'inscription.
 *
 * <p>Vérifie les règles d'inscription, les recherches et les fonctionnalités
 * de consultation des cours offerts (F1), de comptage des inscrits (F2)
 * et de recherche du programme ayant le plus d'inscriptions (F3).
 */
public class InscriptionServiceImplTest {

    /** Jeu de données réinitialisé avant chaque test. */
    private Fixture f;

    /** Service d'inscription soumis aux tests. */
    private InscriptionService service;

    /**
     * Prépare un nouveau jeu de données et récupère le service d'inscription.
     *
     * <p>L'horloge fixe du jeu de données permet de contrôler la date
     * d'inscription et la session considérée comme courante.
     */
    @Before
    public void setUp() {
        f = new Fixture();
        service = f.inscriptionService;
    }

    // ------------------------------------------------------------------
    // Regles d'inscription
    // ------------------------------------------------------------------

    /**
     * Vérifie qu'une inscription créée est active et datée du jour
     * fourni par l'horloge du service.
     *
     * <p>Vérifie également qu'elle peut être retrouvée par groupe-cours
     * ainsi que par étudiant et session.
     */
    @Test
    public void inscrireCreeUneInscriptionActiveDateeDuJour() {
        Inscription i = service.inscrire(f.alice, f.inf5153A);

        assertTrue(i.estActive());
        assertEquals(Fixture.AUJOURDHUI, i.getDateInscription());
        assertEquals(List.of(i), service.getInscriptions(f.inf5153A));
        assertEquals(List.of(i), service.getInscriptions(f.alice, f.automne2026));
    }

    /**
     * Vérifie qu'une cinquième inscription à la même session est refusée
     * par une {@link RegleInscriptionException}.
     *
     * <p>Le message de l'exception doit mentionner la limite de quatre cours.
     */
    @Test
    public void maximumQuatreCoursParSession() {
        service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.alice, f.inf3135A);
        service.inscrire(f.alice, f.inf5190A);
        service.inscrire(f.alice, f.inf1070A);
        try {
            service.inscrire(f.alice, f.mat1600A);
            throw new AssertionError("Une 5e inscription aurait du etre refusee");
        } catch (RegleInscriptionException attendu) {
            assertTrue(attendu.getMessage().contains("4 cours"));
        }
    }

    /**
     * Vérifie qu'une inscription abandonnée n'est plus comptée dans la limite
     * de quatre cours par session.
     *
     * <p>Après l'abandon d'un des quatre cours, une inscription à un autre cours
     * de la même session doit être acceptée.
     */
    @Test
    public void unAbandonLibereUnePlaceDansLeMaximumDeQuatre() {
        Inscription premiere = service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.alice, f.inf3135A);
        service.inscrire(f.alice, f.inf5190A);
        service.inscrire(f.alice, f.inf1070A);

        service.abandonner(premiere, Fixture.AUJOURDHUI);

        Inscription cinquieme = service.inscrire(f.alice, f.mat1600A);
        assertTrue(cinquieme.estActive());
    }

    /**
     * Vérifie que la limite de quatre cours est appliquée séparément
     * pour chaque session.
     *
     * <p>Quatre inscriptions à l'automne 2026 ne doivent pas empêcher
     * une inscription à l'hiver 2027.
     */
    @Test
    public void lesQuatreCoursSontComptesParSession() {
        service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.alice, f.inf3135A);
        service.inscrire(f.alice, f.inf5190A);
        service.inscrire(f.alice, f.inf1070A);
        // Une autre session n'est pas affectee par la limite de l'automne
        assertTrue(service.inscrire(f.alice, f.inf5153Hiver27).estActive());
    }

    /**
     * Vérifie qu'un groupe limité à deux places refuse une troisième
     * inscription en levant une {@link RegleInscriptionException}.
     */
    @Test(expected = RegleInscriptionException.class)
    public void groupeCompletRefuse() {
        // inf5153B : maxInscriptions = 2
        service.inscrire(f.alice, f.inf5153B);
        service.inscrire(f.bob, f.inf5153B);
        service.inscrire(f.chen, f.inf5153B);
    }

    /**
     * Vérifie qu'un étudiant ne peut pas s'inscrire à un cours absent
     * de l'offre de son programme.
     *
     * <p>L'inscription de Dina, en mathématiques, à INF5153 doit provoquer
     * une {@link RegleInscriptionException}.
     */
    @Test(expected = RegleInscriptionException.class)
    public void coursHorsProgrammeRefuse() {
        service.inscrire(f.dina, f.inf5153A); // Dina est en mathematiques
    }

    /**
     * Vérifie qu'une seconde inscription du même étudiant au même groupe
     * est refusée par une {@link RegleInscriptionException}.
     */
    @Test(expected = RegleInscriptionException.class)
    public void doubleInscriptionAuMemeGroupeRefusee() {
        service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.alice, f.inf5153A);
    }

    // ------------------------------------------------------------------
    // F1 : cours enseignes dans un programme durant la session en cours
    // ------------------------------------------------------------------

    /**
     * Vérifie que F1 retourne les cours du programme offerts durant
     * la session courante, triés par sigle et sans doublon.
     *
     * <p>INF2050 est exclu faute de groupe dans cette session. INF5153
     * apparaît une seule fois malgré ses deux groupes. Aucune inscription
     * n'est nécessaire pour qu'un cours offert figure dans le résultat.
     */
    @Test
    public void f1CoursDuProgrammeEnseignesCetteSession() {
        // INF2050 fait partie du programme, mais n'a pas de groupe a l'automne 2026 : exclu.
        // INF5153 a deux groupes a l'automne : liste une seule fois.
        assertEquals(List.of(f.inf1070, f.inf3135, f.inf5153, f.inf5190, f.mat1600),
                service.getCoursProgrammeSessionCourante(f.informatique));
    }

    /**
     * Vérifie que F1 exclut les cours qui n'appartiennent pas au programme
     * demandé, même s'ils sont offerts durant la session courante.
     *
     * <p>Seul MAT1600 doit être retourné pour le programme de mathématiques.
     */
    @Test
    public void f1NeRetournePasLesCoursHorsProgramme() {
        assertEquals(List.of(f.mat1600), service.getCoursProgrammeSessionCourante(f.mathematiques));
    }

    /**
     * Vérifie que F1 retourne une liste vide pour un programme sans cours.
     */
    @Test
    public void f1ProgrammeSansCoursRetourneListeVide() {
        assertTrue(service.getCoursProgrammeSessionCourante(new Programme(9999, "Vide")).isEmpty());
    }

    // ------------------------------------------------------------------
    // F2 : nombre d'etudiants inscrits a un groupe-cours (session en cours)
    // ------------------------------------------------------------------

    /**
     * Vérifie que F2 compte uniquement les inscriptions actives
     * du groupe demandé durant la session courante.
     *
     * <p>Alice et Bob sont comptés. L'inscription abandonnée de Chen
     * et l'inscription d'Alice à un autre groupe sont exclues.
     */
    @Test
    public void f2CompteLesInscriptionsActivesDuGroupe() {
        service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.bob, f.inf5153A);
        Inscription abandon = service.inscrire(f.chen, f.inf5153A);
        service.abandonner(abandon, Fixture.AUJOURDHUI);
        service.inscrire(f.alice, f.inf3135A); // autre groupe : ignore

        assertEquals(2, service.compterInscritsSessionCourante(f.inf5153A));
    }

    /**
     * Vérifie que F2 retourne zéro pour un groupe sans inscription.
     */
    @Test
    public void f2GroupeSansInscription() {
        assertEquals(0, service.compterInscritsSessionCourante(f.inf5190A));
    }

    /**
     * Vérifie que F2 retourne zéro pour un groupe d'une autre session,
     * même si ce groupe possède une inscription.
     */
    @Test
    public void f2GroupeDUneAutreSessionRetourneZero() {
        service.inscrire(f.alice, f.inf5153Hiver27);
        assertEquals(0, service.compterInscritsSessionCourante(f.inf5153Hiver27));
    }

    // ------------------------------------------------------------------
    // F3 : programme avec le plus d'inscriptions (session en cours)
    // ------------------------------------------------------------------

    /**
     * Vérifie que F3 compare le nombre d'inscriptions par programme,
     * et non le nombre d'étudiants distincts.
     *
     * <p>L'informatique doit être retenue avec trois inscriptions,
     * dont deux pour Alice, contre deux inscriptions en mathématiques.
     */
    @Test
    public void f3ProgrammeAvecLePlusDInscriptions() {
        // Mathematiques : 2 inscriptions (Dina, Eric)
        service.inscrire(f.dina, f.mat1600A);
        service.inscrire(f.eric, f.mat1600A);
        // Informatique : 3 inscriptions
        service.inscrire(f.alice, f.inf5153A);
        service.inscrire(f.alice, f.inf3135A);
        service.inscrire(f.bob, f.inf5153A);

        assertEquals(Optional.of(f.informatique), service.getProgrammePlusInscritsSessionCourante());
    }

    /**
     * Vérifie que F3 exclut les inscriptions abandonnées et celles
     * des sessions passées ou futures.
     *
     * <p>Les mathématiques doivent être retenues avec deux inscriptions
     * actives dans la session courante, contre une en informatique.
     */
    @Test
    public void f3IgnoreAbandonsEtAutresSessions() {
        service.inscrire(f.dina, f.mat1600A);
        service.inscrire(f.eric, f.mat1600A);
        Inscription abandon = service.inscrire(f.alice, f.inf5153A);
        service.abandonner(abandon, Fixture.AUJOURDHUI);
        service.inscrire(f.bob, f.inf5153A);
        // Ces inscriptions d'informatique sont hors de la session en cours
        service.inscrire(f.alice, f.inf5153Hiver27);
        service.inscrire(f.bob, f.inf2050Hiver27);
        f.inscriptionPassee(f.chen, f.inf2050Ete);

        assertEquals(Optional.of(f.mathematiques), service.getProgrammePlusInscritsSessionCourante());
    }

    /**
     * Vérifie la règle de départage choisie pour F3 : à nombre égal
     * d'inscriptions, le programme au plus petit code est retenu.
     *
     * <p>Le programme de mathématiques, de code 6007, doit être préféré
     * à celui d'informatique, de code 7316.
     */
    @Test
    public void f3EgaliteDepartageeParLePlusPetitCode() {
        service.inscrire(f.dina, f.mat1600A);   // 6007
        service.inscrire(f.alice, f.inf5153A);  // 7316
        assertEquals(Optional.of(f.mathematiques), service.getProgrammePlusInscritsSessionCourante());
    }

    /**
     * Vérifie que F3 retourne un Optional vide lorsqu'aucune inscription
     * n'existe.
     */
    @Test
    public void f3AucuneInscriptionRetourneOptionalVide() {
        assertFalse(service.getProgrammePlusInscritsSessionCourante().isPresent());
    }

    /**
     * Vérifie que la recherche des inscriptions actives filtre
     * à la fois la session et l'état d'abandon.
     *
     * <p>Seule l'inscription de Fred à l'automne 2026 doit être retournée.
     * L'inscription abandonnée d'Alice à cette session et son inscription
     * à l'hiver 2027 sont exclues.
     */
    @Test
    public void getInscriptionsActivesFiltreParSession() {
        Etudiant fred = new Etudiant("FREF06069906", "Fred", "Felix", f.informatique, StatutEtudiant.QUEBEC);
        Inscription active = service.inscrire(fred, f.inf5153A);
        Inscription abandon = service.inscrire(f.alice, f.inf5153A);
        abandon.abandonner(LocalDate.of(2026, 10, 10));
        service.inscrire(f.alice, f.inf5153Hiver27);

        assertEquals(List.of(active), service.getInscriptionsActives(f.automne2026));
    }
}
