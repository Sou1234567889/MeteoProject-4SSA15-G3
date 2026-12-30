package esprit.tn.prefrance.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AccueilController {

    @GetMapping("/")
    public Map<String, Object> accueil() {
        return Map.of(
                "service", "prefrance",
                "status", "UP",
                "health", "/actuator/health",
                "favoris", "/api/favoris",
                "parametres", "/api/parametres",
                "preferencesUtilisateur", "/api/preferences-utilisateur"
        );
    }
}
