package tn.esprit.statistiqueservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.enums.TypePeriode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapportResponse {

    private String id;
    private String idVille;
    private LocalDate debut;
    private LocalDate fin;
    private LocalDateTime dateGeneration;
    private TypePeriode periode;
    private List<StatistiqueVille> statistiques;
}
