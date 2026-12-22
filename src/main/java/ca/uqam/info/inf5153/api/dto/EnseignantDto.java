package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Enseignant;

/**
 * Representation JSON d'un enseignant.
 *
 * <p>Ce DTO sert d'intermediaire entre Jackson et l'objet du domaine,
 * qui ne possede ni constructeur vide ni setters.</p>
 */
public class EnseignantDto {

    private String codeEnseignant;
    private String nom;
    private String prenom;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public EnseignantDto() {
    }

    /**
     * Cree la representation JSON d'un enseignant du domaine.
     *
     * @param enseignant enseignant du domaine
     */
    public EnseignantDto(Enseignant enseignant) {
        this.codeEnseignant = enseignant.getCodeEnseignant();
        this.nom = enseignant.getNom();
        this.prenom = enseignant.getPrenom();
    }

    /**
     * Convertit ce DTO en enseignant du domaine.
     *
     * @return enseignant du domaine
     */
    public Enseignant versEnseignant() {
        return new Enseignant(codeEnseignant, nom, prenom);
    }

    /**
     * Retourne le code de l'enseignant.
     *
     * @return codeEnseignant
     */
    public String getCodeEnseignant() {
        return codeEnseignant;
    }

    /**
     * Modifie le code de l'enseignant.
     *
     * @param codeEnseignant code de l'enseignant
     */
    public void setCodeEnseignant(String codeEnseignant) {
        this.codeEnseignant = codeEnseignant;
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
     * @param prenom prenom de l'enseignant
     */
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
}
