package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.InscriptionDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.FabriqueSession;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.RegleInscriptionException;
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
import jakarta.ws.rs.QueryParam;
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
 * Ressource REST des inscriptions : consultation, creation, modification et suppression.
 */
@Path("/inscriptions")
public class InscriptionResource {

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public InscriptionResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Retourne toutes les inscriptions, actives ou abandonnees, sous format JSON.
     *
     * @return liste des inscriptions, vide si aucune inscription n'existe
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<InscriptionDto> getInscriptions() {
        List<InscriptionDto> liste = new ArrayList<>();
        for (Inscription inscription : bd.getInscriptions().lister()) {
            liste.add(new InscriptionDto(inscription));
        }
        return liste;
    }

    /**
     * Retourne les inscriptions internationales d'une session et d'un programme (F2).
     *
     * @param codeSession code AAAAS de la session, fourni par le parametre session
     * @param codeProgramme code du programme, fourni par le parametre programme
     * @return 200 avec une liste, 400 si un parametre est invalide, ou 404 si la session
     *     ou le programme n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("internationales")
    public Response getInscriptionsInternationales(@QueryParam("session") String codeSession,
                                                  @QueryParam("programme") String codeProgramme) {
        if (codeSession == null || codeSession.isBlank()) {
            return erreur400("Le parametre session est obligatoire");
        }
        if (codeProgramme == null || codeProgramme.isBlank()) {
            return erreur400("Le parametre programme est obligatoire");
        }
        int sessionId;
        int programmeId;
        try {
            sessionId = Integer.parseInt(codeSession);
            FabriqueSession.depuisCode(sessionId);
        } catch (IllegalArgumentException exception) {
            return erreur400("Le parametre session doit etre un code AAAAS valide"
                    + " (1 = hiver, 2 = ete, 3 = automne)");
        }
        try {
            programmeId = Integer.parseInt(codeProgramme);
            if (programmeId <= 0) {
                return erreur400("Le parametre programme doit etre un entier positif");
            }
        } catch (NumberFormatException exception) {
            return erreur400("Le parametre programme doit etre un entier positif");
        }
        Session session = bd.getSessions().trouver(sessionId).orElse(null);
        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "La session " + sessionId + " n'existe pas"))
                    .build();
        }
        Programme programme = bd.getProgrammes().trouver(programmeId).orElse(null);
        if (programme == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le programme " + programmeId + " n'existe pas"))
                    .build();
        }
        List<InscriptionDto> resultat = bd.getInscriptionService()
                .getInscriptionsInternationales(session, programme).stream()
                .map(InscriptionDto::new).toList();
        return Response.ok(resultat).build();
    }

    /**
     * Retourne l'inscription d'un etudiant a un groupe-cours.
     *
     * @param codePermanent code permanent de l'etudiant
     * @param idGroupe identifiant du groupe-cours
     * @return 200 avec l'inscription, ou 404 si elle n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}/{idGroupe}")
    public Response getInscription(@PathParam("codePermanent") String codePermanent,
                                   @PathParam("idGroupe") String idGroupe) {
        String identifiant = codePermanent + "|" + idGroupe;
        Inscription inscription = bd.getInscriptions().trouver(identifiant).orElse(null);
        if (inscription == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'inscription de l'etudiant " + codePermanent
                            + " au groupe " + idGroupe + " n'existe pas"))
                    .build();
        }
        return Response.ok(new InscriptionDto(inscription)).build();
    }

    /**
     * Cree une inscription apres validation des dependances et des regles metier.
     *
     * @param dto donnees de l'inscription ; la date du jour est utilisee si la date est absente
     * @param uriInfo informations sur l'URI de la requete
     * @return 201 avec l'inscription creee, ou 400 si la creation est refusee
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createInscription(InscriptionDto dto, @Context UriInfo uriInfo) {
        if (dto == null) {
            return erreur400("Les donnees de l'inscription sont obligatoires");
        }
        if (dto.getCodePermanent() == null || dto.getCodePermanent().isBlank()) {
            return erreur400("Le code permanent de l'etudiant est obligatoire");
        }
        if (dto.getIdGroupe() == null || dto.getIdGroupe().isBlank()) {
            return erreur400("L'identifiant du groupe-cours est obligatoire");
        }
        Etudiant etudiant = bd.getEtudiants().trouver(dto.getCodePermanent()).orElse(null);
        if (etudiant == null) {
            return erreur400("L'etudiant " + dto.getCodePermanent() + " n'existe pas");
        }
        GroupeCours groupe = bd.getGroupesCours().trouver(dto.getIdGroupe()).orElse(null);
        if (groupe == null) {
            return erreur400("Le groupe-cours " + dto.getIdGroupe() + " n'existe pas");
        }

        LocalDate dateInscription;
        LocalDate dateAbandon;
        URI location;
        try {
            dateInscription = lireDate(dto.getDateInscription(), "dateInscription");
            if (dateInscription == null) {
                dateInscription = LocalDate.now(bd.getHorloge());
            }
            dateAbandon = lireDate(dto.getDateAbandon(), "dateAbandon");
            if (dateAbandon != null && dateAbandon.isBefore(dateInscription)) {
                return erreur400("La date d'abandon precede la date d'inscription");
            }
            if (dto.getNote() != null && (!Double.isFinite(dto.getNote())
                    || dto.getNote() < 0 || dto.getNote() > 100)) {
                return erreur400("La note doit etre entre 0 et 100");
            }
            location = uriInfo.getAbsolutePathBuilder().path("{codePermanent}/{idGroupe}")
                    .resolveTemplate("codePermanent", dto.getCodePermanent())
                    .resolveTemplate("idGroupe", dto.getIdGroupe()).build();
        } catch (IllegalArgumentException exception) {
            return erreur400(exception.getMessage());
        }

        Inscription inscription;
        try {
            inscription = bd.getInscriptionService().inscrire(etudiant, groupe, dateInscription);
        } catch (RegleInscriptionException exception) {
            return erreur400(exception.getMessage());
        }
        if (dto.getNote() != null) {
            inscription.attribuerNote(dto.getNote());
        }
        if (dateAbandon != null) {
            bd.getInscriptionService().abandonner(inscription, dateAbandon);
        }
        return Response.created(location).entity(new InscriptionDto(inscription)).build();
    }

    /**
     * Met a jour la note et l'abandon d'une inscription en conservant son identite et sa date.
     *
     * @param codePermanent code permanent de l'etudiant
     * @param idGroupe identifiant du groupe-cours
     * @param dto representation de l'inscription a mettre a jour
     * @return 200 avec l'inscription modifiee, 404 si elle est absente ou si les identifiants
     *     different, ou 400 si la modification est invalide
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}/{idGroupe}")
    public Response updateInscription(@PathParam("codePermanent") String codePermanent,
                                      @PathParam("idGroupe") String idGroupe,
                                      InscriptionDto dto) {
        Inscription inscription = bd.getInscriptions()
                .trouver(codePermanent + "|" + idGroupe).orElse(null);
        if (inscription == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'inscription de l'etudiant " + codePermanent
                            + " au groupe " + idGroupe + " n'existe pas"))
                    .build();
        }
        if (dto == null) {
            return erreur400("Les donnees de l'inscription sont obligatoires");
        }
        if (!codePermanent.equals(dto.getCodePermanent()) || !idGroupe.equals(dto.getIdGroupe())) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Les identifiants de la representation"
                            + " ne correspondent pas a ceux de l'URI de l'inscription"
                            + " de l'etudiant "
                            + codePermanent + " au groupe " + idGroupe))
                    .build();
        }
        try {
            LocalDate dateInscription = lireDate(dto.getDateInscription(), "dateInscription");
            if (dateInscription == null) {
                return erreur400("La date d'inscription est obligatoire pour une mise a jour");
            }
            if (!dateInscription.equals(inscription.getDateInscription())) {
                return erreur400("La date d'inscription ne peut pas etre modifiee");
            }
            LocalDate dateAbandon = lireDate(dto.getDateAbandon(), "dateAbandon");
            bd.getInscriptionService().mettreAJour(inscription, dto.getNote(), dateAbandon);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return erreur400(exception.getMessage());
        }
        return Response.ok(new InscriptionDto(inscription)).build();
    }

    /**
     * Supprime definitivement l'inscription d'un etudiant a un groupe-cours.
     *
     * @param codePermanent code permanent de l'etudiant
     * @param idGroupe identifiant du groupe-cours
     * @return 204 sans contenu si la suppression reussit, ou 404 si l'inscription est absente
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}/{idGroupe}")
    public Response deleteInscription(@PathParam("codePermanent") String codePermanent,
                                      @PathParam("idGroupe") String idGroupe) {
        boolean supprimee = bd.getInscriptions().supprimer(codePermanent + "|" + idGroupe);
        if (!supprimee) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'inscription de l'etudiant " + codePermanent
                            + " au groupe " + idGroupe + " n'existe pas"))
                    .build();
        }
        return Response.noContent().build();
    }

    /**
     * Lit une date JSON facultative et refuse les formats ou dates invalides.
     *
     * @param valeur date au format AAAA-MM-JJ, ou null
     * @param champ nom du champ pour le message d'erreur
     * @return date lue, ou null si elle est absente
     * @throws IllegalArgumentException si la date est invalide
     */
    private LocalDate lireDate(String valeur, String champ) {
        if (valeur == null) {
            return null;
        }
        if (!valeur.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new IllegalArgumentException(champ + " doit respecter le format AAAA-MM-JJ");
        }
        try {
            return LocalDate.parse(valeur);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(champ + " contient une date invalide");
        }
    }

    /**
     * Construit une reponse d'erreur de validation au format JSON.
     *
     * @param message description de l'erreur
     * @return reponse HTTP 400
     */
    private Response erreur400(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErreurDto(400, message))
                .build();
    }
}
