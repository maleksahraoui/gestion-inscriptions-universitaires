package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.SessionDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.FabriqueSession;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Session;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Ressource REST des sessions : consultation, creation, modification et suppression.
 *
 * <p>Une session est identifiee par son code AAAAS (ex. 20263 = automne 2026).
 * A la creation, si les dates sont absentes, le calendrier par defaut de la fabrique
 * de session (patron Factory Method) est utilise.</p>
 */
@Path("/sessions")
public class SessionResource {

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public SessionResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Retourne toutes les sessions sous format JSON.
     *
     * @return liste des sessions, vide si aucune session n'existe
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SessionDto> getSessions() {
        List<SessionDto> liste = new ArrayList<>();
        for (Session session : bd.getSessions().lister()) {
            liste.add(new SessionDto(session));
        }
        return liste;
    }

    /**
     * Retourne une session identifiee par son code.
     *
     * @param code code AAAAS de la session
     * @return 200 avec la session, ou 404 si la session n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response getSessionByCode(@PathParam("code") String code) {
        Session session = trouver(code);
        if (session == null) {
            return erreur404Session(code);
        }
        return Response.ok(new SessionDto(session)).build();
    }

    /**
     * Cree une session apres validation du code, des dates et de l'unicite.
     *
     * @param dto donnees de la session ; les deux dates peuvent etre omises
     * @param uriInfo informations sur l'URI de la requete
     * @return 201 avec la session creee, ou 400 si les donnees sont invalides,
     *     si la session existe deja ou si ses dates chevauchent une autre session
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSession(SessionDto dto, @Context UriInfo uriInfo) {
        if (dto == null) {
            return erreur400("Les donnees de la session sont obligatoires");
        }
        if (dto.getCodeSession() == null) {
            return erreur400("Le code de la session est obligatoire");
        }
        int code = dto.getCodeSession();
        if (bd.getSessions().trouver(code).isPresent()) {
            return erreur400("La session " + code + " existe deja");
        }
        Session session;
        try {
            session = construireSession(dto);
        } catch (IllegalArgumentException exception) {
            return erreur400(exception.getMessage());
        }

        bd.getSessions().ajouter(session);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(code)).build();
        return Response.created(location).entity(new SessionDto(session)).build();
    }

    /**
     * Met a jour les dates d'une session existante.
     *
     * @param code code de la session a modifier
     * @param dto nouvelles donnees de la session ; le code doit etre celui de l'URI
     * @return 200 avec la session modifiee, 404 si la session est absente ou si les codes
     *     different, ou 400 si les donnees sont invalides ou si la session est utilisee
     *     par un groupe-cours
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response updateSession(@PathParam("code") String code, SessionDto dto) {
        Session actuelle = trouver(code);
        if (actuelle == null) {
            return erreur404Session(code);
        }
        if (dto != null && (dto.getCodeSession() == null
                || dto.getCodeSession() != actuelle.getCodeSession())) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le code de la representation ("
                            + dto.getCodeSession() + ") ne correspond pas au code de l'URI ("
                            + code + ")"))
                    .build();
        }
        if (dto == null) {
            return erreur400("Les donnees de la session sont obligatoires");
        }
        if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            return erreur400("La date de debut et la date de fin sont obligatoires"
                    + " pour une mise a jour");
        }
        if (estUtilisee(actuelle)) {
            return erreur400("La session " + code
                    + " ne peut pas etre modifiee car elle est utilisee par un groupe-cours");
        }
        Session modifiee;
        try {
            modifiee = construireSession(dto);
        } catch (IllegalArgumentException exception) {
            return erreur400(exception.getMessage());
        }

        bd.getSessions().supprimer(actuelle.getCodeSession());
        bd.getSessions().ajouter(modifiee);
        return Response.ok(new SessionDto(modifiee)).build();
    }

    /**
     * Supprime une session si elle n'est utilisee par aucun groupe-cours.
     *
     * @param code code de la session a supprimer
     * @return 204 sans contenu si la suppression reussit, 404 si la session est absente,
     *     ou 400 si elle est utilisee par un groupe-cours
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response deleteSession(@PathParam("code") String code) {
        Session session = trouver(code);
        if (session == null) {
            return erreur404Session(code);
        }
        if (estUtilisee(session)) {
            return erreur400("La session " + code
                    + " ne peut pas etre supprimee car elle est utilisee par un groupe-cours");
        }

        bd.getSessions().supprimer(session.getCodeSession());
        return Response.noContent().build();
    }

    /**
     * Valide les donnees recues et construit la session du domaine.
     *
     * <p>Regles : code AAAAS valide (dernier chiffre 1, 2 ou 3) ; dates au format
     * AAAA-MM-JJ, toutes les deux presentes ou toutes les deux absentes ; date de debut
     * dans l'annee du code ; date de fin apres la date de debut ; aucun chevauchement
     * avec une autre session.</p>
     *
     * @param dto donnees recues (code non null)
     * @return la session construite
     * @throws IllegalArgumentException avec le message d'erreur si une regle est violee
     */
    private Session construireSession(SessionDto dto) {
        int code = dto.getCodeSession();
        Session parDefaut;
        try {
            parDefaut = FabriqueSession.depuisCode(code);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Le code de session " + code
                    + " est invalide : format AAAAS attendu (1 = hiver, 2 = ete, 3 = automne)");
        }

        Session session;
        if (dto.getDateDebut() == null && dto.getDateFin() == null) {
            session = parDefaut;
        } else if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            throw new IllegalArgumentException(
                    "La date de debut et la date de fin doivent etre fournies ensemble");
        } else {
            LocalDate debut;
            LocalDate fin;
            try {
                debut = LocalDate.parse(dto.getDateDebut());
                fin = LocalDate.parse(dto.getDateFin());
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException(
                        "Les dates doivent etre valides et au format AAAA-MM-JJ");
            }
            if (fin.isBefore(debut)) {
                throw new IllegalArgumentException("La date de fin precede la date de debut");
            }
            if (debut.getYear() != parDefaut.getAnnee()) {
                throw new IllegalArgumentException("La date de debut doit etre dans l'annee "
                        + parDefaut.getAnnee() + " de la session " + code);
            }
            session = new Session(code, debut, fin);
        }

        for (Session autre : bd.getSessions().lister()) {
            if (autre.getCodeSession() != code && chevauche(session, autre)) {
                throw new IllegalArgumentException("Les dates de la session " + code
                        + " chevauchent celles de la session " + autre.getCodeSession());
            }
        }
        return session;
    }

    private static boolean chevauche(Session a, Session b) {
        return !a.getDateDebut().isAfter(b.getDateFin())
                && !b.getDateDebut().isAfter(a.getDateFin());
    }

    private boolean estUtilisee(Session session) {
        for (GroupeCours groupe : bd.getGroupesCours().lister()) {
            if (groupe.getSession().equals(session)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Cherche une session a partir du code recu dans l'URI.
     *
     * @param code code recu (peut ne pas etre un entier)
     * @return la session, ou null si le code n'est pas un entier ou si elle n'existe pas
     */
    private Session trouver(String code) {
        try {
            return bd.getSessions().trouver(Integer.parseInt(code)).orElse(null);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Response erreur404Session(String code) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErreurDto(404, "La session " + code + " n'existe pas"))
                .build();
    }

    private Response erreur400(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErreurDto(400, message))
                .build();
    }
}
