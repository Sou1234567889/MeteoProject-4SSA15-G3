
using System.Text.Json;
using Meteo.Notifications.Services;
using Microsoft.Extensions.Options;
using RabbitMQ.Client;
using RabbitMQ.Client.Events;

namespace Meteo.Notifications.Messaging;

public sealed class AlerteCreeeConsumer : BackgroundService
{
    private readonly RabbitMqOptions _options;
    private readonly IServiceScopeFactory _scopeFactory;
    private readonly ILogger<AlerteCreeeConsumer> _logger;

    private const string Exchange = "alerte.exchange";
    private const string Queue = "alerte.notifications.queue";
    private const string RoutingKey = "alerte.created";

    public AlerteCreeeConsumer(
        IOptions<RabbitMqOptions> options,
        IServiceScopeFactory scopeFactory,
        ILogger<AlerteCreeeConsumer> logger)
    {
        _options = options.Value;
        _scopeFactory = scopeFactory;
        _logger = logger;
    }

    protected override async Task ExecuteAsync(
        CancellationToken stoppingToken)
    {
        while (!stoppingToken.IsCancellationRequested)
        {
            try
            {
                await ListenAsync(stoppingToken);
            }
            catch (OperationCanceledException)
                when (stoppingToken.IsCancellationRequested)
            {
                break;
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Erreur consumer Alertes.");

                await Task.Delay(
                    TimeSpan.FromSeconds(
                        _options.ReconnectDelaySeconds),
                    stoppingToken);
            }
        }
    }

    private async Task ListenAsync(
        CancellationToken cancellationToken)
    {
        var factory = new ConnectionFactory
        {
            HostName = _options.HostName,
            Port = _options.Port,
            UserName = _options.UserName,
            Password = _options.Password,
            VirtualHost = _options.VirtualHost,
            AutomaticRecoveryEnabled = true
        };

        await using var connection =
            await factory.CreateConnectionAsync(
                cancellationToken);

        await using var channel =
            await connection.CreateChannelAsync(
                cancellationToken: cancellationToken);

        await channel.ExchangeDeclareAsync(
            Exchange,
            ExchangeType.Topic,
            durable: true,
            autoDelete: false,
            cancellationToken: cancellationToken);

        await channel.QueueDeclareAsync(
            Queue,
            durable: true,
            exclusive: false,
            autoDelete: false,
            arguments: null,
            cancellationToken: cancellationToken);

        await channel.QueueBindAsync(
            Queue,
            Exchange,
            RoutingKey,
            cancellationToken: cancellationToken);

        await channel.BasicQosAsync(
            0,
            _options.PrefetchCount,
            false,
            cancellationToken);

        var consumer =
            new AsyncEventingBasicConsumer(channel);

        consumer.ReceivedAsync += async (_, args) =>
        {
            try
            {
                var message =
                    JsonSerializer.Deserialize<AlerteCreeeMessage>(
                        args.Body.Span,
                        new JsonSerializerOptions(
                            JsonSerializerDefaults.Web));

                if (message is null ||
                    message.IdAlerte <= 0 ||
                    message.IdVille <= 0 ||
                    message.IdTypeAlerte <= 0 ||
                    string.IsNullOrWhiteSpace(message.Message))
                {
                    throw new JsonException(
                        "Evenement alerte invalide.");
                }

                using var scope =
                    _scopeFactory.CreateScope();

                var ingestion = scope.ServiceProvider
                    .GetRequiredService<NotificationIngestionService>();

                await ingestion.HandleAlerteCreeeAsync(
                    message,
                    cancellationToken);

                await channel.BasicAckAsync(
                    args.DeliveryTag,
                    false,
                    cancellationToken);

                _logger.LogInformation(
                    "Alerte {Id} traitee.",
                    message.IdAlerte);
            }
            catch (JsonException ex)
            {
                _logger.LogError(ex, "JSON alerte invalide.");

                await channel.BasicNackAsync(
                    args.DeliveryTag,
                    false,
                    false,
                    cancellationToken);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Erreur traitement alerte.");

                await Task.Delay(
                    TimeSpan.FromSeconds(5),
                    cancellationToken);

                await channel.BasicNackAsync(
                    args.DeliveryTag,
                    false,
                    true,
                    cancellationToken);
            }
        };

        await channel.BasicConsumeAsync(
            Queue,
            autoAck: false,
            consumer: consumer,
            cancellationToken: cancellationToken);

        _logger.LogInformation(
            "Consumer Alertes actif : {Queue}", Queue);

        await Task.Delay(
            Timeout.InfiniteTimeSpan,
            cancellationToken);
    }
}
