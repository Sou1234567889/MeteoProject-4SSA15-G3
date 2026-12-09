using System.ComponentModel.DataAnnotations;

namespace Meteo.Notifications.Dtos.Modeles;

public class CreateModeleRequest
{
    [Required(ErrorMessage = "Nom is required.")]
    [StringLength(100, MinimumLength = 2, ErrorMessage = "Nom must contain between 2 and 100 characters.")]
    public string Nom { get; set; } = string.Empty;

    [Required(ErrorMessage = "Sujet is required.")]
    [StringLength(200, MinimumLength = 1, ErrorMessage = "Sujet must contain between 1 and 200 characters.")]
    public string Sujet { get; set; } = string.Empty;

    [Required(ErrorMessage = "Corps is required.")]
    [StringLength(4000, MinimumLength = 1, ErrorMessage = "Corps must contain between 1 and 4000 characters.")]
    public string Corps { get; set; } = string.Empty;

    [EnumDataType(typeof(TypeCanal), ErrorMessage = "Canal must be EMAIL, SMS or PUSH.")]
    public TypeCanal Canal { get; set; }
}