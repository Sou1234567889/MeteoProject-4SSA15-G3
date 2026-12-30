package tn.esprit.UsersService.controllers;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.web.bind.annotation.*;

import tn.esprit.UsersService.dto.CleApiRequest;
import tn.esprit.UsersService.dto.CleApiResponse;
import tn.esprit.UsersService.dto.CleApiCreationResponse;
import tn.esprit.UsersService.services.ICleApiService;

import java.util.List;

@RestController
@RequestMapping("/api/cles-api")
@RequiredArgsConstructor
public class CleApiController {

    private final ICleApiService cleApiService;

    // CREATE
    @PostMapping
    public ResponseEntity<CleApiCreationResponse> addCleApi(
            @Valid @RequestBody CleApiRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(cleApiService.addCleApi(request));
    }

    // READ ALL
    @GetMapping
    public List<CleApiResponse> getAllClesApi() {

        return cleApiService.getAllClesApi();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public CleApiResponse getCleApiById(
            @PathVariable Long id) {

        return cleApiService.getCleApiById(id);
    }

    // READ BY UTILISATEUR
    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<CleApiResponse> getClesApiByUtilisateur(
            @PathVariable Long idUtilisateur) {

        return cleApiService.getClesApiByUtilisateur(
                idUtilisateur);
    }

    // UPDATE
    @PutMapping("/{id}")
    public CleApiResponse updateCleApi(
            @PathVariable Long id,
            @Valid @RequestBody CleApiRequest request) {

        return cleApiService.updateCleApi(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCleApi(@PathVariable Long id) {

        cleApiService.deleteCleApi(id);
    }

    // ACTIVER
    @PutMapping("/{id}/activer")
    public CleApiResponse activerCleApi(
            @PathVariable Long id) {

        return cleApiService.activerCleApi(id);
    }

    // DESACTIVER
    @PutMapping("/{id}/desactiver")
    public CleApiResponse desactiverCleApi(
            @PathVariable Long id) {

        return cleApiService.desactiverCleApi(id);
    }

    // VERIFIER CLE API
    @PostMapping("/verifier")
    public boolean verifierCleApi(
            @RequestHeader("X-API-Key") String cle) {

        return cleApiService.verifierCleApi(cle);
    }
}