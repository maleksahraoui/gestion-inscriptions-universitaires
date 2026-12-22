package ca.uqam.info.inf5153.domain;

import java.util.Objects;

/**
 * Enseignant, identifie par son code.
 */
public class Enseignant {
    private final String codeEnseignant;
    private String nom;
    private String prenom;

    /**
     * Cree un enseignant.
     *
     * @param codeEnseignant code de l'enseignant
     * @param nom nom de famille
     * @param prenom prenom
     */
    public Enseignant(String codeEnseignant, String nom, String prenom) {
        this.codeEnseignant = Objects.requireNonNull(codeEnseignant, "codeEnseignant");
        this.nom = Objects.requireNonNull(nom, "nom");
        this.prenom = Objects.requireNonNull(prenom, "prenom");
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
     * Retourne le nom de famille.
     *
     * @return nom
     */
    public String getNom() {
        return nom;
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
     * Met a jour le nom et le prenom en conservant le code et les references existantes.
     *
     * @param nom nouveau nom de famille
     * @param prenom nouveau prenom
     * @throws NullPointerException si le nom ou le prenom est null
     * @throws IllegalArgumentException si le nom ou le prenom est vide
     */
    public void mettreAJour(String nom, String prenom) {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(prenom, "prenom");
        if (nom.isBlank() || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom sont obligatoires");
        }
        this.nom = nom;
        this.prenom = prenom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Enseignant other)) {
            return false;
        }
        return codeEnseignant.equals(other.codeEnseignant);
    }

    @Override
    public int hashCode() {
        return codeEnseignant.hashCode();
    }

    @Override
    public String toString() {
        return "Enseignant{codeEnseignant='" + codeEnseignant + "', nom='" + nom + "', prenom='"
                + prenom + "'}";
    }
}
