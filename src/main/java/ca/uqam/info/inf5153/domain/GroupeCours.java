package ca.uqam.info.inf5153.domain;

import java.util.Objects;

/**
 * Groupe-cours : un cours donne par un enseignant, dans un local, durant une session.
 */
public class GroupeCours {
    private final Cours cours;
    private Enseignant enseignant;
    private final Session session;
    private int maxInscriptions;
    private final String local;

    /**
     * Cree un groupe-cours.
     *
     * @param cours cours enseigne
     * @param enseignant enseignant responsable
     * @param session session durant laquelle le groupe est offert
     * @param maxInscriptions nombre maximal d'inscriptions
     * @param local local du groupe
     */
    public GroupeCours(Cours cours, Enseignant enseignant, Session session, int maxInscriptions,
                       String local) {
        if (maxInscriptions <= 0) {
            throw new IllegalArgumentException("maxInscriptions doit etre positif");
        }
        this.cours = Objects.requireNonNull(cours, "cours");
        this.enseignant = Objects.requireNonNull(enseignant, "enseignant");
        this.session = Objects.requireNonNull(session, "session");
        this.local = Objects.requireNonNull(local, "local");
        this.maxInscriptions = maxInscriptions;
    }

    /**
     * Retourne le cours enseigne.
     *
     * @return cours
     */
    public Cours getCours() {
        return cours;
    }

    /**
     * Retourne l'enseignant du groupe.
     *
     * @return enseignant
     */
    public Enseignant getEnseignant() {
        return enseignant;
    }

    /**
     * Retourne la session du groupe.
     *
     * @return session
     */
    public Session getSession() {
        return session;
    }

    /**
     * Retourne le nombre maximal d'inscriptions.
     *
     * @return maxInscriptions
     */
    public int getMaxInscriptions() {
        return maxInscriptions;
    }

    /**
     * Retourne le local du groupe.
     *
     * @return local
     */
    public String getLocal() {
        return local;
    }

    /**
     * Retourne la cle naturelle du groupe : sigle, session et local.
     *
     * @return par exemple "INF5153-20263-PK-1140"
     */
    public String getIdentifiant() {
        return cours.getSigle() + "-" + session.getCodeSession() + "-" + local;
    }

    /**
     * Met a jour l'enseignant et la capacite du groupe. Le cours, la session et le local
     * forment l'identifiant du groupe et ne changent donc pas.
     *
     * @param nouvelEnseignant nouvel enseignant responsable
     * @param nouveauMax nouveau nombre maximal d'inscriptions
     * @throws NullPointerException si l'enseignant est null
     * @throws IllegalArgumentException si la capacite n'est pas positive
     */
    public void mettreAJour(Enseignant nouvelEnseignant, int nouveauMax) {
        Objects.requireNonNull(nouvelEnseignant, "enseignant");
        if (nouveauMax <= 0) {
            throw new IllegalArgumentException("maxInscriptions doit etre positif");
        }
        this.enseignant = nouvelEnseignant;
        this.maxInscriptions = nouveauMax;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GroupeCours other)) {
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
        return "GroupeCours{" + getIdentifiant() + ", enseignant=" + enseignant.getCodeEnseignant()
                + ", maxInscriptions=" + maxInscriptions + "}";
    }
}
