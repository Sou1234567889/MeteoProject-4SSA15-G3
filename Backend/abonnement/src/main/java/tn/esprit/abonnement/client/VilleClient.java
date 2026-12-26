package tn.esprit.abonnement.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.abonnement.dto.VilleDTO;

@FeignClient(name = "LOCALISATION")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDTO getVilleById(@PathVariable("id") Long id);
}