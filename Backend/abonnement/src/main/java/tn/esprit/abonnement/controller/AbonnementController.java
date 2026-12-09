package tn.esprit.abonnement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.abonnement.dto.AbonnementRequest;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.dto.StatutRequest;
import tn.esprit.abonnement.service.AbonnementService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@Tag(name = "Abonnements", description = "Souscriptions aux alertes par ville et categorie")
public class AbonnementController {

    private final AbonnementService abonnementService;

    public AbonnementController(AbonnementService abonnementService) {
        this.abonnementService = abonnementService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les abonnements")
    @ApiResponse(responseCode = "200", description = "Liste des abonnements")
    public List<AbonnementResponse> findAll() {
        return abonnementService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un abonnement par son id")
    @ApiResponse(responseCode = "200", description = "Abonnement trouve")
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse findById(@Parameter(description = "Id de l'abonnement", example = "1")
                                       @PathVariable Long id) {
        return abonnementService.findById(id);
    }

    @GetMapping("/utilisateurs/{idUtilisateur}")
    @Operation(summary = "Lister les abonnements d'un utilisateur")
    @ApiResponse(responseCode = "200", description = "Abonnements de l'utilisateur (liste vide si aucun)")
    public List<AbonnementResponse> findByUtilisateur(@Parameter(description = "Id de l'utilisateur", example = "1")
                                                      @PathVariable Long idUtilisateur) {
        return abonnementService.findByUtilisateur(idUtilisateur);
    }

    @PostMapping
    @Operation(summary = "Souscrire a une alerte")
    @ApiResponse(responseCode = "201", description = "Abonnement cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Deja abonne a cette categorie pour cette ville",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<AbonnementResponse> create(@Valid @RequestBody AbonnementRequest request) {
        AbonnementResponse created = abonnementService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}/statut")
    @Operation(summary = "Activer, suspendre ou annuler un abonnement")
    @ApiResponse(responseCode = "200", description = "Statut mis a jour")
    @ApiResponse(responseCode = "400", description = "Statut invalide",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse updateStatut(@Parameter(description = "Id de l'abonnement", example = "1")
                                           @PathVariable Long id,
                                           @Valid @RequestBody StatutRequest request) {
        return abonnementService.updateStatut(id, request.statut());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un abonnement")
    @ApiResponse(responseCode = "204", description = "Abonnement supprime")
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Id de l'abonnement", example = "1")
                                       @PathVariable Long id) {
        abonnementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
