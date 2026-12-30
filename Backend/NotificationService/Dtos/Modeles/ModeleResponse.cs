namespace Meteo.Notifications.Dtos.Modeles;

public class ModeleResponse
{
    public int Id { get; init; }
    public string Nom { get; init; } = string.Empty;
    public string Sujet { get; init; } = string.Empty;
    public string Corps { get; init; } = string.Empty;
    public TypeCanal Canal { get; init; }
}