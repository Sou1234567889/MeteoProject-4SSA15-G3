package tn.esprit.statistiqueservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.statistiqueservice.dto.RapportRequest;
import tn.esprit.statistiqueservice.dto.RapportResponse;
import tn.esprit.statistiqueservice.dto.StatistiqueVilleRequest;
import tn.esprit.statistiqueservice.dto.TendanceResponse;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.services.IStatistiqueService;

import java.util.List;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
public class StatistiqueController {

    private final IStatistiqueService service;

    @GetMapping("/villes/{idVille}")
    public ResponseEntity<List<StatistiqueVille>> getStatistiquesByVille(@PathVariable String idVille) {
        return ResponseEntity.ok(service.getStatistiquesByVille(idVille));
    }

    @GetMapping("/villes")
    public ResponseEntity<List<StatistiqueVille>> getAllStatistiquesVilles() {
        return ResponseEntity.ok(service.getAllStatistiquesVilles());
    }

    @PostMapping("/villes")
    public ResponseEntity<StatistiqueVille> ajouterStatistiqueVille(
            @Valid @RequestBody StatistiqueVilleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.ajouterStatistiqueVille(request));
    }

    @PutMapping("/villes/{id}")
    public ResponseEntity<StatistiqueVille> updateStatistiqueVille(
            @PathVariable String id,
            @Valid @RequestBody StatistiqueVilleRequest request) {
        return ResponseEntity.ok(service.updateStatistiqueVille(id, request));
    }

    @DeleteMapping("/villes/{id}")
    public ResponseEntity<Void> deleteStatistiqueVille(@PathVariable String id) {
        service.deleteStatistiqueVille(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rapports")
    public ResponseEntity<List<RapportResponse>> getAllRapports() {
        return ResponseEntity.ok(service.getAllRapports());
    }

    @GetMapping("/rapports/{id}")
    public ResponseEntity<RapportResponse> getRapportById(@PathVariable String id) {
        return ResponseEntity.ok(service.getRapportById(id));
    }

    @PostMapping("/rapports")
    public ResponseEntity<RapportResponse> genererRapport(@Valid @RequestBody RapportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.genererRapport(request));
    }

    @PutMapping("/rapports/{id}")
    public ResponseEntity<RapportResponse> updateRapport(
            @PathVariable String id,
            @Valid @RequestBody RapportRequest request) {
        return ResponseEntity.ok(service.updateRapport(id, request));
    }

    @DeleteMapping("/rapports/{id}")
    public ResponseEntity<Void> deleteRapport(@PathVariable String id) {
        service.deleteRapport(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tendances/{idVille}")
    public ResponseEntity<TendanceResponse> getTendancesByVille(@PathVariable String idVille) {
        return ResponseEntity.ok(service.getTendancesByVille(idVille));
    }
}
