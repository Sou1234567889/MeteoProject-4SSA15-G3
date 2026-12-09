package tn.esprit.abonnement.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.repository.AbonnementRepository;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
public class AbonnementController {

    public record AbonnementRequest(@NotNull Long idUtilisateur,
                                    @NotNull Long idVille,
                                    @NotNull AbonnementAlerte.Categorie categorie) {}

    public record StatutRequest(@NotNull AbonnementAlerte.Statut statut) {}

    private final AbonnementRepository repository;

    public AbonnementController(AbonnementRepository repository) {
        this.repository = repository;
    }

    // GET /api/abonnements -> 200
    @GetMapping
    public List<AbonnementAlerte> getAll() {
        return repository.findAll();
    }

    // GET /api/abonnements/{id} -> 200, 404
    @GetMapping("/{id}")
    public AbonnementAlerte getById(@PathVariable Long id) {
        return find(id);
    }

    // GET /api/abonnements/utilisateurs/{idUtilisateur} -> 200
    @GetMapping("/utilisateurs/{idUtilisateur}")
    public List<AbonnementAlerte> getByUtilisateur(@PathVariable Long idUtilisateur) {
        return repository.findByIdUtilisateur(idUtilisateur);
    }

    // POST /api/abonnements -> 201, 400
    @PostMapping
    public ResponseEntity<AbonnementAlerte> create(@Valid @RequestBody AbonnementRequest req) {
        AbonnementAlerte a = new AbonnementAlerte();
        a.setIdUtilisateur(req.idUtilisateur());
        a.setIdVille(req.idVille());
        a.setCategorie(req.categorie());
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(a));
    }

    // PUT /api/abonnements/{id}/statut -> 200, 400, 404
    @PutMapping("/{id}/statut")
    public AbonnementAlerte updateStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest req) {
        AbonnementAlerte a = find(id);
        a.setStatut(req.statut());
        return repository.save(a);
    }

    // DELETE /api/abonnements/{id} -> 204, 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private AbonnementAlerte find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Abonnement introuvable : " + id));
    }
}
