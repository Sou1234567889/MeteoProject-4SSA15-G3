package tn.esprit.localisation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.localisation.dto.DonneesMeteoDto;

import java.util.List;

@FeignClient(name = "MeteoService")
public interface MeteoClient {

    @GetMapping("/api/meteo/ville/{idVille}")
    List<DonneesMeteoDto> findByVille(@PathVariable("idVille") String idVille);
}
