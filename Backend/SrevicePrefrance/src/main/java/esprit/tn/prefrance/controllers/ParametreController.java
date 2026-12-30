package esprit.tn.prefrance.controllers;

import esprit.tn.prefrance.entities.Parametre;
import esprit.tn.prefrance.services.ParametreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parametres")
public class ParametreController {

    private final ParametreService parametreService;

    public ParametreController(ParametreService parametreService) {
        this.parametreService = parametreService;
    }

    @GetMapping
    public List<Parametre> obtenirTous() {
        return parametreService.obtenirTous();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Parametre> obtenirParId(@PathVariable String id) {
        return parametreService.obtenirParId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<Parametre> obtenirParUtilisateur(@PathVariable String idUtilisateur) {
        return parametreService.obtenirParUtilisateur(idUtilisateur);
    }

    @PostMapping
    public Parametre creer(@RequestBody Parametre parametre) {
        return parametreService.creer(parametre);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Parametre> modifier(@PathVariable String id, @RequestBody Parametre parametre) {
        return parametreService.modifier(id, parametre)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable String id) {
        if (!parametreService.supprimer(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
