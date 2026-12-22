package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Etudiant;

/**
 * Representation JSON d'un etudiant.
 *
 * <p>Le programme est represente par son code et le statut par le nom de la constante
 * de {@code StatutEtudiant} (QUEBEC, CANADA_HORS_QUEBEC ou INTERNATIONAL). Le statut est
 * garde en texte pour que l'API puisse retourner un message d'erreur precis quand il
 * est invalide.</p>
 */
public class EtudiantDto {

    private String codePermanent;
    private String nom;
    private String prenom;
    private Integer codeProgramme;
    private String statut;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public EtudiantDto() {
    }

    /**
     * Cree la representation JSON d'un etudiant du domaine.
     *
     * @param etudiant etudiant du domaine
     */
    public EtudiantDto(Etudiant etudiant) {
        this.codePermanent = etudiant.getCodePermanent();
        this.nom = etudiant.getNom();
        this.prenom = etudiant.getPrenom();
        this.codeProgramme = etudiant.getProgramme().getCode();
        this.statut = etudiant.getStatut().name();
    }

    /**
     * Retourne le code permanent.
     *
     * @return codePermanent
     */
    public String getCodePermanent() {
        return codePermanent;
    }

    /**
     * Modifie le code permanent.
     *
     * @param codePermanent code permanent de l'etudiant
     */
    public void setCodePermanent(String codePermanent) {
        this.codePermanent = codePermanent;
    }

    /**
     * Retourne le nom de famille.
     *
     * @return nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Modifie le nom de famille.
     *
     * @param nom nom de famille
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * Retourne le prenom.
     *
     * @return prenom
     */
    public String getPrenom() {
        return prenom;
    }

    /**
     * Modifie le prenom.
     *
     * @param prenom prenom de l'etudiant
     */
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    /**
     * Retourne le code du programme de l'etudiant.
     *
     * @return codeProgramme
     */
    public Integer getCodeProgramme() {
        return codeProgramme;
    }

    /**
     * Modifie le code du programme de l'etudiant.
     *
     * @param codeProgramme code du programme
     */
    public void setCodeProgramme(Integer codeProgramme) {
        this.codeProgramme = codeProgramme;
    }

    /**
     * Retourne le statut de l'etudiant.
     *
     * @return statut
     */
    public String getStatut() {
        return statut;
    }

    /**
     * Modifie le statut de l'etudiant.
     *
     * @param statut QUEBEC, CANADA_HORS_QUEBEC ou INTERNATIONAL
     */
    public void setStatut(String statut) {
        this.statut = statut;
    }
}
