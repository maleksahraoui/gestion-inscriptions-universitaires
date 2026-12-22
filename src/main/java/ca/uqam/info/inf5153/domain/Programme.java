package ca.uqam.info.inf5153.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Programme universitaire, identifie par son code.
 *
 * <p> le programme connait les cours qu'il offre.</p>
 */
public class Programme {
    private final int code;
    private final String nom;
    private final List<Cours> cours = new ArrayList<>();

    /**
     * Cree un programme sans cours.
     *
     * @param code code du programme
     * @param nom nom du programme
     */
    public Programme(int code, String nom) {
        if (code <= 0) {
            throw new IllegalArgumentException("Le code de programme doit etre positif");
        }
        this.code = code;
        this.nom = Objects.requireNonNull(nom, "nom");
    }

    /**
     * Retourne le code du programme.
     *
     * @return code
     */
    public int getCode() {
        return code;
    }

    /**
     * Retourne le nom du programme.
     *
     * @return nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Ajoute un cours a l'offre du programme (sans doublon).
     *
     * @param c cours a ajouter
     */
    public void ajouterCours(Cours c) {
        Objects.requireNonNull(c, "cours");
        if (!cours.contains(c)) {
            cours.add(c);
        }
    }

    /**
     * Indique si le programme offre le cours.
     *
     * @param c cours recherche
     * @return vrai si le cours fait partie du programme
     */
    public boolean offreCours(Cours c) {
        return cours.contains(c);
    }

    /**
     * Retourne les cours du programme.
     *
     * @return une vue non modifiable des cours offerts
     */
    public List<Cours> getCours() {
        return Collections.unmodifiableList(cours);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Programme other)) {
            return false;
        }
        return code == other.code;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(code);
    }

    @Override
    public String toString() {
        return "Programme{code=" + code + ", nom='" + nom + "'}";
    }
}
