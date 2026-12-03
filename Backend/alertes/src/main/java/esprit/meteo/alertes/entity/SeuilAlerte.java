package esprit.meteo.alertes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class SeuilAlerte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long idTypeAlerte;
    private Double valeurMin;
    private Double valeurMax;
    private String unite;
}