package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.SeuilAlerteService;
import esprit.meteo.alertes.entity.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seuils")
public class SeuilAlerteController {

    private final SeuilAlerteService service;

    public SeuilAlerteController(SeuilAlerteService service) {
        this.service = service;
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeuilAlerte> modifier(@PathVariable Long id, @RequestBody SeuilAlerte s) {
        return service.modifier(id, s)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}