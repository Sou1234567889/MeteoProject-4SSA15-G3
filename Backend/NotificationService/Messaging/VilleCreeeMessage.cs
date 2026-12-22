namespace Meteo.Notifications.Messaging;

/// <summary>
/// Mirror of the JSON published by Localisation on routing key 'localisation.ville.creee'.
/// Property names match the JSON names (System.Text.Json is case-insensitive by default for web defaults).
/// </summary>
public sealed record VilleCreeeMessage(
    Guid EventId,
    DateTime OccurredAt,
    long VilleId,
    string Nom,
    long RegionId,
    string RegionNom,
    string PaysNom,
    double Latitude,
    double Longitude);