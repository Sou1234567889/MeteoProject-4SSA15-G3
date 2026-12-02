package esprit.tn.prefrance.controllers;

import esprit.tn.prefrance.entities.Favori;
import esprit.tn.prefrance.services.FavoriService;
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
@RequestMapping("/api/favoris")
public class FavoriController {

    private final FavoriService favoriService;

    public FavoriController(FavoriService favoriService) {
        this.favoriService = favoriService;
    }

    @GetMapping
    public List<Favori> obtenirTous() {
        return favoriService.obtenirTous();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Favori> obtenirParId(@PathVariable String id) {
        return favoriService.obtenirParId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<Favori> obtenirParUtilisateur(@PathVariable String idUtilisateur) {
        return favoriService.obtenirParUtilisateur(idUtilisateur);
    }

    @GetMapping("/ville/{idVille}")
    public List<Favori> obtenirParVille(@PathVariable String idVille) {
        return favoriService.obtenirParVille(idVille);
    }

    @PostMapping
    public Favori creer(@RequestBody Favori favori) {
        return favoriService.creer(favori);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Favori> modifier(@PathVariable String id, @RequestBody Favori favori) {
        return favoriService.modifier(id, favori)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable String id) {
        if (!favoriService.supprimer(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
