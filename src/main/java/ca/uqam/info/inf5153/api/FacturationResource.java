package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.MontantsAnneeDto;
import ca.uqam.info.inf5153.api.dto.MontantsSessionDto;
import ca.uqam.info.inf5153.api.dto.TotalProgrammeDto;
import ca.uqam.info.inf5153.api.dto.TotauxProgrammesDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.AnneeUniversitaire;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
import ca.uqam.info.inf5153.service.FacturationService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ressource REST des calculs de facturation (F3 et F4).
 *
 * <p>Seules les inscriptions actives sont facturees : une inscription abandonnee
 * n'est pas comptee. L'annee universitaire AAAA-BBBB regroupe l'automne AAAA,
 * l'hiver BBBB et l'ete BBBB.</p>
 */
@Path("/facturation")
public class FacturationResource {

    /** Format attendu pour une annee universitaire, par exemple 2025-2026. */
    private static final Pattern FORMAT_ANNEE = Pattern.compile("(\\d{4})-(\\d{4})");

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public FacturationResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * F3 : montant total paye par chaque categorie d'etudiants inscrits a un programme,
     * session par session, durant une annee universitaire.
     *
     * @param codeProgramme code du programme (parametre programme)
     * @param annee annee universitaire au format AAAA-AAAA (parametre annee)
     * @return 200 avec les montants, 400 si un parametre est absent ou invalide,
     *     ou 404 si le programme n'existe pas ou si l'annee n'a aucune session
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("categories")
    public Response getMontantsParCategorie(@QueryParam("programme") String codeProgramme,
                                            @QueryParam("annee") String annee) {
        if (codeProgramme == null || codeProgramme.isBlank()) {
            return erreur400("Le parametre programme est obligatoire");
        }
        AnneeUniversitaire anneeUniv;
        Programme programme;
        try {
            anneeUniv = lireAnnee(annee);
            programme = lireProgramme(codeProgramme);
        } catch (IllegalArgumentException exception) {
            return erreur400(exception.getMessage());
        }
        if (programme == null) {
            return erreur404("Le programme " + codeProgramme + " n'existe pas");
        }
        List<Session> sessions = bd.getSessionService().getSessionsAnnee(anneeUniv);
        if (sessions.isEmpty()) {
            return erreur404("Aucune session n'existe pour l'annee universitaire " + anneeUniv);
        }

        FacturationService facturation = bd.getFacturationService();
        List<MontantsSessionDto> lignes = new ArrayList<>();
        for (Session session : sessions) {
            Map<StatutEtudiant, BigDecimal> montants =
                    facturation.calculerMontantsParStatut(session, programme);
            lignes.add(new MontantsSessionDto(libelle(session),
                    montants.get(StatutEtudiant.QUEBEC),
                    montants.get(StatutEtudiant.CANADA_HORS_QUEBEC),
                    montants.get(StatutEtudiant.INTERNATIONAL)));
        }
        return Response.ok(new MontantsAnneeDto(lignes)).build();
    }

    /**
     * F4 : total facture pour chaque programme durant une annee universitaire,
     * trie en ordre decroissant du total (puis par code de programme en cas d'egalite).
     *
     * @param annee annee universitaire au format AAAA-AAAA (parametre annee)
     * @return 200 avec les totaux, 400 si le parametre est absent ou invalide,
     *     ou 404 si l'annee n'a aucune session
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("programmes")
    public Response getTotauxParProgramme(@QueryParam("annee") String annee) {
        AnneeUniversitaire anneeUniv;
        try {
            anneeUniv = lireAnnee(annee);
        } catch (IllegalArgumentException exception) {
            return erreur400(exception.getMessage());
        }
        List<Session> sessions = bd.getSessionService().getSessionsAnnee(anneeUniv);
        if (sessions.isEmpty()) {
            return erreur404("Aucune session n'existe pour l'annee universitaire " + anneeUniv);
        }

        FacturationService facturation = bd.getFacturationService();
        List<TotalProgrammeDto> lignes = new ArrayList<>();
        for (Programme programme : bd.getProgrammes().lister()) {
            lignes.add(new TotalProgrammeDto(String.valueOf(programme.getCode()),
                    facturation.calculerTotalProgramme(programme, sessions)));
        }
        lignes.sort(Comparator.comparing(TotalProgrammeDto::getTotal).reversed()
                .thenComparing(TotalProgrammeDto::getCodeProgramme));
        return Response.ok(new TotauxProgrammesDto(lignes)).build();
    }

    /**
     * Lit le parametre annee, au format AAAA-AAAA avec deux annees consecutives.
     *
     * @param annee valeur recue
     * @return l'annee universitaire
     * @throws IllegalArgumentException si le parametre est absent ou invalide
     */
    private static AnneeUniversitaire lireAnnee(String annee) {
        if (annee == null || annee.isBlank()) {
            throw new IllegalArgumentException("Le parametre annee est obligatoire");
        }
        Matcher m = FORMAT_ANNEE.matcher(annee.trim());
        if (!m.matches()
                || Integer.parseInt(m.group(2)) != Integer.parseInt(m.group(1)) + 1) {
            throw new IllegalArgumentException("Le parametre annee doit avoir le format"
                    + " AAAA-AAAA avec deux annees consecutives (ex. 2025-2026)");
        }
        return AnneeUniversitaire.depuisAnneeDebut(Integer.parseInt(m.group(1)));
    }

    /**
     * Lit le parametre programme et cherche le programme.
     *
     * @param code valeur recue (non vide)
     * @return le programme, ou null s'il n'existe pas
     * @throws IllegalArgumentException si le code n'est pas un entier positif
     */
    private Programme lireProgramme(String code) {
        int id;
        try {
            id = Integer.parseInt(code.trim());
        } catch (NumberFormatException exception) {
            id = -1;
        }
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Le parametre programme doit etre un entier positif");
        }
        return bd.getProgrammes().trouver(id).orElse(null);
    }

    /**
     * Retourne le libelle d'une session, par exemple "Automne 2025" ou "Été 2026".
     *
     * @param session session
     * @return libelle lisible de la session
     */
    private static String libelle(Session session) {
        String type = switch (session.getType()) {
            case AUTOMNE -> "Automne";
            case HIVER -> "Hiver";
            case ETE -> "Été";
        };
        return type + " " + session.getAnnee();
    }

    private static Response erreur400(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErreurDto(400, message))
                .build();
    }

    private static Response erreur404(String message) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErreurDto(404, message))
                .build();
    }
}
