package ca.uqam.info.inf5153.domain;

import java.util.Objects;

/**
 * Cours, identifie par son sigle.
 */
public class Cours {
    private final String sigle;
    private final String titre;
    private final String description;
    private final int nbCredits;

    /**
     * Cree un cours.
     *
     * @param sigle sigle du cours
     * @param titre titre du cours
     * @param description description du cours
     * @param nbCredits nombre de credits
     */
    public Cours(String sigle, String titre, String description, int nbCredits) {
        if (nbCredits <= 0) {
            throw new IllegalArgumentException("Le nombre de credits doit etre positif");
        }
        this.sigle = Objects.requireNonNull(sigle, "sigle");
        this.titre = Objects.requireNonNull(titre, "titre");
        this.description = description == null ? "" : description;
        this.nbCredits = nbCredits;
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
     * Retourne le titre du cours.
     *
     * @return titre
     */
    public String getTitre() {
        return titre;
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
     * Retourne le nombre de credits du cours.
     *
     * @return nbCredits
     */
    public int getNbCredits() {
        return nbCredits;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cours other)) {
            return false;
        }
        return sigle.equals(other.sigle);
    }

    @Override
    public int hashCode() {
        return sigle.hashCode();
    }

    @Override
    public String toString() {
        return "Cours{sigle='" + sigle + "', titre='" + titre + "', nbCredits=" + nbCredits + "}";
    }
}
