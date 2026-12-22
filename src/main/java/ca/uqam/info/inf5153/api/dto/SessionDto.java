package ca.uqam.info.inf5153.api.dto;

import ca.uqam.info.inf5153.domain.Session;

/**
 * Representation JSON d'une session.
 *
 * <p>Les dates sont au format {@code AAAA-MM-JJ}. Le code est un {@link Integer} pour
 * pouvoir detecter un code absent dans le JSON recu.</p>
 */
public class SessionDto {

    private Integer codeSession;
    private String dateDebut;
    private String dateFin;

    /**
     * Constructeur vide, utilise par Jackson.
     */
    public SessionDto() {
    }

    /**
     * Cree la representation JSON d'une session du domaine.
     *
     * @param session session du domaine
     */
    public SessionDto(Session session) {
        this.codeSession = session.getCodeSession();
        this.dateDebut = session.getDateDebut().toString();
        this.dateFin = session.getDateFin().toString();
    }

    /**
     * Retourne le code AAAAS de la session.
     *
     * @return codeSession
     */
    public Integer getCodeSession() {
        return codeSession;
    }

    /**
     * Modifie le code AAAAS de la session.
     *
     * @param codeSession code de la session
     */
    public void setCodeSession(Integer codeSession) {
        this.codeSession = codeSession;
    }

    /**
     * Retourne la date de debut (AAAA-MM-JJ).
     *
     * @return dateDebut
     */
    public String getDateDebut() {
        return dateDebut;
    }

    /**
     * Modifie la date de debut (AAAA-MM-JJ).
     *
     * @param dateDebut date de debut
     */
    public void setDateDebut(String dateDebut) {
        this.dateDebut = dateDebut;
    }

    /**
     * Retourne la date de fin (AAAA-MM-JJ).
     *
     * @return dateFin
     */
    public String getDateFin() {
        return dateFin;
    }

    /**
     * Modifie la date de fin (AAAA-MM-JJ).
     *
     * @param dateFin date de fin
     */
    public void setDateFin(String dateFin) {
        this.dateFin = dateFin;
    }
}
