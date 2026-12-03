package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.repository.SeuilAlerteRepository;
import esprit.meteo.alertes.entity.SeuilAlerte;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seuils")
public class SeuilAlerteController {

    private final SeuilAlerteRepository repo;

    public SeuilAlerteController(SeuilAlerteRepository repo) {
        this.repo = repo;
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeuilAlerte> modifier(@PathVariable Long id,
                                                @RequestBody SeuilAlerte s) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        s.setId(id);
        return ResponseEntity.ok(repo.save(s));
    }
}