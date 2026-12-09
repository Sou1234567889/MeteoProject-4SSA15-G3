package tn.esprit.abonnement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.esprit.abonnement.entity.CategorieAbonnement;

@Schema(description = "Donnees pour souscrire a une alerte")
public record AbonnementRequest(

        @Schema(description = "Id de l'utilisateur (service Acces)", example = "1")
        @NotNull(message = "idUtilisateur est obligatoire")
        @Positive(message = "idUtilisateur doit etre positif")
        Long idUtilisateur,

        @Schema(description = "Id de la ville (service Localisation)", example = "1")
        @NotNull(message = "idVille est obligatoire")
        @Positive(message = "idVille doit etre positif")
        Long idVille,

        @Schema(description = "Categorie d'alerte", example = "CHALEUR")
        @NotNull(message = "categorie est obligatoire")
        CategorieAbonnement categorie
) {
}
