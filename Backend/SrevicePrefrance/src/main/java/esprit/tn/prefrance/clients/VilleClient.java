package esprit.tn.prefrance.clients;

import esprit.tn.prefrance.dto.VilleDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "LOCALISATION")
public interface VilleClient {

    @GetMapping("/api/villes/{id}")
    VilleDTO getVilleById(@PathVariable("id") Long id);
}