package tn.esprit.localisation.event;

/**
 * Message published when a city is created.
 * The field names are the JSON property names read by the Notification microservice.
 */
public record VilleCreeeEvent(
        String eventId,
        String occurredAt,
        Long villeId,
        String nom,
        Long regionId,
        String regionNom,
        String paysNom,
        double latitude,
        double longitude) {
}
