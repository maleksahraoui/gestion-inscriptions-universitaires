package ca.uqam.info.inf5153.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import ca.uqam.info.inf5153.Fixture;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests du patron Builder : {@link GroupeCoursBuilder}.
 */
public class GroupeCoursBuilderTest {

    private Fixture f;

    /** Prepare un jeu de donnees neuf avant chaque test. */
    @Before
    public void setUp() {
        f = new Fixture();
    }

    /**
     * Toutes les etapes, dans un ordre quelconque, donnent le meme groupe que le constructeur.
     */
    @Test
    public void construitUnGroupeComplet() {
        GroupeCours groupe = new GroupeCoursBuilder()
                .local("PK-1610")
                .session(f.automne2026)
                .maxInscriptions(2)
                .enseignant(f.bergeron)
                .cours(f.inf5153)
                .construire();

        assertEquals(f.inf5153B, groupe);
        assertEquals(f.inf5153, groupe.getCours());
        assertEquals(f.bergeron, groupe.getEnseignant());
        assertEquals(f.automne2026, groupe.getSession());
        assertEquals(2, groupe.getMaxInscriptions());
        assertEquals("PK-1610", groupe.getLocal());
    }

    /**
     * Sans appel a maxInscriptions, la capacite vaut 30 ; le local est nettoye.
     */
    @Test
    public void capaciteParDefautEtLocalNettoye() {
        GroupeCours groupe = new GroupeCoursBuilder()
                .cours(f.inf3135)
                .enseignant(f.tremblay)
                .session(f.automne2026)
                .local("  SH-2800 ")
                .construire();

        assertEquals(GroupeCoursBuilder.CAPACITE_PAR_DEFAUT, groupe.getMaxInscriptions());
        assertEquals("SH-2800", groupe.getLocal());
        assertEquals("INF3135-20263-SH-2800", groupe.getIdentifiant());
    }

    /**
     * Un groupe incomplet est refuse et le message nomme tous les elements manquants.
     */
    @Test
    public void refuseUnGroupeIncomplet() {
        GroupeCoursBuilder builder = new GroupeCoursBuilder().cours(f.inf5153).local("PK-1140");

        IllegalStateException ex =
                assertThrows(IllegalStateException.class, builder::construire);

        assertEquals("Groupe-cours incomplet, il manque : enseignant, session",
                ex.getMessage());
    }

    /**
     * Les valeurs invalides sont refusees des l'etape concernee.
     */
    @Test
    public void refuseLesValeursInvalides() {
        GroupeCoursBuilder builder = new GroupeCoursBuilder();

        assertThrows(IllegalArgumentException.class, () -> builder.maxInscriptions(0));
        assertThrows(IllegalArgumentException.class, () -> builder.maxInscriptions(-5));
        assertThrows(IllegalArgumentException.class, () -> builder.local("   "));
        assertThrows(NullPointerException.class, () -> builder.cours(null));
    }

    /**
     * Un groupe construit par le builder s'utilise comme les autres dans le service.
     */
    @Test
    public void groupeConstruitUtilisableParLeService() {
        GroupeCours groupe = new GroupeCoursBuilder()
                .cours(f.inf5190)
                .enseignant(f.tremblay)
                .session(f.automne2026)
                .maxInscriptions(1)
                .local("PK-2000")
                .construire();
        f.depotGroupes.ajouter(groupe);

        f.inscriptionService.inscrire(f.alice, groupe);

        assertEquals(1, f.inscriptionService.compterInscritsSessionCourante(groupe));
        assertThrows(RegleInscriptionException.class,
                () -> f.inscriptionService.inscrire(f.bob, groupe));
    }
}
