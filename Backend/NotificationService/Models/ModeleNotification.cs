using Meteo.Notifications.Dtos;

namespace Meteo.Notifications.Models;

/// <summary>A reusable notification template (subject + body) for a channel type.</summary>
public class ModeleNotification
{
    public int Id { get; set; }

    public string Nom { get; set; } = string.Empty;

    public string Sujet { get; set; } = string.Empty;

    public string Corps { get; set; } = string.Empty;

    /// <summary>No FK to CanalNotification: the diagram only types this attribute with TypeCanal.</summary>
    public TypeCanal Canal { get; set; }
}