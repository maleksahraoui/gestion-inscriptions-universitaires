package ca.uqam.info.inf5153.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Reponse de F3 : montants payes par categorie d'etudiants, session par session,
 * pour un programme et une annee universitaire.
 */
public class MontantsAnneeDto {

    private final List<MontantsSessionDto> sessions;
    private final BigDecimal totalAnnee;

    /**
     * Cree la reponse ; le total de l'annee est la somme des totaux des sessions.
     *
     * @param sessions lignes des sessions de l'annee (automne, hiver, ete)
     */
    public MontantsAnneeDto(List<MontantsSessionDto> sessions) {
        this.sessions = List.copyOf(sessions);
        this.totalAnnee = sessions.stream()
                .map(MontantsSessionDto::getTotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    /**
     * Retourne les lignes des sessions.
     *
     * @return sessions
     */
    public List<MontantsSessionDto> getSessions() {
        return sessions;
    }

    /**
     * Retourne le total de l'annee universitaire.
     *
     * @return totalAnnee
     */
    @JsonProperty("total_annee")
    public BigDecimal getTotalAnnee() {
        return totalAnnee;
    }
}
