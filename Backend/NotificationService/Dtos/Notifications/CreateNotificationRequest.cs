using System.ComponentModel.DataAnnotations;

namespace Meteo.Notifications.Dtos.Notifications;

/// <summary>Payload for creating a notification. The channel type is derived from the channel.</summary>
public class CreateNotificationRequest
{
    [Range(1, int.MaxValue, ErrorMessage = "IdUtilisateur must be a positive integer.")]
    public int IdUtilisateur { get; set; }

    [Required(ErrorMessage = "Message is required.")]
    [StringLength(2000, MinimumLength = 1, ErrorMessage = "Message must contain between 1 and 2000 characters.")]
    public string Message { get; set; } = string.Empty;

    [Range(1, int.MaxValue, ErrorMessage = "CanalNotificationId must be a positive integer.")]
    public int CanalNotificationId { get; set; }
}