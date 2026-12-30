
package tn.esprit.UsersService.controllers;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import tn.esprit.UsersService.dto.UtilisateurRequest;
import tn.esprit.UsersService.dto.UtilisateurResponse;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.services.IUtilisateurService;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final IUtilisateurService utilisateurService;

    // SYNCHRONISATION KEYCLOAK / MYSQL
    @PostMapping("/me")
    public UtilisateurResponse synchroniserProfil(
            @AuthenticationPrincipal Jwt jwt) {

        return utilisateurService.synchroniserUtilisateur(jwt);
    }

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse addUtilisateur(
            @Valid @RequestBody UtilisateurRequest request) {

        return utilisateurService.addUtilisateur(request);
    }

    // READ ALL
    @GetMapping
    public List<UtilisateurResponse> getAllUtilisateurs() {

        return utilisateurService.getAllUtilisateurs();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public UtilisateurResponse getUtilisateurById(
            @PathVariable Long id) {

        return utilisateurService.getUtilisateurById(id);
    }

    // READ BY EMAIL
    @GetMapping("/email")
    public UtilisateurResponse getUtilisateurByEmail(
            @RequestParam String email) {

        return utilisateurService.getUtilisateurByEmail(email);
    }

    // UPDATE
    @PutMapping("/{id}")
    public UtilisateurResponse updateUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurRequest request) {

        return utilisateurService.updateUtilisateur(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUtilisateur(@PathVariable Long id) {

        utilisateurService.deleteUtilisateur(id);
    }

    // ATTRIBUER ROLE
    @PutMapping("/{id}/roles/{nomRole}")
    public UtilisateurResponse attribuerRole(
            @PathVariable Long id,
            @PathVariable NomRole nomRole) {

        return utilisateurService.attribuerRole(id, nomRole);
    }

    // COMMUNICATION SYNCHRONE - OPENFEIGN
    @GetMapping("/{id}/exists")
    public boolean existsUtilisateur(@PathVariable Long id) {

        return utilisateurService.existsUtilisateur(id);
    }
}
