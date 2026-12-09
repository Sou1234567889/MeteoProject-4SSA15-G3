using System.ComponentModel.DataAnnotations;

namespace Meteo.Notifications.Dtos.Notifications;

/// <summary>Filters and pagination for the notification list endpoint.</summary>
public class NotificationQuery
{
    [Range(1, int.MaxValue, ErrorMessage = "IdUtilisateur must be a positive integer.")]
    public int IdUtilisateur { get; set; }

    public StatutNotification? Statut { get; set; }

    public TypeCanal? Type { get; set; }

    [Range(1, int.MaxValue, ErrorMessage = "Page must be at least 1.")]
    public int Page { get; set; } = 1;

    [Range(1, 100, ErrorMessage = "PageSize must be between 1 and 100.")]
    public int PageSize { get; set; } = 20;
}