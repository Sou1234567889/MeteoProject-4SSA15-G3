package tn.esprit.localisation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.localisation.dto.VilleMeteoResponse;
import tn.esprit.localisation.dto.VilleRequest;
import tn.esprit.localisation.dto.VilleResponse;
import tn.esprit.localisation.service.IVilleService;

import java.util.List;

@RestController
@RequestMapping("/api/villes")
@RequiredArgsConstructor
@Tag(name = "Villes", description = "Gestion des villes")
public class VilleController {

    private final IVilleService villeService;

    @GetMapping
    @Operation(summary = "Lister les villes (filtre par région ou recherche par nom)")
    public List<VilleResponse> getAll(@RequestParam(required = false) Long regionId,
                                      @RequestParam(required = false) String nom) {
        return villeService.findAll(regionId, nom);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une ville par son id")
    public VilleResponse getById(@PathVariable Long id) {
        return villeService.findById(id);
    }

    @GetMapping("/{id}/meteo")
    @Operation(summary = "Récupérer une ville avec sa météo actuelle (appel synchrone OpenFeign vers MeteoService)")
    public VilleMeteoResponse getMeteo(@PathVariable Long id) {
        return villeService.findWithMeteo(id);
    }

    @PostMapping
    @Operation(summary = "Créer une ville")
    public ResponseEntity<VilleResponse> create(@Valid @RequestBody VilleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(villeService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une ville")
    public VilleResponse update(@PathVariable Long id, @Valid @RequestBody VilleRequest request) {
        return villeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une ville")
    public void delete(@PathVariable Long id) {
        villeService.delete(id);
    }
}