package tn.esprit.abonnement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import tn.esprit.abonnement.entity.StatutAbonnement;

@Schema(description = "Nouveau statut d'un abonnement")
public record StatutRequest(

        @Schema(description = "Statut a appliquer", example = "SUSPENDU")
        @NotNull(message = "statut est obligatoire")
        StatutAbonnement statut
) {
}
