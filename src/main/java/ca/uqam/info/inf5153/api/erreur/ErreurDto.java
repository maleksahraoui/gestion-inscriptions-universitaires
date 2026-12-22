package ca.uqam.info.inf5153.api.erreur;

/**
 * Classe qui represente un message d'erreur retourne par l'API, sous format JSON.
 *
 * <p>Exemple : {@code {"statut": 404, "erreur": "Le cours INF0000 n'existe pas"}}</p>
 */
public class ErreurDto {

    private int statut;
    private String erreur;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public ErreurDto() {
    }

    /**
     * Constructeur pour creer un message d'erreur.
     *
     * @param statut code de statut HTTP (400, 404, ...)
     * @param erreur message d'erreur specifique a la ressource
     */
    public ErreurDto(int statut, String erreur) {
        this.statut = statut;
        this.erreur = erreur;
    }

    /**
     * Retourne le code de statut HTTP.
     *
     * @return statut
     */
    public int getStatut() {
        return statut;
    }

    /**
     * Modifie le code de statut HTTP.
     *
     * @param statut code de statut HTTP
     */
    public void setStatut(int statut) {
        this.statut = statut;
    }

    /**
     * Retourne le message d'erreur.
     *
     * @return erreur
     */
    public String getErreur() {
        return erreur;
    }

    /**
     * Modifie le message d'erreur.
     *
     * @param erreur message d'erreur
     */
    public void setErreur(String erreur) {
        this.erreur = erreur;
    }
}
