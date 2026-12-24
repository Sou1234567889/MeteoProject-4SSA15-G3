package tn.esprit.localisation.dto;

public record DonneesMeteoDto(
        String id,
        String idVille,
        double temperature,
        double humidite,
        double vitesseVent,
        String condition,
        double qualiteAir,
        double uvIndex
) {}
