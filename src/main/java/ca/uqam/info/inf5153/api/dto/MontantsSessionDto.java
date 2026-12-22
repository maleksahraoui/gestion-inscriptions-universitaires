package ca.uqam.info.inf5153.api.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Montants payes par categorie d'etudiants pour une session (une ligne de la reponse F3).
 *
 * <p>Exemple : {@code {"session": "Automne 2025", "quebec": 300.00, "canada": 900.00,
 * "international": 5400.00, "total": 6600.00}}</p>
 */
@JsonPropertyOrder({"session", "quebec", "canada", "international", "total"})
public class MontantsSessionDto {

    private final String session;
    private final BigDecimal quebec;
    private final BigDecimal canada;
    private final BigDecimal international;
    private final BigDecimal total;

    /**
     * Cree la ligne d'une session ; le total est la somme des trois categories.
     *
     * @param session libelle de la session (ex. "Automne 2025")
     * @param quebec montant paye par les etudiants du Quebec
     * @param canada montant paye par les etudiants canadiens hors Quebec
     * @param international montant paye par les etudiants internationaux
     */
    public MontantsSessionDto(String session, BigDecimal quebec, BigDecimal canada,
                              BigDecimal international) {
        this.session = session;
        this.quebec = quebec;
        this.canada = canada;
        this.international = international;
        this.total = quebec.add(canada).add(international);
    }

    /**
     * Retourne le libelle de la session.
     *
     * @return session
     */
    public String getSession() {
        return session;
    }

    /**
     * Retourne le montant paye par les etudiants du Quebec.
     *
     * @return quebec
     */
    public BigDecimal getQuebec() {
        return quebec;
    }

    /**
     * Retourne le montant paye par les etudiants canadiens hors Quebec.
     *
     * @return canada
     */
    public BigDecimal getCanada() {
        return canada;
    }

    /**
     * Retourne le montant paye par les etudiants internationaux.
     *
     * @return international
     */
    public BigDecimal getInternational() {
        return international;
    }

    /**
     * Retourne le total de la session.
     *
     * @return total
     */
    public BigDecimal getTotal() {
        return total;
    }
}
