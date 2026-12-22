package ca.uqam.info.inf5153.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Patron Builder : construit un {@link GroupeCours} etape par etape.
 *
 * <p>Le constructeur de {@code GroupeCours} demande cinq parametres, dont plusieurs se
 * ressemblent. Le builder nomme chaque etape, donne une capacite par defaut et verifie
 * que le groupe est complet avant de le creer.</p>
 *
 * <pre>
 * GroupeCours groupe = new GroupeCoursBuilder()
 *         .cours(inf5153)
 *         .enseignant(bergeron)
 *         .session(FabriqueSession.depuisCode(20263))
 *         .local("PK-1140")
 *         .construire();
 * </pre>
 */
public class GroupeCoursBuilder {
    /** Capacite utilisee si {@link #maxInscriptions(int)} n'est pas appele. */
    public static final int CAPACITE_PAR_DEFAUT = 30;

    private Cours cours;
    private Enseignant enseignant;
    private Session session;
    private int maxInscriptions = CAPACITE_PAR_DEFAUT;
    private String local;

    /**
     * Cree un builder vide.
     */
    public GroupeCoursBuilder() {
        // Les etapes sont appelees ensuite, dans n'importe quel ordre.
    }

    /**
     * Indique le cours enseigne.
     *
     * @param c cours du groupe
     * @return ce builder, pour enchainer les etapes
     */
    public GroupeCoursBuilder cours(Cours c) {
        this.cours = Objects.requireNonNull(c, "cours");
        return this;
    }

    /**
     * Indique l'enseignant responsable.
     *
     * @param e enseignant du groupe
     * @return ce builder, pour enchainer les etapes
     */
    public GroupeCoursBuilder enseignant(Enseignant e) {
        this.enseignant = Objects.requireNonNull(e, "enseignant");
        return this;
    }

    /**
     * Indique la session durant laquelle le groupe est offert.
     *
     * @param s session du groupe
     * @return ce builder, pour enchainer les etapes
     */
    public GroupeCoursBuilder session(Session s) {
        this.session = Objects.requireNonNull(s, "session");
        return this;
    }

    /**
     * Indique le nombre maximal d'inscriptions (30 par defaut).
     *
     * @param max capacite du groupe, strictement positive
     * @return ce builder, pour enchainer les etapes
     * @throws IllegalArgumentException si la capacite n'est pas positive
     */
    public GroupeCoursBuilder maxInscriptions(int max) {
        if (max <= 0) {
            throw new IllegalArgumentException("maxInscriptions doit etre positif : " + max);
        }
        this.maxInscriptions = max;
        return this;
    }

    /**
     * Indique le local du groupe. Les espaces autour sont retires.
     *
     * @param l local, par exemple "PK-1140"
     * @return ce builder, pour enchainer les etapes
     * @throws IllegalArgumentException si le local est vide
     */
    public GroupeCoursBuilder local(String l) {
        Objects.requireNonNull(l, "local");
        if (l.isBlank()) {
            throw new IllegalArgumentException("Le local ne peut pas etre vide");
        }
        this.local = l.strip();
        return this;
    }

    /**
     * Cree le groupe-cours apres avoir verifie que toutes les etapes obligatoires sont faites.
     *
     * @return le groupe-cours construit
     * @throws IllegalStateException si le cours, l'enseignant, la session ou le local manque ;
     *     le message nomme tous les elements manquants
     */
    public GroupeCours construire() {
        List<String> manquants = new ArrayList<>();
        if (cours == null) {
            manquants.add("cours");
        }
        if (enseignant == null) {
            manquants.add("enseignant");
        }
        if (session == null) {
            manquants.add("session");
        }
        if (local == null) {
            manquants.add("local");
        }
        if (!manquants.isEmpty()) {
            throw new IllegalStateException(
                    "Groupe-cours incomplet, il manque : " + String.join(", ", manquants));
        }
        return new GroupeCours(cours, enseignant, session, maxInscriptions, local);
    }
}
