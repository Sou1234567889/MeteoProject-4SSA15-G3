using Meteo.Notifications.Models;

namespace Meteo.Notifications.Dtos.Canaux;

public class CanalResponse
{
    public int Id { get; init; }
    public string Nom { get; init; } = string.Empty;
    public TypeCanal Type { get; init; }
    public string Configuration { get; init; } = string.Empty;
}