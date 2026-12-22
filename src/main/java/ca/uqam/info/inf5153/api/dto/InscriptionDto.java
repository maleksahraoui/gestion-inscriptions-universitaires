package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Inscription;

/**
 * Representation JSON d'une inscription, avec les identifiants de ses dependances.
 *
 * <p>Les dates utilisent le format AAAA-MM-JJ. La date d'abandon et la note sont
 * null lorsqu'elles sont absentes. La creation metier passe par le service d'inscription.</p>
 */
public class InscriptionDto {

    private String codePermanent;
    private String idGroupe;
    private String dateInscription;
    private String dateAbandon;
    private Double note;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public InscriptionDto() {
    }

    /**
     * Cree la representation JSON d'une inscription du domaine.
     *
     * @param inscription inscription du domaine
     */
    public InscriptionDto(Inscription inscription) {
        this.codePermanent = inscription.getEtudiant().getCodePermanent();
        this.idGroupe = inscription.getGroupeCours().getIdentifiant();
        this.dateInscription = inscription.getDateInscription().toString();
        this.dateAbandon = inscription.getDateAbandon().map(date -> date.toString()).orElse(null);
        this.note = inscription.getNote().orElse(null);
    }

    /**
     * Retourne le code permanent de l'etudiant.
     *
     * @return codePermanent
     */
    public String getCodePermanent() {
        return codePermanent;
    }

    /**
     * Modifie le code permanent de l'etudiant dans le DTO.
     *
     * @param codePermanent code permanent de l'etudiant
     */
    public void setCodePermanent(String codePermanent) {
        this.codePermanent = codePermanent;
    }

    /**
     * Retourne l'identifiant du groupe-cours.
     *
     * @return idGroupe
     */
    public String getIdGroupe() {
        return idGroupe;
    }

    /**
     * Modifie l'identifiant du groupe-cours dans le DTO.
     *
     * @param idGroupe identifiant du groupe-cours
     */
    public void setIdGroupe(String idGroupe) {
        this.idGroupe = idGroupe;
    }

    /**
     * Retourne la date d'inscription au format AAAA-MM-JJ.
     *
     * @return dateInscription
     */
    public String getDateInscription() {
        return dateInscription;
    }

    /**
     * Modifie la representation de la date d'inscription dans le DTO.
     *
     * @param dateInscription date au format AAAA-MM-JJ
     */
    public void setDateInscription(String dateInscription) {
        this.dateInscription = dateInscription;
    }

    /**
     * Retourne la date d'abandon au format AAAA-MM-JJ, ou null si elle est absente.
     *
     * @return dateAbandon
     */
    public String getDateAbandon() {
        return dateAbandon;
    }

    /**
     * Modifie la representation de la date d'abandon dans le DTO.
     *
     * @param dateAbandon date au format AAAA-MM-JJ, ou null
     */
    public void setDateAbandon(String dateAbandon) {
        this.dateAbandon = dateAbandon;
    }

    /**
     * Retourne la note, ou null si elle est absente.
     *
     * @return note
     */
    public Double getNote() {
        return note;
    }

    /**
     * Modifie la representation de la note dans le DTO.
     *
     * @param note note entre 0 et 100, ou null
     */
    public void setNote(Double note) {
        this.note = note;
    }
}
