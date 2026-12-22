package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.AlerteService;
import esprit.meteo.alertes.entity.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/alertes")
public class AlerteController {

    private final AlerteService service;

    public AlerteController(AlerteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Alerte> lister(@RequestParam Long idVille) {
        return service.listerParVille(idVille);
    }

    @PostMapping
    public ResponseEntity<Alerte> creer(@Valid @RequestBody Alerte a) {
        return ResponseEntity.status(201).body(service.creer(a));
    }
}