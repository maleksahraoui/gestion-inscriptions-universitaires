package ca.uqam.info.inf5153.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import java.math.BigDecimal;

/**
 * Total facture pour un programme (une ligne de la reponse F4).
 */
@JsonPropertyOrder({"code_programme", "total"})
public class TotalProgrammeDto {

    private final String codeProgramme;
    private final BigDecimal total;

    /**
     * Cree la ligne d'un programme.
     *
     * @param codeProgramme code du programme
     * @param total total facture aux etudiants du programme
     */
    public TotalProgrammeDto(String codeProgramme, BigDecimal total) {
        this.codeProgramme = codeProgramme;
        this.total = total;
    }

    /**
     * Retourne le code du programme.
     *
     * @return codeProgramme
     */
    @JsonProperty("code_programme")
    public String getCodeProgramme() {
        return codeProgramme;
    }

    /**
     * Retourne le total facture.
     *
     * @return total
     */
    public BigDecimal getTotal() {
        return total;
    }
}
