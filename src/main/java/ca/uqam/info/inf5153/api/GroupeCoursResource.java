package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.GroupeCoursDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.GroupeCours;
import ca.uqam.info.inf5153.domain.GroupeCoursBuilder;
import ca.uqam.info.inf5153.domain.Inscription;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Ressource REST des groupes-cours : consultation, creation, modification et suppression.
 *
 * <p>Un groupe-cours est identifie par {@code SIGLE-SESSION-LOCAL}
 * (ex. {@code INF5153-20263-PK-1140}). La creation passe par le patron Builder
 * ({@link GroupeCoursBuilder}).</p>
 */
@Path("/groupes-cours")
public class GroupeCoursResource {

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public GroupeCoursResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Retourne tous les groupes-cours sous format JSON.
     *
     * @return liste des groupes-cours, vide si aucun groupe-cours n'existe
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<GroupeCoursDto> getGroupesCours() {
        List<GroupeCoursDto> liste = new ArrayList<>();
        for (GroupeCours groupe : bd.getGroupesCours().lister()) {
            liste.add(versDto(groupe));
        }
        return liste;
    }

    /**
     * Retourne un groupe-cours identifie par son identifiant.
     *
     * @param id identifiant SIGLE-SESSION-LOCAL du groupe-cours
     * @return 200 avec le groupe-cours, ou 404 s'il n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{id}")
    public Response getGroupeCours(@PathParam("id") String id) {
        GroupeCours groupe = bd.getGroupesCours().trouver(id).orElse(null);
        if (groupe == null) {
            return erreur404("Le groupe-cours " + id + " n'existe pas");
        }
        return Response.ok(versDto(groupe)).build();
    }

    /**
     * Cree un groupe-cours apres validation des donnees et de l'existence du cours, de
     * l'enseignant et de la session. La capacite vaut 30 si elle est absente.
     *
     * @param dto donnees du groupe-cours a creer
     * @param uriInfo informations sur l'URI de la requete
     * @return 201 avec le groupe-cours cree, ou 400 si les donnees sont invalides, si une
     *     ressource dependante n'existe pas ou si le groupe-cours existe deja
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createGroupeCours(GroupeCoursDto dto, @Context UriInfo uriInfo) {
        String erreur = validerGroupeCours(dto);
        if (erreur != null) {
            return erreur400(erreur);
        }
        String id = identifiantDe(dto);
        if (dto.getIdentifiant() != null && !dto.getIdentifiant().equals(id)) {
            return erreur400("L'identifiant " + dto.getIdentifiant()
                    + " ne correspond pas au sigle, a la session et au local (" + id + ")");
        }
        Cours cours = bd.getCours().trouver(dto.getSigle()).orElse(null);
        if (cours == null) {
            return erreur400("Le cours " + dto.getSigle() + " n'existe pas");
        }
        Enseignant enseignant = bd.getEnseignants().trouver(dto.getCodeEnseignant()).orElse(null);
        if (enseignant == null) {
            return erreur400("L'enseignant " + dto.getCodeEnseignant() + " n'existe pas");
        }
        Session session = bd.getSessions().trouver(dto.getCodeSession()).orElse(null);
        if (session == null) {
            return erreur400("La session " + dto.getCodeSession() + " n'existe pas");
        }
        if (bd.getGroupesCours().trouver(id).isPresent()) {
            return erreur400("Le groupe-cours " + id + " existe deja");
        }

        GroupeCoursBuilder builder = new GroupeCoursBuilder()
                .cours(cours).enseignant(enseignant).session(session).local(dto.getLocal());
        if (dto.getMaxInscriptions() != null) {
            builder.maxInscriptions(dto.getMaxInscriptions());
        }
        GroupeCours groupe = builder.construire();
        bd.getGroupesCours().ajouter(groupe);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path("{id}").resolveTemplate("id", id).build();
        return Response.created(location).entity(versDto(groupe)).build();
    }

    /**
     * Met a jour l'enseignant et la capacite d'un groupe-cours existant. Le sigle, la
     * session et le local forment l'identifiant et doivent correspondre a l'URI.
     *
     * @param id identifiant du groupe-cours a modifier
     * @param dto nouvelles donnees du groupe-cours
     * @return 200 avec le groupe-cours modifie, 404 si le groupe-cours est absent ou si
     *     l'identifiant de la representation differe de celui de l'URI, ou 400 si les
     *     donnees sont invalides
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{id}")
    public Response updateGroupeCours(@PathParam("id") String id, GroupeCoursDto dto) {
        GroupeCours groupe = bd.getGroupesCours().trouver(id).orElse(null);
        if (groupe == null) {
            return erreur404("Le groupe-cours " + id + " n'existe pas");
        }
        String erreur = validerGroupeCours(dto);
        if (erreur != null) {
            return erreur400(erreur);
        }
        String idRepresentation = dto.getIdentifiant() != null
                ? dto.getIdentifiant() : identifiantDe(dto);
        if (!id.equals(idRepresentation) || !id.equals(identifiantDe(dto))) {
            return erreur404("L'identifiant de la representation (" + idRepresentation
                    + ") ne correspond pas a l'identifiant de l'URI (" + id + ")");
        }
        Enseignant enseignant = bd.getEnseignants().trouver(dto.getCodeEnseignant()).orElse(null);
        if (enseignant == null) {
            return erreur400("L'enseignant " + dto.getCodeEnseignant() + " n'existe pas");
        }
        int max = dto.getMaxInscriptions() != null
                ? dto.getMaxInscriptions() : groupe.getMaxInscriptions();
        int inscrits = compterInscrits(groupe);
        if (max < inscrits) {
            return erreur400("Le nombre maximal d'inscriptions (" + max
                    + ") ne peut pas etre plus petit que le nombre d'inscrits (" + inscrits + ")");
        }

        groupe.mettreAJour(enseignant, max);
        return Response.ok(versDto(groupe)).build();
    }

    /**
     * Supprime un groupe-cours s'il n'a aucune inscription.
     *
     * @param id identifiant du groupe-cours a supprimer
     * @return 204 sans contenu si la suppression reussit, 404 si le groupe-cours est absent,
     *     ou 400 s'il a des inscriptions
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{id}")
    public Response deleteGroupeCours(@PathParam("id") String id) {
        GroupeCours groupe = bd.getGroupesCours().trouver(id).orElse(null);
        if (groupe == null) {
            return erreur404("Le groupe-cours " + id + " n'existe pas");
        }
        boolean aDesInscriptions = bd.getInscriptions().lister().stream()
                .anyMatch(i -> i.getGroupeCours().equals(groupe));
        if (aDesInscriptions) {
            return erreur400("Le groupe-cours " + id
                    + " ne peut pas etre supprime car il a des inscriptions");
        }
        bd.getGroupesCours().supprimer(id);
        return Response.noContent().build();
    }

    /**
     * Cree la representation JSON d'un groupe-cours avec son nombre d'inscrits.
     *
     * @param groupe groupe-cours du domaine
     * @return representation JSON
     */
    private GroupeCoursDto versDto(GroupeCours groupe) {
        return new GroupeCoursDto(groupe, compterInscrits(groupe));
    }

