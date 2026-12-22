package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.FabriqueSession;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.GroupeCoursBuilder;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;

/**
 * Initialisation de la base de donnees en memoire avec un jeu de donnees de demonstration.
 *
 * <p>Les donnees couvrent deux annees universitaires (2025-2026 et 2026-2027), trois
 * programmes et les trois statuts d'etudiants, pour que chaque URI de l'API retourne
 * un resultat non vide. La session en cours est l'automne 2026 (20263).</p>
 */
public final class InitialisationDonnees {

    private InitialisationDonnees() {
    }

    /**
     * Remplit la base de donnees avec les donnees de demonstration.
     *
     * <p>Les inscriptions passent par le service d'inscription : les regles d'affaires
     * sont donc appliquees aussi aux donnees initiales.</p>
     *
     * @param bd base de donnees a remplir
     */
    public static void init(BaseDeDonnees bd) {
        // Cours
        Cours inf1070 = new Cours("INF1070", "Utilisation des systemes informatiques",
                "Introduction aux systemes d'exploitation", 3);
        Cours inf2120 = new Cours("INF2120", "Programmation II",
                "Programmation orientee objet en Java", 3);
        Cours inf3135 = new Cours("INF3135", "Construction et maintenance de logiciels",
                "Programmation en C et outils de developpement", 3);
        Cours inf5153 = new Cours("INF5153", "Genie logiciel : conception",
                "Patrons de conception et architecture logicielle", 3);
        Cours mat1060 = new Cours("MAT1060", "Mathematiques algorithmiques",
                "Logique, ensembles et denombrement", 4);
        for (Cours c : new Cours[] {inf1070, inf2120, inf3135, inf5153, mat1060}) {
            bd.getCours().ajouter(c);
        }

        // Programmes et leurs cours
        Programme genieLogiciel =
                new Programme(7316, "Baccalaureat en informatique et genie logiciel");
        genieLogiciel.ajouterCours(inf1070);
        genieLogiciel.ajouterCours(inf2120);
        genieLogiciel.ajouterCours(inf3135);
        genieLogiciel.ajouterCours(inf5153);
        Programme informatique = new Programme(7416, "Baccalaureat en informatique");
        informatique.ajouterCours(inf1070);
        informatique.ajouterCours(inf2120);
        informatique.ajouterCours(mat1060);
        Programme certificat = new Programme(4733, "Certificat en informatique");
        certificat.ajouterCours(inf1070);
        bd.getProgrammes().ajouter(genieLogiciel);
        bd.getProgrammes().ajouter(informatique);
        bd.getProgrammes().ajouter(certificat);

        // Enseignants
        Enseignant bergeron = new Enseignant("BERC01", "Bergeron", "Claire");
        Enseignant tremblay = new Enseignant("TREJ02", "Tremblay", "Julie");
        Enseignant gagnon = new Enseignant("GAGL03", "Gagnon", "Luc");
        bd.getEnseignants().ajouter(bergeron);
        bd.getEnseignants().ajouter(tremblay);
        bd.getEnseignants().ajouter(gagnon);

        // Sessions des annees 2025-2026 et 2026-2027 (patron Factory Method)
        Session a2025 = FabriqueSession.depuisCode(20253);
        Session h2026 = FabriqueSession.depuisCode(20261);
        Session e2026 = FabriqueSession.depuisCode(20262);
        Session a2026 = FabriqueSession.depuisCode(20263);
        Session h2027 = FabriqueSession.depuisCode(20271);
        Session e2027 = FabriqueSession.depuisCode(20272);
        for (Session s : new Session[] {a2025, h2026, e2026, a2026, h2027, e2027}) {
            bd.getSessions().ajouter(s);
        }

        // Etudiants : les trois statuts sont representes
        Etudiant alice = new Etudiant("TREA01019901", "Tremblay", "Alice", genieLogiciel,
                StatutEtudiant.QUEBEC);
        Etudiant marc = new Etudiant("ROYM02029902", "Roy", "Marc", genieLogiciel,
                StatutEtudiant.CANADA_HORS_QUEBEC);
        Etudiant chen = new Etudiant("CHEC03039903", "Chen", "Chao", genieLogiciel,
                StatutEtudiant.INTERNATIONAL);
        Etudiant fatou = new Etudiant("DIAF04049904", "Diallo", "Fatou", informatique,
                StatutEtudiant.INTERNATIONAL);
        Etudiant sophie = new Etudiant("LAVS05059905", "Lavoie", "Sophie", informatique,
                StatutEtudiant.QUEBEC);
        Etudiant thomas = new Etudiant("MART06069906", "Martin", "Thomas", certificat,
                StatutEtudiant.CANADA_HORS_QUEBEC);
        for (Etudiant e : new Etudiant[] {alice, marc, chen, fatou, sophie, thomas}) {
            bd.getEtudiants().ajouter(e);
        }

        // Groupes-cours (patron Builder)
        GroupeCours inf1070A25 = groupe(bd, inf1070, bergeron, a2025, "PK-1140");
        GroupeCours inf2120A25 = groupe(bd, inf2120, tremblay, a2025, "SH-2800");
        GroupeCours inf3135H26 = groupe(bd, inf3135, gagnon, h2026, "PK-1140");
        GroupeCours mat1060H26 = groupe(bd, mat1060, tremblay, h2026, "SH-3420");
        GroupeCours inf2120E26 = groupe(bd, inf2120, tremblay, e2026, "PK-1620");
        GroupeCours inf5153A26g1 = groupe(bd, inf5153, bergeron, a2026, "PK-1140");
        GroupeCours inf5153A26g2 = groupe(bd, inf5153, bergeron, a2026, "PK-1620");
        GroupeCours inf3135A26 = groupe(bd, inf3135, gagnon, a2026, "SH-2800");
        GroupeCours inf1070A26 = groupe(bd, inf1070, tremblay, a2026, "SH-3420");
        GroupeCours inf5153H27 = groupe(bd, inf5153, bergeron, h2027, "PK-1140");

        // Inscriptions de l'annee 2025-2026
        inscrire(bd, alice, inf1070A25);
        inscrire(bd, marc, inf1070A25);
        inscrire(bd, fatou, inf1070A25);
        inscrire(bd, chen, inf2120A25);
        inscrire(bd, fatou, inf2120A25);
        inscrire(bd, sophie, inf2120A25);
        inscrire(bd, alice, inf3135H26);
        inscrire(bd, chen, inf3135H26);
        inscrire(bd, fatou, mat1060H26);
        inscrire(bd, sophie, mat1060H26);
        inscrire(bd, marc, inf2120E26);
        inscrire(bd, fatou, inf2120E26);

        // Inscriptions de l'annee 2026-2027 (session en cours : automne 2026)
        inscrire(bd, alice, inf5153A26g1);
        inscrire(bd, chen, inf5153A26g1);
        inscrire(bd, marc, inf5153A26g2);
        inscrire(bd, alice, inf3135A26);
        inscrire(bd, fatou, inf1070A26);
        inscrire(bd, thomas, inf1070A26);
        Inscription abandon = inscrire(bd, sophie, inf1070A26);
        inscrire(bd, chen, inf5153H27);

        // Une inscription abandonnee : elle n'est ni comptee ni facturee
        bd.getInscriptionService().abandonner(abandon, BaseDeDonnees.DATE_DU_JOUR);
    }

    private static GroupeCours groupe(BaseDeDonnees bd, Cours c, Enseignant e, Session s,
                                      String local) {
        GroupeCours gc = new GroupeCoursBuilder()
                .cours(c).enseignant(e).session(s).local(local).construire();
        bd.getGroupesCours().ajouter(gc);
        return gc;
    }

    private static Inscription inscrire(BaseDeDonnees bd, Etudiant e, GroupeCours gc) {
        return bd.getInscriptionService().inscrire(e, gc);
    }
}
