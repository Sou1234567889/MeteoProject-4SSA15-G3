package tn.esprit.statistiqueservice.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import tn.esprit.statistiqueservice.enums.TypePeriode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "rapports_statistiques")
public class RapportStatistique {

    @Id
    private String id;

    private String idVille;
    private LocalDate debut;
    private LocalDate fin;
    private LocalDateTime dateGeneration;
    private TypePeriode periode;
}
