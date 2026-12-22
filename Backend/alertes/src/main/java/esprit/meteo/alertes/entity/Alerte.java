package esprit.meteo.alertes.entity;

import esprit.meteo.alertes.enums.Severite;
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

    @ManyToOne
    @JoinColumn(name = "id_type_alerte")
    private TypeAlerte typeAlerte;

    @NotBlank
    private String message;

    @Enumerated(EnumType.STRING)
    private Severite severite;

    private LocalDateTime dateCreation;

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }
}