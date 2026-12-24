package tn.esprit.localisation.dto;

import java.util.List;

public record VilleMeteoResponse(
        VilleResponse ville,
        List<DonneesMeteoDto> meteo
) {}
