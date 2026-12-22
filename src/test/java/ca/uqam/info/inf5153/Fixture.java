package ca.uqam.info.inf5153;

import ca.uqam.info.inf5153.depot.Depot;
import ca.uqam.info.inf5153.depot.DepotEnMemoire;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import ca.uqam.info.inf5153.service.impl.FacturationServiceImpl;
import ca.uqam.info.inf5153.service.impl.InscriptionServiceImpl;
import ca.uqam.info.inf5153.service.impl.SessionServiceImpl;
import ca.uqam.info.inf5153.service.impl.TarificationParCredit;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Jeu de donnees commun aux tests. La "date du jour" est fixee au 9 octobre 2026
 * grace a une Clock : la session en cours est donc l'automne 2026 (20263),
 * et l'annee universitaire en cours est 2026-2027.
 */
public class Fixture {
    public static final ZoneId ZONE = ZoneId.of("America/Toronto");
    public static final LocalDate AUJOURDHUI = LocalDate.of(2026, 10, 9);

    public final Clock horloge = Clock.fixed(ZonedDateTime.of(AUJOURDHUI.atTime(12, 0), ZONE).toInstant(), ZONE);

    // Sessions : annee 2025-2026 (hiver et ete 2026), annee 2026-2027 (automne 2026, hiver 2027)
    public final Session hiver2026 = new Session(20261, LocalDate.of(2026, 1, 6), LocalDate.of(2026, 4, 24));
    public final Session ete2026 = new Session(20262, LocalDate.of(2026, 5, 4), LocalDate.of(2026, 8, 21));
    public final Session automne2026 = new Session(20263, LocalDate.of(2026, 9, 2), LocalDate.of(2026, 12, 21));
    public final Session hiver2027 = new Session(20271, LocalDate.of(2027, 1, 6), LocalDate.of(2027, 4, 23));

    // Cours (MAT1600 vaut 4 credits pour verifier le calcul par credit)
    public final Cours inf5153 = new Cours("INF5153", "Genie logiciel : conception", "", 3);
    public final Cours inf3135 = new Cours("INF3135", "Construction et maintenance de logiciels", "", 3);
    public final Cours inf5190 = new Cours("INF5190", "Programmation Web avancee", "", 3);
    public final Cours inf1070 = new Cours("INF1070", "Utilisation et administration des systemes", "", 3);
    public final Cours inf2050 = new Cours("INF2050", "Outils et pratiques de developpement", "", 3);
    public final Cours mat1600 = new Cours("MAT1600", "Algebre matricielle", "", 4);

    public final Programme informatique = new Programme(7316, "Informatique et genie logiciel");
    public final Programme mathematiques = new Programme(6007, "Mathematiques");

    public final Enseignant bergeron = new Enseignant("BERC01", "Bergeron", "Claire");
    public final Enseignant tremblay = new Enseignant("TREJ01", "Tremblay", "Julie");

    // Groupes-cours de la session en cours (automne 2026)
    public final GroupeCours inf5153A = new GroupeCours(inf5153, bergeron, automne2026, 30, "PK-1140");
    public final GroupeCours inf5153B = new GroupeCours(inf5153, bergeron, automne2026, 2, "PK-1610");
    public final GroupeCours inf3135A = new GroupeCours(inf3135, tremblay, automne2026, 30, "SH-2800");
    public final GroupeCours inf5190A = new GroupeCours(inf5190, tremblay, automne2026, 30, "PK-1620");
    public final GroupeCours inf1070A = new GroupeCours(inf1070, tremblay, automne2026, 30, "SH-3220");
    public final GroupeCours mat1600A = new GroupeCours(mat1600, tremblay, automne2026, 30, "PK-5115");
    // Groupes-cours d'autres sessions
    public final GroupeCours inf2050Ete = new GroupeCours(inf2050, tremblay, ete2026, 30, "PK-1140");
    public final GroupeCours inf5153Hiver27 = new GroupeCours(inf5153, bergeron, hiver2027, 30, "PK-1140");
    public final GroupeCours inf2050Hiver27 = new GroupeCours(inf2050, tremblay, hiver2027, 30, "SH-2800");

    // Etudiants
    public final Etudiant alice = new Etudiant("ALIA01019901", "Alice", "Anne", informatique, StatutEtudiant.QUEBEC);
    public final Etudiant bob = new Etudiant("BOBB02029902", "Bob", "Benoit", informatique, StatutEtudiant.CANADA_HORS_QUEBEC);
    public final Etudiant chen = new Etudiant("CHEC03039903", "Chen", "Chao", informatique, StatutEtudiant.INTERNATIONAL);
    public final Etudiant dina = new Etudiant("DIND04049904", "Dina", "Diane", mathematiques, StatutEtudiant.QUEBEC);
    public final Etudiant eric = new Etudiant("ERIE05059905", "Eric", "Emile", mathematiques, StatutEtudiant.QUEBEC);
    public final Etudiant gabriel = new Etudiant("GABG07079907", "Gabriel", "Gilles", informatique, StatutEtudiant.INTERNATIONAL);

    // Depots
    public final Depot<Session, Integer> depotSessions = new DepotEnMemoire<>(Session::getCodeSession);
    public final Depot<GroupeCours, String> depotGroupes = new DepotEnMemoire<>(GroupeCours::getIdentifiant);
    public final Depot<Inscription, String> depotInscriptions = new DepotEnMemoire<>(Inscription::getIdentifiant);

    // Services
    public final SessionServiceImpl sessionService;
    public final InscriptionServiceImpl inscriptionService;
    public final TarificationParCredit tarification = new TarificationParCredit();
    public final FacturationServiceImpl facturationService;

    public Fixture() {
        for (Cours c : new Cours[]{inf5153, inf3135, inf5190, inf1070, inf2050, mat1600}) {
            informatique.ajouterCours(c);
        }
        mathematiques.ajouterCours(mat1600);

        for (Session s : new Session[]{hiver2026, ete2026, automne2026, hiver2027}) {
            depotSessions.ajouter(s);
        }
        for (GroupeCours gc : new GroupeCours[]{inf5153A, inf5153B, inf3135A, inf5190A, inf1070A, mat1600A,
                inf2050Ete, inf5153Hiver27, inf2050Hiver27}) {
            depotGroupes.ajouter(gc);
        }

        sessionService = new SessionServiceImpl(depotSessions, horloge);
        inscriptionService = new InscriptionServiceImpl(depotInscriptions, depotGroupes, sessionService, horloge);
        facturationService = new FacturationServiceImpl(inscriptionService, sessionService, tarification);
    }

    /** Ajoute directement une inscription passee (sans passer par les regles du service). */
    public Inscription inscriptionPassee(Etudiant e, GroupeCours gc) {
        Inscription i = new Inscription(e, gc, gc.getSession().getDateDebut());
        depotInscriptions.ajouter(i);
        return i;
    }
}
