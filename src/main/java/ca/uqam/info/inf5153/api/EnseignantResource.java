package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.EnseignantDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.Enseignant;
import ca.uqam.info.inf5153.domain.GroupeCours;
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
 * Ressource REST des enseignants : consultation, creation, modification et suppression.
 */
@Path("/enseignants")
public class EnseignantResource {

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public EnseignantResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Retourne tous les enseignants sous format JSON.
     *
     * @return liste des enseignants, vide si aucun enseignant n'existe
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<EnseignantDto> getEnseignants() {
        List<EnseignantDto> liste = new ArrayList<>();
        for (Enseignant enseignant : bd.getEnseignants().lister()) {
            liste.add(new EnseignantDto(enseignant));
        }
        return liste;
    }

    /**
     * Retourne un enseignant identifie par son code.
     *
     * @param code code de l'enseignant
     * @return 200 avec l'enseignant, ou 404 si l'enseignant n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response getEnseignantByCode(@PathParam("code") String code) {
        Enseignant enseignant = bd.getEnseignants().trouver(code).orElse(null);
        if (enseignant == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'enseignant " + code + " n'existe pas"))
                    .build();
        }
        return Response.ok(new EnseignantDto(enseignant)).build();
    }

    /**
     * Cree un enseignant apres validation des donnees et de l'unicite du code.
     *
     * @param enseignantDto donnees de l'enseignant a creer
     * @param uriInfo informations sur l'URI de la requete
     * @return 201 avec l'enseignant cree, ou 400 si les donnees sont invalides
     *     ou si le code existe deja
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createEnseignant(EnseignantDto enseignantDto, @Context UriInfo uriInfo) {
        String erreur = validerEnseignant(enseignantDto);
        if (erreur != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, erreur))
                    .build();
        }
        String code = enseignantDto.getCodeEnseignant();
        if (bd.getEnseignants().trouver(code).isPresent()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, "L'enseignant " + code + " existe deja"))
                    .build();
        }

        URI location = uriInfo.getAbsolutePathBuilder()
                .path("{code}").resolveTemplate("code", code).build();
        Enseignant enseignant = enseignantDto.versEnseignant();
        bd.getEnseignants().ajouter(enseignant);

        return Response.created(location)
                .entity(new EnseignantDto(enseignant))
                .build();
    }

    /**
     * Met a jour le nom et le prenom d'un enseignant existant.
     *
     * @param code code de l'enseignant a modifier
     * @param enseignantDto nouvelles donnees de l'enseignant
     * @return 200 avec l'enseignant modifie, 404 si l'enseignant est absent ou si les
     *     codes different, ou 400 si les donnees sont invalides
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response updateEnseignant(@PathParam("code") String code,
                                     EnseignantDto enseignantDto) {
        Enseignant enseignant = bd.getEnseignants().trouver(code).orElse(null);
        if (enseignant == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'enseignant " + code + " n'existe pas"))
                    .build();
        }
        if (enseignantDto != null && !code.equals(enseignantDto.getCodeEnseignant())) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le code de la representation ("
                            + enseignantDto.getCodeEnseignant()
                            + ") ne correspond pas au code de l'URI (" + code + ")"))
                    .build();
        }
        String erreur = validerEnseignant(enseignantDto);
        if (erreur != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, erreur))
                    .build();
        }

        enseignant.mettreAJour(enseignantDto.getNom(), enseignantDto.getPrenom());
        return Response.ok(new EnseignantDto(enseignant)).build();
    }

    /**
     * Supprime un enseignant s'il n'est utilise par aucun groupe-cours.
     *
     * @param code code de l'enseignant a supprimer
     * @return 204 sans contenu si la suppression reussit, 404 si l'enseignant est absent,
     *     ou 400 s'il est utilise par un groupe-cours
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{code}")
    public Response deleteEnseignant(@PathParam("code") String code) {
        if (bd.getEnseignants().trouver(code).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "L'enseignant " + code + " n'existe pas"))
                    .build();
        }
        for (GroupeCours groupe : bd.getGroupesCours().lister()) {
            if (groupe.getEnseignant().getCodeEnseignant().equals(code)) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErreurDto(400, "L'enseignant " + code
                                + " ne peut pas etre supprime car il est utilise"
                                + " par un groupe-cours"))
                        .build();
            }
        }

        bd.getEnseignants().supprimer(code);
        return Response.noContent().build();
    }

    /**
     * Verifie que les champs obligatoires de l'enseignant sont renseignes.
     *
     * @param enseignantDto donnees a verifier
     * @return message d'erreur, ou null si les donnees sont valides
     */
    private String validerEnseignant(EnseignantDto enseignantDto) {
        if (enseignantDto == null) {
            return "Les donnees de l'enseignant sont obligatoires";
        }
        if (enseignantDto.getCodeEnseignant() == null
                || enseignantDto.getCodeEnseignant().isBlank()) {
            return "Le code de l'enseignant est obligatoire";
        }
        if (enseignantDto.getNom() == null || enseignantDto.getNom().isBlank()) {
            return "Le nom de l'enseignant est obligatoire";
        }
        if (enseignantDto.getPrenom() == null || enseignantDto.getPrenom().isBlank()) {
            return "Le prenom de l'enseignant est obligatoire";
        }
        return null;
    }
}
