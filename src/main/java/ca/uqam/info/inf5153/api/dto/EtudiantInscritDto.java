package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Inscription;

/**
 * Representation JSON d'un etudiant inscrit a un groupe-cours (fonctionnalite F1).
 *
 * <p>Reprend les champs d'un etudiant et ajoute l'identifiant du groupe-cours
 * auquel il est inscrit.</p>
 */
public class EtudiantInscritDto extends EtudiantDto {

    private String idGroupe;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public EtudiantInscritDto() {
        super();
    }

    /**
     * Cree la representation d'un etudiant a partir de son inscription.
     *
     * @param inscription inscription active de l'etudiant
     */
    public EtudiantInscritDto(Inscription inscription) {
        super(inscription.getEtudiant());
        this.idGroupe = inscription.getGroupeCours().getIdentifiant();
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
     * Modifie l'identifiant du groupe-cours.
     *
     * @param idGroupe identifiant du groupe-cours
     */
    public void setIdGroupe(String idGroupe) {
        this.idGroupe = idGroupe;
    }
}
