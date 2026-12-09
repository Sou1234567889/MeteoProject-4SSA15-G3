package tn.esprit.abonnement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import tn.esprit.abonnement.entity.CategorieAbonnement;
import tn.esprit.abonnement.entity.StatutAbonnement;

import java.time.LocalDateTime;

@Schema(description = "Abonnement renvoye par l'API")
public record AbonnementResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "1")
        Long idUtilisateur,

        @Schema(example = "1")
        Long idVille,

        @Schema(example = "CHALEUR")
        CategorieAbonnement categorie,

        @Schema(example = "ACTIF")
        StatutAbonnement statut,

        @Schema(example = "2026-12-09T20:16:02")
        LocalDateTime dateCreation
) {
}
