package tn.esprit.statistiqueservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.statistiqueservice.enums.TypePeriode;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapportRequest {

    @NotBlank(message = "L'identifiant de la ville est obligatoire")
    private String idVille;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate debut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate fin;

    @NotNull(message = "La période est obligatoire")
    private TypePeriode periode;

    private Double tempMoyenne;
    private Double tempMin;
    private Double tempMax;

    @PositiveOrZero(message = "Le cumul de pluie doit être positif ou nul")
    private Double cumulPluie;
}
