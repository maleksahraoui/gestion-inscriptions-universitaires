package ca.uqam.info.inf5153.domain;

/**
 * Annee universitaire : automne de l'annee N, puis hiver et ete de N+1.
 *
 * <p>Objet-valeur immuable.</p>
 */
public final class AnneeUniversitaire {
    private final int anneeDebut;

    private AnneeUniversitaire(int anneeDebut) {
        this.anneeDebut = anneeDebut;
    }

    /**
     * Cree l'annee universitaire qui commence a l'automne d'une annee civile.
     *
     * @param anneeDebut annee civile de la session d'automne (ex. 2025 pour 2025-2026)
     * @return l'annee universitaire correspondante
     */
    public static AnneeUniversitaire depuisAnneeDebut(int anneeDebut) {
        return new AnneeUniversitaire(anneeDebut);
    }

    /**
     * Determine l'annee universitaire d'une session.
     *
     * @param s session
     * @return l'annee universitaire qui contient la session
     */
    public static AnneeUniversitaire de(Session s) {
        int annee = s.getAnnee();
        return s.getType() == TypeSession.AUTOMNE
                ? new AnneeUniversitaire(annee)
                : new AnneeUniversitaire(annee - 1);
    }

    /**
     * Retourne l'annee civile du debut de l'annee universitaire.
     *
     * @return l'annee de la session d'automne
     */
    public int getAnneeDebut() {
        return anneeDebut;
    }

    /**
     * Retourne l'annee universitaire sous la forme AAAA-AAAA.
     *
     * @return par exemple "2026-2027"
     */
    @Override
    public String toString() {
        return anneeDebut + "-" + (anneeDebut + 1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AnneeUniversitaire other)) {
            return false;
        }
        return anneeDebut == other.anneeDebut;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(anneeDebut);
    }
}