    /**
     * Compte les inscriptions actives d'un groupe-cours.
     *
     * @param groupe groupe-cours
     * @return nombre d'inscriptions actives
     */
    private int compterInscrits(GroupeCours groupe) {
        return (int) bd.getInscriptionService().getInscriptions(groupe).stream()
                .filter(Inscription::estActive)
                .count();
    }

    /**
     * Calcule l'identifiant SIGLE-SESSION-LOCAL a partir de la representation.
     *
     * @param dto representation validee du groupe-cours
     * @return identifiant du groupe-cours
     */
    private String identifiantDe(GroupeCoursDto dto) {
        return dto.getSigle() + "-" + dto.getCodeSession() + "-" + dto.getLocal().strip();
    }

    /**
     * Verifie que les champs obligatoires du groupe-cours sont renseignes et valides.
     *
     * @param dto donnees a verifier
     * @return message d'erreur, ou null si les donnees sont valides
     */
    private String validerGroupeCours(GroupeCoursDto dto) {
        if (dto == null) {
            return "Les donnees du groupe-cours sont obligatoires";
        }
        if (dto.getSigle() == null || dto.getSigle().isBlank()) {
            return "Le sigle du cours est obligatoire";
        }
        if (dto.getCodeSession() == null) {
            return "Le code de la session est obligatoire";
        }
        if (dto.getLocal() == null || dto.getLocal().isBlank()) {
            return "Le local du groupe-cours est obligatoire";
        }
        if (dto.getCodeEnseignant() == null || dto.getCodeEnseignant().isBlank()) {
            return "Le code de l'enseignant est obligatoire";
        }
        if (dto.getMaxInscriptions() != null && dto.getMaxInscriptions() <= 0) {
            return "Le nombre maximal d'inscriptions doit etre plus grand que 0";
        }
        return null;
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

    /**
     * Construit une reponse d'erreur de ressource introuvable au format JSON.
     *
     * @param message description de l'erreur
     * @return reponse HTTP 404
     */
    private Response erreur404(String message) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErreurDto(404, message))
                .build();
    }
}
