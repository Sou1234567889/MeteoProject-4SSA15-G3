package esprit.meteo.alertes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class SeuilAlerte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_type_alerte")
    private TypeAlerte typeAlerte;

    private Double valeurMin;

    private Double valeurMax;

    private String unite;
}