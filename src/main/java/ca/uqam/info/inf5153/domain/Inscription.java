package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Inscription d'un etudiant a un groupe-cours.
 *
 * <p>L'etat (abandon, note) ne change que par des methodes metier qui verifient
 * les invariants.</p>
 */
public class Inscription {
    private final Etudiant etudiant;
    private final GroupeCours groupeCours;
    private final LocalDate dateInscription;
    private InscriptionState etat = new InscriptionActiveState();
    private Double note;

    /**
     * Cree une inscription active, sans note.
     *
     * @param etudiant etudiant inscrit
     * @param groupeCours groupe-cours vise
     * @param dateInscription date de l'inscription
     */
    public Inscription(Etudiant etudiant, GroupeCours groupeCours, LocalDate dateInscription) {
        this.etudiant = Objects.requireNonNull(etudiant, "etudiant");
        this.groupeCours = Objects.requireNonNull(groupeCours, "groupeCours");
        this.dateInscription = Objects.requireNonNull(dateInscription, "dateInscription");
    }

    /**
     * Retourne l'etudiant inscrit.
     *
     * @return etudiant
     */
    public Etudiant getEtudiant() {
        return etudiant;
    }

    /**
     * Retourne le groupe-cours de l'inscription.
     *
     * @return groupeCours
     */
    public GroupeCours getGroupeCours() {
        return groupeCours;
    }

    /**
     * Retourne la date de l'inscription.
     *
     * @return dateInscription
     */
    public LocalDate getDateInscription() {
        return dateInscription;
    }

    /**
     * Retourne la date d'abandon, s'il y en a une.
     *
     * @return la date d'abandon, ou vide si l'inscription est active
     */
    public Optional<LocalDate> getDateAbandon() {
        return etat.getDateAbandon();
    }

    /**
     * Retourne la note, si elle a ete attribuee.
     *
     * @return la note, ou vide si aucune note
     */
    public Optional<Double> getNote() {
        return Optional.ofNullable(note);
    }

    /**
     * Abandonne l'inscription.
     *
     * @param date date de l'abandon
     * @throws IllegalStateException si l'inscription est deja abandonnee
     */
    public void abandonner(LocalDate date) {
        Objects.requireNonNull(date, "date");
        this.etat = etat.abandonner(dateInscription, date);
    }

    /**
     * Attribue une note a une inscription active.
     *
     * @param note note entre 0 et 100
     * @throws IllegalStateException si l'inscription est abandonnee
     */
    public void attribuerNote(double note) {
        etat.validerNote(note);
        this.note = note;
    }

    /**
     * Remplace la note et la date d'abandon apres validation de l'ensemble des donnees.
     *
     * <p>Une inscription abandonnee accepte seulement une representation identique.
     * Aucune modification n'est effectuee si une validation echoue.</p>
     *
     * @param nouvelleNote note entre 0 et 100, ou null pour retirer une note
     * @param dateAbandon date d'abandon, ou null pour une inscription active
     * @throws IllegalArgumentException si la note ou la date est invalide
     * @throws IllegalStateException si la requete modifie une inscription abandonnee
     */
    public void mettreAJour(Double nouvelleNote, LocalDate dateAbandon) {
        if (!estActive()) {
            if (!Objects.equals(note, nouvelleNote)
                    || !Objects.equals(getDateAbandon().orElse(null), dateAbandon)) {
                throw new IllegalStateException(
                        "Une inscription abandonnee ne peut pas etre modifiee");
            }
            return;
        }
        if (nouvelleNote != null) {
            if (!Double.isFinite(nouvelleNote)) {
                throw new IllegalArgumentException("La note doit etre entre 0 et 100");
            }
            etat.validerNote(nouvelleNote);
        }
        InscriptionState nouvelEtat = etat;
        if (dateAbandon != null) {
            nouvelEtat = etat.abandonner(dateInscription, dateAbandon);
        }
        this.note = nouvelleNote;
        this.etat = nouvelEtat;
    }

    /**
     * Indique si l'inscription est active.
     *
     * @return vrai si l'inscription n'a pas ete abandonnee
     */
    public boolean estActive() {
        return etat.estActive();
    }

    /**
     * Retourne la session de l'inscription.
     *
     * @return la session
     */
    public Session getSession() {
        return groupeCours.getSession();
    }

    /**
     * Retourne le nombre de credits du cours de l'inscription.
     *
     * @return le nombre de credits
     */
    public int getNbCredits() {
        return groupeCours.getCours().getNbCredits();
    }

    /**
     * Retourne la cle naturelle : un etudiant a au plus une inscription par groupe-cours.
     *
     * @return code permanent et identifiant du groupe, separes par "|"
     */
    public String getIdentifiant() {
        return etudiant.getCodePermanent() + "|" + groupeCours.getIdentifiant();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Inscription other)) {
            return false;
        }
        return getIdentifiant().equals(other.getIdentifiant());
    }

    @Override
    public int hashCode() {
        return getIdentifiant().hashCode();
    }

    @Override
    public String toString() {
        return "Inscription{" + getIdentifiant() + ", dateInscription=" + dateInscription
                + ", dateAbandon=" + getDateAbandon().orElse(null) + ", note=" + note + "}";
    }
}
