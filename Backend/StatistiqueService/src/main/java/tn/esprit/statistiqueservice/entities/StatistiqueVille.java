package tn.esprit.statistiqueservice.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import tn.esprit.statistiqueservice.enums.TypePeriode;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "statistiques_villes")
public class StatistiqueVille {

    @Id
    private String id;

    private String idRapport;
    private String idVille;
    private TypePeriode periode;
    private double tempMoyenne;
    private double tempMin;
    private double tempMax;
    private double cumulPluie;
    private LocalDateTime dateCalcul;
}
