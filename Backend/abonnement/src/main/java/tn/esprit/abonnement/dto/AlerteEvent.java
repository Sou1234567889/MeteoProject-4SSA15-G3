package tn.esprit.abonnement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Message JSON publie par le service Alertes sur alerte.exchange (cle alerte.created).
 * Les noms des champs reprennent exactement les cles du JSON (classe AlerteEvent d'Alertes).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AlerteEvent(
        Long idAlerte,
        Long idVille,
        Long idTypeAlerte,
        String message,
        String severite,
        String dateCreation) {
}
