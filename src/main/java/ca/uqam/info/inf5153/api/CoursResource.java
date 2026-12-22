package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.CoursDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.Cours;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Ressource REST des cours : creer, retrouver, mettre a jour et supprimer des cours.
 */
@Path("/cours")
public class CoursResource {

    private final BaseDeDonnees bd;

    /**
     * Injection par constructeur.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public CoursResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Recuperer tous les cours, sous format JSON.
     *
     * @return la liste de tous les cours
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<CoursDto> getCours() {
        List<CoursDto> liste = new ArrayList<>();
        for (Cours cours : bd.getCours().lister()) {
            liste.add(new CoursDto(cours));
        }
        return liste;
    }

    /**
     * Recuperer un cours, identifie par son sigle, sous format JSON.
     *
     * @param sigle sigle du cours
     * @return 200 avec le cours, ou 404 si le cours n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{sigle}")
    public Response getCoursBySigle(@PathParam("sigle") String sigle) {
        Cours cours = bd.getCours().trouver(sigle).orElse(null);
        if (cours == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le cours " + sigle + " n'existe pas"))
                    .build();
        }
        return Response.ok(new CoursDto(cours)).build();
    }

    /**
     * Creer (ajouter) un nouveau cours.
     *
     * @param coursDto cours a creer
     * @return 201 avec le cours cree, ou 400 si les donnees sont invalides
     *     ou si le cours existe deja
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createCours(CoursDto coursDto) {
        String erreur = validerCours(coursDto);
        if (erreur != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, erreur))
                    .build();
        }
        if (bd.getCours().trouver(coursDto.getSigle()).isPresent()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, "Le cours " + coursDto.getSigle() + " existe deja"))
                    .build();
        }

        Cours created = coursDto.versCours();
        bd.getCours().ajouter(created);

        return Response.created(URI.create("/cours/" + created.getSigle()))
                .entity(new CoursDto(created))
                .build();
    }

    /**
     * Mettre a jour un cours (toutes les donnees).
     *
     * @param sigle sigle du cours a mettre a jour
     * @param coursDto nouvelles donnees du cours
     * @return 200 avec le cours mis a jour, 404 si le cours n'existe pas ou si le sigle
     *     ne correspond pas a celui de l'URI, ou 400 si les donnees sont invalides
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{sigle}")
    public Response updateCours(@PathParam("sigle") String sigle, CoursDto coursDto) {
        if (bd.getCours().trouver(sigle).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le cours " + sigle + " n'existe pas"))
                    .build();
        }
        if (coursDto != null && !sigle.equals(coursDto.getSigle())) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le sigle de la representation ("
                            + coursDto.getSigle() + ") ne correspond pas au sigle de l'URI (" + sigle + ")"))
                    .build();
        }
        String erreur = validerCours(coursDto);
        if (erreur != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErreurDto(400, erreur))
                    .build();
        }

        Cours updated = coursDto.versCours();
        bd.getCours().supprimer(sigle);
        bd.getCours().ajouter(updated);

        return Response.ok(new CoursDto(updated)).build();
    }

    /**
     * Supprimer un cours.
     *
     * @param sigle sigle du cours a supprimer
     * @return 204 si le cours est supprime, 404 s'il n'existe pas, ou 400 s'il est
     *     utilise par un groupe-cours
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{sigle}")
    public Response deleteCours(@PathParam("sigle") String sigle) {
        if (bd.getCours().trouver(sigle).isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErreurDto(404, "Le cours " + sigle + " n'existe pas"))
                    .build();
        }
        for (GroupeCours groupe : bd.getGroupesCours().lister()) {
            if (groupe.getCours().getSigle().equals(sigle)) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErreurDto(400, "Le cours " + sigle
                                + " ne peut pas etre supprime car il est utilise par un groupe-cours"))
                        .build();
            }
        }

        bd.getCours().supprimer(sigle);

        return Response.noContent().build();
    }

    /**
     * Verifier les donnees d'un cours.
     *
     * @param coursDto cours a verifier
     * @return le message d'erreur, ou null si les donnees sont valides
     */
    private String validerCours(CoursDto coursDto) {
        if (coursDto == null) {
            return "Les donnees du cours sont obligatoires";
        }
        if (coursDto.getSigle() == null || coursDto.getSigle().isEmpty()) {
            return "Le sigle du cours est obligatoire";
        }
        if (coursDto.getTitre() == null || coursDto.getTitre().isEmpty()) {
            return "Le titre du cours est obligatoire";
        }
        if (coursDto.getNbCredits() <= 0) {
            return "Le nombre de credits doit etre plus grand que 0";
        }
        return null;
    }
}
