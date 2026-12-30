namespace Meteo.Notifications.Exceptions;

/// <summary>Thrown when a request is valid but violates a business rule. Mapped to HTTP 409.</summary>
public class ConflictException : Exception
{
    public ConflictException(string message) : base(message)
    {
    }
}