package ca.uqam.info.inf5153;

import ca.uqam.info.inf5153.depot.Depot;
import ca.uqam.info.inf5153.depot.DepotEnMemoire;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.FabriqueSession;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.GroupeCoursBuilder;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import ca.uqam.info.inf5153.externe.CalendrierRegistrariat;
import ca.uqam.info.inf5153.service.FacturationService;
import ca.uqam.info.inf5153.service.InscriptionService;
import ca.uqam.info.inf5153.service.SessionService;
import ca.uqam.info.inf5153.service.impl.AvisPlaceLiberee;
import ca.uqam.info.inf5153.service.impl.CalendrierRegistrariatAdapter;
import ca.uqam.info.inf5153.service.impl.DateLimiteAbandon;
import ca.uqam.info.inf5153.service.impl.DateLimiteInscription;
import ca.uqam.info.inf5153.service.impl.FacturationServiceImpl;
import ca.uqam.info.inf5153.service.impl.InscriptionServiceImpl;
import ca.uqam.info.inf5153.service.impl.JournalInscriptions;
import ca.uqam.info.inf5153.service.impl.OuvertureInscriptions;
import ca.uqam.info.inf5153.service.impl.TarificationParCredit;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Point d'entree : petite demonstration des cinq fonctionnalites.
 */
public final class Main {

    private Main() {
    }

    /**
     * Construit un jeu de donnees en memoire et affiche les resultats de F1 a F5.
     *
     * @param args arguments de la ligne de commande (ignores)
     */
    public static void main(String[] args) {
        ZoneId zone = ZoneId.of("America/Toronto");
        Clock horloge = Clock.fixed(
                LocalDate.of(2026, 10, 9).atStartOfDay(zone).toInstant(), zone);

        // Patron Factory Method : la session est creee a partir de son code AAAAS
        Session automne2026 = FabriqueSession.depuisCode(20263);
        Session hiver2027 = FabriqueSession.depuisCode(20271);

        Cours inf5153 = new Cours("INF5153", "Genie logiciel : conception", "", 3);
        Cours inf3135 = new Cours("INF3135", "Construction et maintenance de logiciels", "", 3);
        Programme informatique = new Programme(7316, "Informatique et genie logiciel");
        informatique.ajouterCours(inf5153);
        informatique.ajouterCours(inf3135);

        Enseignant enseignant = new Enseignant("BERC01", "Bergeron", "Claire");
        // Patron Builder : chaque groupe-cours est construit etape par etape
        GroupeCours inf5153A = new GroupeCoursBuilder().cours(inf5153).enseignant(enseignant)
                .session(automne2026).local("PK-1140").construire();
        GroupeCours inf3135A = new GroupeCoursBuilder().cours(inf3135).enseignant(enseignant)
                .session(automne2026).local("SH-2800").construire();
        GroupeCours inf5153H = new GroupeCoursBuilder().cours(inf5153).enseignant(enseignant)
                .session(hiver2027).maxInscriptions(30).local("PK-1140").construire();

        Depot<GroupeCours, String> groupes = new DepotEnMemoire<>(GroupeCours::getIdentifiant);
        groupes.ajouter(inf5153A);
        groupes.ajouter(inf3135A);
        groupes.ajouter(inf5153H);
        Depot<Inscription, String> depotInscriptions =
                new DepotEnMemoire<>(Inscription::getIdentifiant);

        // Patron Adapter : les sessions viennent du calendrier du Registrariat
        CalendrierRegistrariat calendrier = new CalendrierRegistrariat();
        calendrier.publierTrimestre("A2026", "2026-09-02", "2026-12-21");
        calendrier.publierTrimestre("H2027", "2027-01-06", "2027-04-23");
        SessionService sessionService = new CalendrierRegistrariatAdapter(calendrier, horloge);
        InscriptionServiceImpl inscriptions =
                new InscriptionServiceImpl(depotInscriptions, groupes, sessionService, horloge);

        // Patron Observer : le journal et les avis sont avertis de chaque changement
        JournalInscriptions journal = new JournalInscriptions();
        AvisPlaceLiberee avisPlaces = new AvisPlaceLiberee();
        inscriptions.ajouterObservateur(journal);
        inscriptions.ajouterObservateur(avisPlaces);

        FacturationService facturation = new FacturationServiceImpl(
                inscriptions, sessionService, new TarificationParCredit());

        Etudiant alice = new Etudiant("ALIA01019901", "Alice", "Anne", informatique,
                StatutEtudiant.QUEBEC);
        Etudiant chen = new Etudiant("CHEC03039903", "Chen", "Chao", informatique,
                StatutEtudiant.INTERNATIONAL);
        inscriptions.inscrire(alice, inf5153A);
        inscriptions.inscrire(alice, inf3135A);
        inscriptions.inscrire(chen, inf5153A);
        Inscription chenHiver = inscriptions.inscrire(chen, inf5153H);

        System.out.println("Session en cours : " + sessionService.getSessionCourante());
        System.out.println("F1 cours du programme : "
                + inscriptions.getCoursProgrammeSessionCourante(informatique));
        System.out.println("F2 inscrits a " + inf5153A.getIdentifiant() + " : "
                + inscriptions.compterInscritsSessionCourante(inf5153A));
        System.out.println("F3 programme le plus inscrit : "
                + inscriptions.getProgrammePlusInscritsSessionCourante().orElse(null));
        System.out.println("F4 total INF5153 (session en cours) : "
                + facturation.calculerTotalCoursSessionCourante(inf5153) + " $");
        System.out.println("F5 total informatique ("
                + automne2026.getAnneeUniversitaire() + ") : "
                + facturation.calculerTotalProgrammeAnneeCourante(informatique) + " $");

        // Patron Decorator : le portail etudiant ajoute les dates du calendrier
        InscriptionService portail = new DateLimiteAbandon(
                new DateLimiteInscription(
                        new OuvertureInscriptions(inscriptions, 30, horloge), 14, horloge), 60);
        try {
            portail.inscrire(chen, inf3135A);
        } catch (RegleInscriptionException ex) {
            System.out.println("Portail : " + ex.getMessage());
        }
        inscriptions.abandonner(chenHiver, LocalDate.now(horloge));
        System.out.println("Journal : " + journal.getEntrees());
        System.out.println("Avis : " + avisPlaces.getAvis());
        System.out.println("Inscriptions completees!");
    }
}
