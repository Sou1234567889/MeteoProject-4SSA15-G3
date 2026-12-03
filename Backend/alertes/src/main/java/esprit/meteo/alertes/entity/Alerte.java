package esprit.meteo.alertes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Alerte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Long idVille;

    private Long idTypeAlerte;

    @NotBlank
    private String message;

    private String severite;
    private LocalDateTime dateCreation;
}