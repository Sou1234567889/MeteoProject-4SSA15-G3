package esprit.tn.prefrance.controllers;

import esprit.tn.prefrance.entities.PreferenceUtilisateur;
import esprit.tn.prefrance.services.PreferenceUtilisateurService;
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
@RequestMapping("/api/preferences-utilisateur")
public class PreferenceUtilisateurController {

    private final PreferenceUtilisateurService preferenceService;

    public PreferenceUtilisateurController(PreferenceUtilisateurService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @GetMapping
    public List<PreferenceUtilisateur> obtenirTous() {
        return preferenceService.obtenirTous();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreferenceUtilisateur> obtenirParId(@PathVariable String id) {
        return preferenceService.obtenirParId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<PreferenceUtilisateur> obtenirParUtilisateur(@PathVariable String idUtilisateur) {
        return preferenceService.obtenirParUtilisateur(idUtilisateur);
    }

    @PostMapping
    public PreferenceUtilisateur creer(@RequestBody PreferenceUtilisateur preference) {
        return preferenceService.creer(preference);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PreferenceUtilisateur> modifier(
            @PathVariable String id,
            @RequestBody PreferenceUtilisateur preference) {
        return preferenceService.modifier(id, preference)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable String id) {
        if (!preferenceService.supprimer(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
