package ca.uqam.info.inf5153.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Reponse de F4 : total facture par programme pour une annee universitaire.
 */
public class TotauxProgrammesDto {

    private final List<TotalProgrammeDto> programmes;
    private final BigDecimal totalProgrammes;

    /**
     * Cree la reponse ; le total general est la somme des totaux des programmes.
     *
     * @param programmes lignes des programmes, deja triees en ordre decroissant du total
     */
    public TotauxProgrammesDto(List<TotalProgrammeDto> programmes) {
        this.programmes = List.copyOf(programmes);
        this.totalProgrammes = programmes.stream()
                .map(TotalProgrammeDto::getTotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    /**
     * Retourne les lignes des programmes.
     *
     * @return programmes
     */
    public List<TotalProgrammeDto> getProgrammes() {
        return programmes;
    }

    /**
     * Retourne la somme des totaux des programmes.
     *
     * @return totalProgrammes
     */
    @JsonProperty("total_programmes")
    public BigDecimal getTotalProgrammes() {
        return totalProgrammes;
    }
}
