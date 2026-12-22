package ca.uqam.info.inf5153.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Session universitaire.
 *
 * <p>Le code suit le format AAAAS (ex. 20263 = automne 2026), ou S vaut 1 (hiver),
 * 2 (ete) ou 3 (automne).</p>
 */
public class Session {
    private final int codeSession;
    private final LocalDate dateDebut;
    private final LocalDate dateFin;

    /**
     * Cree une session.
     *
     * @param codeSession code AAAAS de la session
     * @param dateDebut premier jour de la session
     * @param dateFin dernier jour de la session
     */
    public Session(int codeSession, LocalDate dateDebut, LocalDate dateFin) {
        TypeSession.depuisChiffre(codeSession % 10);
        Objects.requireNonNull(dateDebut, "dateDebut");
        Objects.requireNonNull(dateFin, "dateFin");
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin precede la date de debut");
        }
        this.codeSession = codeSession;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    /**
     * Retourne le code de la session.
     *
     * @return codeSession
     */
    public int getCodeSession() {
        return codeSession;
    }

    /**
     * Retourne la date de debut.
     *
     * @return dateDebut
     */
    public LocalDate getDateDebut() {
        return dateDebut;
    }

    /**
     * Retourne la date de fin.
     *
     * @return dateFin
     */
    public LocalDate getDateFin() {
        return dateFin;
    }

    /**
     * Retourne l'annee civile de la session.
     *
     * @return l'annee AAAA du code de session
     */
    public int getAnnee() {
        return codeSession / 10;
    }

    /**
     * Retourne le type de la session.
     *
     * @return hiver, ete ou automne
     */
    public TypeSession getType() {
        return TypeSession.depuisChiffre(codeSession % 10);
    }

    /**
     * Indique si une date tombe dans la session.
     *
     * @param date date a verifier
     * @return vrai si la date est entre le debut et la fin de la session
     */
    public boolean contient(LocalDate date) {
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }

    /**
     * Retourne l'annee universitaire de la session.
     *
     * @return l'annee universitaire a laquelle appartient la session
     */
    public AnneeUniversitaire getAnneeUniversitaire() {
        return AnneeUniversitaire.de(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Session other)) {
            return false;
        }
        return codeSession == other.codeSession;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(codeSession);
    }

    @Override
    public String toString() {
        return "Session{codeSession=" + codeSession + ", dateDebut=" + dateDebut + ", dateFin="
                + dateFin + "}";
    }
}
