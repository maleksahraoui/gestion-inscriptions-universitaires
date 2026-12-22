package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Cours;

/**
 * Classe qui represente un cours sous format JSON.
 *
 * <p>Le cours du domaine n'a ni constructeur vide ni setters : ce DTO sert
 * d'intermediaire entre le JSON et l'objet {@link Cours}.</p>
 */
public class CoursDto {

    private String sigle;
    private String titre;
    private String description;
    private int nbCredits;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public CoursDto() {
    }

    /**
     * Cree la representation JSON d'un cours du domaine.
     *
     * @param cours cours du domaine
     */
    public CoursDto(Cours cours) {
        this.sigle = cours.getSigle();
        this.titre = cours.getTitre();
        this.description = cours.getDescription();
        this.nbCredits = cours.getNbCredits();
    }

    /**
     * Convertit ce DTO en cours du domaine.
     *
     * @return le cours du domaine
     * @throws IllegalArgumentException si le nombre de credits n'est pas positif
     */
    public Cours versCours() {
        return new Cours(sigle, titre, description, nbCredits);
    }

    /**
     * Retourne le sigle du cours.
     *
     * @return sigle
     */
    public String getSigle() {
        return sigle;
    }

    /**
     * Modifie le sigle du cours.
     *
     * @param sigle sigle du cours
     */
    public void setSigle(String sigle) {
        this.sigle = sigle;
    }

    /**
     * Retourne le titre du cours.
     *
     * @return titre
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Modifie le titre du cours.
     *
     * @param titre titre du cours
     */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /**
     * Retourne la description du cours.
     *
     * @return description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Modifie la description du cours.
     *
     * @param description description du cours
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Retourne le nombre de credits du cours.
     *
     * @return nbCredits
     */
    public int getNbCredits() {
        return nbCredits;
    }

    /**
     * Modifie le nombre de credits du cours.
     *
     * @param nbCredits nombre de credits
     */
    public void setNbCredits(int nbCredits) {
        this.nbCredits = nbCredits;
    }
}
