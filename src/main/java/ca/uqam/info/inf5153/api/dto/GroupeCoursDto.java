package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.GroupeCours;

/**
 * Representation JSON d'un groupe-cours.
 *
 * <p>L'identifiant d'un groupe-cours est forme du sigle du cours, du code de la session
 * et du local (ex. {@code INF5153-20263-PK-1140}). Il est calcule par l'API : il peut etre
 * omis a la creation. Le champ {@code nbInscrits} est seulement informatif : il est
 * calcule par l'API et ignore s'il est envoye par le client.</p>
 */
public class GroupeCoursDto {

    private String identifiant;
    private String sigle;
    private Integer codeSession;
    private String local;
    private String codeEnseignant;
    private Integer maxInscriptions;
    private Integer nbInscrits;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public GroupeCoursDto() {
    }

    /**
     * Cree la representation JSON d'un groupe-cours du domaine.
     *
     * @param groupe groupe-cours du domaine
     * @param nbInscrits nombre d'inscriptions actives au groupe
     */
    public GroupeCoursDto(GroupeCours groupe, int nbInscrits) {
        this.identifiant = groupe.getIdentifiant();
        this.sigle = groupe.getCours().getSigle();
        this.codeSession = groupe.getSession().getCodeSession();
        this.local = groupe.getLocal();
        this.codeEnseignant = groupe.getEnseignant().getCodeEnseignant();
        this.maxInscriptions = groupe.getMaxInscriptions();
        this.nbInscrits = nbInscrits;
    }

    /**
     * Retourne l'identifiant du groupe-cours.
     *
     * @return identifiant
     */
    public String getIdentifiant() {
        return identifiant;
    }

    /**
     * Modifie l'identifiant du groupe-cours.
     *
     * @param identifiant identifiant SIGLE-SESSION-LOCAL
     */
    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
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
     * Retourne le code de la session.
     *
     * @return codeSession
     */
    public Integer getCodeSession() {
        return codeSession;
    }

    /**
     * Modifie le code de la session.
     *
     * @param codeSession code AAAAS de la session
     */
    public void setCodeSession(Integer codeSession) {
        this.codeSession = codeSession;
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
     * Modifie le local du groupe.
     *
     * @param local local, par exemple PK-1140
     */
    public void setLocal(String local) {
        this.local = local;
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
     * Modifie le code de l'enseignant.
     *
     * @param codeEnseignant code de l'enseignant
     */
    public void setCodeEnseignant(String codeEnseignant) {
        this.codeEnseignant = codeEnseignant;
    }

    /**
     * Retourne le nombre maximal d'inscriptions.
     *
     * @return maxInscriptions
     */
    public Integer getMaxInscriptions() {
        return maxInscriptions;
    }

    /**
     * Modifie le nombre maximal d'inscriptions.
     *
     * @param maxInscriptions capacite du groupe
     */
    public void setMaxInscriptions(Integer maxInscriptions) {
        this.maxInscriptions = maxInscriptions;
    }

    /**
     * Retourne le nombre d'inscriptions actives au groupe.
     *
     * @return nbInscrits
     */
    public Integer getNbInscrits() {
        return nbInscrits;
    }

    /**
     * Modifie le nombre d'inscriptions actives (valeur ignoree par l'API en entree).
     *
     * @param nbInscrits nombre d'inscriptions actives
     */
    public void setNbInscrits(Integer nbInscrits) {
        this.nbInscrits = nbInscrits;
    }
}
