package esprit.meteo.alertes.event;

import esprit.meteo.alertes.enums.Severite;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlerteEvent {

    private Long idAlerte;
    private Long idVille;
    private Long idTypeAlerte;
    private String message;
    private Severite severite;
    private LocalDateTime dateCreation;
}