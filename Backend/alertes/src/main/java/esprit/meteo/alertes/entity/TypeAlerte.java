package esprit.meteo.alertes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class TypeAlerte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String description;

    private String icone;
}