package ca.uqam.info.inf5153.api;

import ca.uqam.info.inf5153.api.dto.EtudiantDto;
import ca.uqam.info.inf5153.api.dto.EtudiantInscritDto;
import ca.uqam.info.inf5153.api.erreur.ErreurDto;
import ca.uqam.info.inf5153.domain.Cours;
import ca.uqam.info.inf5153.domain.Etudiant;
import ca.uqam.info.inf5153.domain.Inscription;
import ca.uqam.info.inf5153.domain.Programme;
import ca.uqam.info.inf5153.domain.Session;
import ca.uqam.info.inf5153.domain.StatutEtudiant;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Ressource REST des etudiants : consultation, creation, modification et suppression,
 * ainsi que la liste des etudiants inscrits a un cours durant la session en cours.
 */
@Path("/etudiants")
public class EtudiantResource {

    /** Format du code permanent : quatre lettres majuscules suivies de huit chiffres. */
    private static final String FORMAT_CODE_PERMANENT = "[A-Z]{4}[0-9]{8}";

    private final BaseDeDonnees bd;

    /**
     * Injecte la base de donnees partagee par les ressources de l'API.
     *
     * @param bd base de donnees en memoire
     */
    @Inject
    public EtudiantResource(BaseDeDonnees bd) {
        this.bd = bd;
    }

    /**
     * Retourne tous les etudiants sous format JSON.
     *
     * @return liste des etudiants, vide si aucun etudiant n'existe
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<EtudiantDto> getEtudiants() {
        List<EtudiantDto> liste = new ArrayList<>();
        for (Etudiant etudiant : bd.getEtudiants().lister()) {
            liste.add(new EtudiantDto(etudiant));
        }
        return liste;
    }

    /**
     * Retourne les etudiants inscrits aux groupes-cours d'un cours durant la session en
     * cours. Seules les inscriptions actives sont retenues : un etudiant qui a abandonne
     * n'est plus inscrit. La liste est triee par groupe, puis par nom et prenom.
     *
     * @param sigle sigle du cours, fourni par le parametre cours
     * @return 200 avec la liste (vide si aucun groupe ou aucun inscrit), 400 si le parametre
     *     est absent, ou 404 si le cours n'existe pas ou s'il n'y a aucune session en cours
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("inscrits")
    public Response getEtudiantsInscrits(@QueryParam("cours") String sigle) {
        if (sigle == null || sigle.isBlank()) {
            return erreur400("Le parametre cours est obligatoire");
        }
        Cours cours = bd.getCours().trouver(sigle).orElse(null);
        if (cours == null) {
            return erreur404("Le cours " + sigle + " n'existe pas");
        }
        Session courante;
        try {
            courante = bd.getSessionService().getSessionCourante();
        } catch (IllegalStateException exception) {
            return erreur404(exception.getMessage());
        }

        Comparator<Inscription> ordre = Comparator
                .comparing((Inscription i) -> i.getGroupeCours().getIdentifiant())
                .thenComparing(i -> i.getEtudiant().getNom())
                .thenComparing(i -> i.getEtudiant().getPrenom());
        List<EtudiantInscritDto> resultat = bd.getInscriptions().lister().stream()
                .filter(Inscription::estActive)
                .filter(i -> i.getGroupeCours().getCours().equals(cours))
                .filter(i -> i.getGroupeCours().getSession().equals(courante))
                .sorted(ordre)
                .map(EtudiantInscritDto::new)
                .toList();
        return Response.ok(resultat).build();
    }

    /**
     * Retourne un etudiant identifie par son code permanent.
     *
     * @param codePermanent code permanent de l'etudiant
     * @return 200 avec l'etudiant, ou 404 si l'etudiant n'existe pas
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}")
    public Response getEtudiant(@PathParam("codePermanent") String codePermanent) {
        Etudiant etudiant = bd.getEtudiants().trouver(codePermanent).orElse(null);
        if (etudiant == null) {
            return erreur404("L'etudiant " + codePermanent + " n'existe pas");
        }
        return Response.ok(new EtudiantDto(etudiant)).build();
    }

    /**
     * Cree un etudiant apres validation des donnees, de l'existence du programme et de
     * l'unicite du code permanent.
     *
     * @param dto donnees de l'etudiant a creer
     * @param uriInfo informations sur l'URI de la requete
     * @return 201 avec l'etudiant cree, ou 400 si les donnees sont invalides, si le
     *     programme n'existe pas ou si le code permanent existe deja
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createEtudiant(EtudiantDto dto, @Context UriInfo uriInfo) {
        String erreur = validerEtudiant(dto);
        if (erreur != null) {
            return erreur400(erreur);
        }
        String code = dto.getCodePermanent();
        if (!code.matches(FORMAT_CODE_PERMANENT)) {
            return erreur400("Le code permanent doit avoir quatre lettres majuscules"
                    + " suivies de huit chiffres (ex. TREA01019901)");
        }
        if (bd.getEtudiants().trouver(code).isPresent()) {
            return erreur400("L'etudiant " + code + " existe deja");
        }
        Programme programme = bd.getProgrammes().trouver(dto.getCodeProgramme()).orElse(null);
        if (programme == null) {
            return erreur400("Le programme " + dto.getCodeProgramme() + " n'existe pas");
        }

        Etudiant etudiant = new Etudiant(code, dto.getNom(), dto.getPrenom(), programme,
                StatutEtudiant.valueOf(dto.getStatut()));
        bd.getEtudiants().ajouter(etudiant);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path("{codePermanent}").resolveTemplate("codePermanent", code).build();
        return Response.created(location).entity(new EtudiantDto(etudiant)).build();
    }

    /**
     * Met a jour le nom, le prenom, le statut et le programme d'un etudiant existant.
     * Le programme ne peut pas etre change si l'etudiant a deja des inscriptions, car
     * celles-ci ont ete validees selon les cours de son programme.
     *
     * @param codePermanent code permanent de l'etudiant a modifier
     * @param dto nouvelles donnees de l'etudiant
     * @return 200 avec l'etudiant modifie, 404 si l'etudiant est absent ou si les codes
     *     different, ou 400 si les donnees sont invalides
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}")
    public Response updateEtudiant(@PathParam("codePermanent") String codePermanent,
                                   EtudiantDto dto) {
        Etudiant etudiant = bd.getEtudiants().trouver(codePermanent).orElse(null);
        if (etudiant == null) {
            return erreur404("L'etudiant " + codePermanent + " n'existe pas");
        }
        if (dto != null && !codePermanent.equals(dto.getCodePermanent())) {
            return erreur404("Le code permanent de la representation ("
                    + dto.getCodePermanent() + ") ne correspond pas au code permanent de l'URI ("
                    + codePermanent + ")");
        }
        String erreur = validerEtudiant(dto);
        if (erreur != null) {
            return erreur400(erreur);
        }
        Programme programme = bd.getProgrammes().trouver(dto.getCodeProgramme()).orElse(null);
        if (programme == null) {
            return erreur400("Le programme " + dto.getCodeProgramme() + " n'existe pas");
        }
        if (!programme.equals(etudiant.getProgramme()) && aDesInscriptions(etudiant)) {
            return erreur400("Le programme de l'etudiant " + codePermanent
                    + " ne peut pas etre modifie car il a deja des inscriptions");
        }

        etudiant.mettreAJour(dto.getNom(), dto.getPrenom(), programme,
                StatutEtudiant.valueOf(dto.getStatut()));
        return Response.ok(new EtudiantDto(etudiant)).build();
    }

    /**
     * Supprime un etudiant s'il n'a aucune inscription.
     *
     * @param codePermanent code permanent de l'etudiant a supprimer
     * @return 204 sans contenu si la suppression reussit, 404 si l'etudiant est absent,
     *     ou 400 s'il a des inscriptions
     */
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{codePermanent}")
    public Response deleteEtudiant(@PathParam("codePermanent") String codePermanent) {
        Etudiant etudiant = bd.getEtudiants().trouver(codePermanent).orElse(null);
        if (etudiant == null) {
            return erreur404("L'etudiant " + codePermanent + " n'existe pas");
        }
        if (aDesInscriptions(etudiant)) {
            return erreur400("L'etudiant " + codePermanent
                    + " ne peut pas etre supprime car il a des inscriptions");
        }
        bd.getEtudiants().supprimer(codePermanent);
        return Response.noContent().build();
    }

