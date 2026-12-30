package tn.esprit.meteoservice.event;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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