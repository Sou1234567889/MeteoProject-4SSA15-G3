using Meteo.Notifications.Dtos;
using Meteo.Notifications.Models;

/// <summary>A configured delivery channel (SMTP, SMS gateway, push provider).</summary>
public class CanalNotification
{
    public int Id { get; set; }

    public string Nom { get; set; } = string.Empty;

    public TypeCanal Type { get; set; }

    /// <summary>Free-form configuration (typically a JSON document), kept as text.</summary>
    public string Configuration { get; set; } = string.Empty;

    // Navigation: 1 channel -> many notifications
    public ICollection<Notification> Notifications { get; set; } = new List<Notification>();
}