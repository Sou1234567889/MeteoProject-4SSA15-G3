
namespace Meteo.Notifications.Messaging;

public sealed class RabbitMqOptions
{
    public const string SectionName = "RabbitMq";

    public string HostName { get; set; } = "localhost";

    public int Port { get; set; } = 5672;

    public string UserName { get; set; } = "guest";

    public string Password { get; set; } = "guest";

    public string VirtualHost { get; set; } = "/";

    public string Exchange { get; set; } = "meteo.events";

    public string Queue { get; set; } =
        "notification.ville.creee";

    public string RoutingKey { get; set; } =
        "localisation.ville.creee";

    public string DeadLetterExchange { get; set; } =
        "meteo.events.dlx";

    public string DeadLetterQueue { get; set; } =
        "notification.ville.creee.dlq";

    public ushort PrefetchCount { get; set; } = 10;

    public int ReconnectDelaySeconds { get; set; } = 10;

    public int RecipientUserId { get; set; } = 1;

    public string GatewayUrl { get; set; } =
        "http://localhost:8085";
}
