package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.TypeAlerteService;
import esprit.meteo.alertes.entity.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/types-alerte")
public class TypeAlerteController {

    private final TypeAlerteService service;

    public TypeAlerteController(TypeAlerteService service) {
        this.service = service;
    }

    @GetMapping
    public List<TypeAlerte> lister() {
        return service.lister();
    }
}