
using System.Text.Json;
using Meteo.Notifications.Services;
using Microsoft.Extensions.Options;
using RabbitMQ.Client;
using RabbitMQ.Client.Events;

namespace Meteo.Notifications.Messaging;

public sealed class AbonnementCreeConsumer : BackgroundService
{
    private const string Exchange = "abonnement.exchange";
    private const string Queue = "abonnement.notifications.queue";
    private const string RoutingKey = "abonnement.created";

    private readonly RabbitMqOptions _options;
    private readonly IServiceScopeFactory _scopeFactory;
    private readonly ILogger<AbonnementCreeConsumer> _logger;

    private static readonly JsonSerializerOptions JsonOptions =
        new(JsonSerializerDefaults.Web);

    public AbonnementCreeConsumer(
        IOptions<RabbitMqOptions> options,
        IServiceScopeFactory scopeFactory,
        ILogger<AbonnementCreeConsumer> logger)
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
                _logger.LogError(
                    ex,
                    "Erreur consumer Abonnement. Reconnexion..."
                );

                await Task.Delay(
                    TimeSpan.FromSeconds(
                        _options.ReconnectDelaySeconds),
                    stoppingToken
                );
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
            cancellationToken: cancellationToken
        );

        await channel.QueueDeclareAsync(
            Queue,
            durable: true,
            exclusive: false,
            autoDelete: false,
            arguments: null,
            cancellationToken: cancellationToken
        );

        await channel.QueueBindAsync(
            Queue,
            Exchange,
            RoutingKey,
            cancellationToken: cancellationToken
        );

        await channel.BasicQosAsync(
            prefetchSize: 0,
            prefetchCount: _options.PrefetchCount,
            global: false,
            cancellationToken: cancellationToken
        );

        var consumer =
            new AsyncEventingBasicConsumer(channel);

        consumer.ReceivedAsync += async (_, args) =>
        {
            try
            {
                var message =
                    JsonSerializer.Deserialize<AbonnementCreeMessage>(
                        args.Body.Span,
                        JsonOptions
                    );

                if (message is null ||
                    message.IdAbonnement <= 0 ||
                    message.IdUtilisateur <= 0 ||
                    message.IdUtilisateur > int.MaxValue ||
                    message.IdVille <= 0 ||
                    string.IsNullOrWhiteSpace(message.Categorie))
                {
                    throw new JsonException(
                        "Evenement abonnement invalide.");
                }

                using var scope =
                    _scopeFactory.CreateScope();

                var ingestion = scope.ServiceProvider
                    .GetRequiredService<NotificationIngestionService>();

                await ingestion.HandleAbonnementCreeAsync(
                    message,
                    cancellationToken
                );

                await channel.BasicAckAsync(
                    args.DeliveryTag,
                    multiple: false,
                    cancellationToken
                );

                _logger.LogInformation(
                    "Abonnement {Id} traite pour utilisateur {UserId}",
                    message.IdAbonnement,
                    message.IdUtilisateur
                );
            }
            catch (Exception ex)
            {
                _logger.LogError(
                    ex,
                    "Erreur traitement abonnement."
                );

                await channel.BasicNackAsync(
                    args.DeliveryTag,
                    multiple: false,
                    requeue: true,
                    cancellationToken
                );

                await Task.Delay(
                    TimeSpan.FromSeconds(5),
                    cancellationToken
                );
            }
        };

        await channel.BasicConsumeAsync(
            Queue,
            autoAck: false,
            consumer: consumer,
            cancellationToken: cancellationToken
        );

        _logger.LogInformation(
            "Consumer Abonnement actif : {Queue}",
            Queue
        );

        await Task.Delay(
            Timeout.InfiniteTimeSpan,
            cancellationToken
        );
    }
}