    /**
     * Indique si l'etudiant a au moins une inscription, active ou abandonnee.
     *
     * @param etudiant etudiant a verifier
     * @return vrai si une inscription de l'etudiant existe
     */
    private boolean aDesInscriptions(Etudiant etudiant) {
        return bd.getInscriptions().lister().stream()
                .anyMatch(i -> i.getEtudiant().equals(etudiant));
    }

    /**
     * Verifie que les champs obligatoires de l'etudiant sont renseignes et valides.
     *
     * @param dto donnees a verifier
     * @return message d'erreur, ou null si les donnees sont valides
     */
    private String validerEtudiant(EtudiantDto dto) {
        if (dto == null) {
            return "Les donnees de l'etudiant sont obligatoires";
        }
        if (dto.getCodePermanent() == null || dto.getCodePermanent().isBlank()) {
            return "Le code permanent de l'etudiant est obligatoire";
        }
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            return "Le nom de l'etudiant est obligatoire";
        }
        if (dto.getPrenom() == null || dto.getPrenom().isBlank()) {
            return "Le prenom de l'etudiant est obligatoire";
        }
        if (dto.getCodeProgramme() == null) {
            return "Le code du programme de l'etudiant est obligatoire";
        }
        if (dto.getStatut() == null || !statutValide(dto.getStatut())) {
            return "Le statut de l'etudiant doit etre QUEBEC, CANADA_HORS_QUEBEC"
                    + " ou INTERNATIONAL";
        }
        return null;
    }

    /**
     * Indique si le texte correspond a une constante de {@link StatutEtudiant}.
     *
     * @param statut texte a verifier
     * @return vrai si le statut existe
     */
    private boolean statutValide(String statut) {
        for (StatutEtudiant valeur : StatutEtudiant.values()) {
            if (valeur.name().equals(statut)) {
                return true;
            }
        }
        return false;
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
