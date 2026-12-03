package tn.esprit.statistiqueservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.statistiqueservice.enums.TypePeriode;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatistiqueVilleRequest {

    private String idRapport;

    @NotBlank(message = "L'identifiant de la ville est obligatoire")
    private String idVille;

    @NotNull(message = "La période est obligatoire")
    private TypePeriode periode;

    private double tempMoyenne;
    private double tempMin;
    private double tempMax;

    @PositiveOrZero(message = "Le cumul de pluie doit être positif ou nul")
    private double cumulPluie;
}
