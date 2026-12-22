package esprit.meteo.alertes.dto;

import esprit.meteo.alertes.enums.Severite;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AlerteDTO {

    private Long id;
    private Long idVille;
    private Long idTypeAlerte;
    private String message;
    private Severite severite;
    private LocalDateTime dateCreation;
}