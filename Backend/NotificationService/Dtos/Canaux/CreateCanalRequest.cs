using System.ComponentModel.DataAnnotations;

namespace Meteo.Notifications.Dtos.Canaux;

public class CreateCanalRequest
{
    [Required(ErrorMessage = "Nom is required.")]
    [StringLength(100, MinimumLength = 2, ErrorMessage = "Nom must contain between 2 and 100 characters.")]
    public string Nom { get; set; } = string.Empty;

    [EnumDataType(typeof(TypeCanal), ErrorMessage = "Type must be EMAIL, SMS or PUSH.")]
    public TypeCanal Type { get; set; }

    [StringLength(1000, ErrorMessage = "Configuration cannot exceed 1000 characters.")]
    public string? Configuration { get; set; }
}