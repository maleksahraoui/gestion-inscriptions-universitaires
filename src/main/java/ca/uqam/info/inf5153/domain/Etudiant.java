package ca.uqam.info.inf5153.domain;

import java.util.Objects;

/**
 * Etudiant admis dans un programme, identifie par son code permanent.
 */
public class Etudiant {
    private final String codePermanent;
    private String nom;
    private String prenom;
    private Programme programme;
    private StatutEtudiant statut;

    /**
     * Cree un etudiant.
     *
     * @param codePermanent code permanent
     * @param nom nom de famille
     * @param prenom prenom
     * @param programme programme auquel l'etudiant est admis
     * @param statut statut de residence et de citoyennete
     */
    public Etudiant(String codePermanent, String nom, String prenom, Programme programme,
                    StatutEtudiant statut) {
        this.codePermanent = Objects.requireNonNull(codePermanent, "codePermanent");
        this.nom = Objects.requireNonNull(nom, "nom");
        this.prenom = Objects.requireNonNull(prenom, "prenom");
        this.programme = Objects.requireNonNull(programme, "programme");
        this.statut = Objects.requireNonNull(statut, "statut");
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
     * Retourne le programme de l'etudiant.
     *
     * @return programme
     */
    public Programme getProgramme() {
        return programme;
    }

    /**
     * Retourne le statut de l'etudiant.
     *
     * @return statut
     */
    public StatutEtudiant getStatut() {
        return statut;
    }

    /**
     * Met a jour les donnees de l'etudiant en conservant son code permanent et les
     * references existantes (les inscriptions pointent vers le meme objet).
     *
     * @param nom nouveau nom de famille
     * @param prenom nouveau prenom
     * @param programme nouveau programme
     * @param statut nouveau statut
     * @throws NullPointerException si un parametre est null
     * @throws IllegalArgumentException si le nom ou le prenom est vide
     */
    public void mettreAJour(String nom, String prenom, Programme programme,
                            StatutEtudiant statut) {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(prenom, "prenom");
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(statut, "statut");
        if (nom.isBlank() || prenom.isBlank()) {
            throw new IllegalArgumentException("Le nom et le prenom sont obligatoires");
        }
        this.nom = nom;
        this.prenom = prenom;
        this.programme = programme;
        this.statut = statut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Etudiant other)) {
            return false;
        }
        return codePermanent.equals(other.codePermanent);
    }

    @Override
    public int hashCode() {
        return codePermanent.hashCode();
    }

    @Override
    public String toString() {
        return "Etudiant{codePermanent='" + codePermanent + "', nom='" + nom + "', prenom='"
                + prenom + "', programme=" + programme.getCode() + ", statut=" + statut + "}";
    }
}
