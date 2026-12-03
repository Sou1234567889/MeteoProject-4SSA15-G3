package tn.esprit.statistiqueservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.enums.DirectionTendance;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TendanceResponse {

    private String idVille;
    private double moyenneGlobale;
    private double minGlobal;
    private double maxGlobal;
    private double cumulPluieTotal;
    private DirectionTendance tendanceTemperature;
    private int nombreMesures;
    private List<StatistiqueVille> historique;
}
