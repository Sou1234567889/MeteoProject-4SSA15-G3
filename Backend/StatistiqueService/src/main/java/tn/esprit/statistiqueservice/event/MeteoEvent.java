package tn.esprit.statistiqueservice.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeteoEvent {

    private String idVille;
    private double temperature;
    private double humidite;
    private double vitesseVent;
    private String condition;
    private double qualiteAir;
    private double uvIndex;
}