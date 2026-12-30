using System.Text;
using System.Text.Json;
using Meteo.Notifications.Services;
using Microsoft.Extensions.Options;
using RabbitMQ.Client;
using RabbitMQ.Client.Events;

namespace Meteo.Notifications.Messaging;

/// <summary>
/// Long-running consumer for the 'ville.creee' event.
/// One connection, one channel, one queue; independent of HTTP requests.
/// </summary>
public sealed class VilleCreeeConsumer : BackgroundService
{
    private static readonly JsonSerializerOptions JsonOptions = new(JsonSerializerDefaults.Web);

    private readonly RabbitMqOptions _options;
    private readonly IServiceScopeFactory _scopeFactory;
    private readonly ILogger<VilleCreeeConsumer> _logger;

    public VilleCreeeConsumer(
        IOptions<RabbitMqOptions> options,
        IServiceScopeFactory scopeFactory,
        ILogger<VilleCreeeConsumer> logger)
    {
        _options = options.Value;
        _scopeFactory = scopeFactory;
        _logger = logger;
    }

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        while (!stoppingToken.IsCancellationRequested)
        {
            try
            {
                await ListenAsync(stoppingToken);
            }
            catch (OperationCanceledException) when (stoppingToken.IsCancellationRequested)
            {
                break;
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "RabbitMQ consumer stopped. Retrying in {Delay} s.", _options.ReconnectDelaySeconds);

                try
                {
                    await Task.Delay(TimeSpan.FromSeconds(_options.ReconnectDelaySeconds), stoppingToken);
                }
                catch (OperationCanceledException)
                {
                    break;
                }
            }
        }
    }

    private async Task ListenAsync(CancellationToken cancellationToken)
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

        await using IConnection connection = await factory.CreateConnectionAsync(cancellationToken);
        await using IChannel channel = await connection.CreateChannelAsync(cancellationToken: cancellationToken);

        // 1. Dead-letter exchange and queue (declared first so the main queue can point to them).
        await channel.ExchangeDeclareAsync(_options.DeadLetterExchange, ExchangeType.Direct,
            durable: true, autoDelete: false, arguments: null, cancellationToken: cancellationToken);

        await channel.QueueDeclareAsync(_options.DeadLetterQueue, durable: true, exclusive: false,
            autoDelete: false, arguments: null, cancellationToken: cancellationToken);

        await channel.QueueBindAsync(_options.DeadLetterQueue, _options.DeadLetterExchange,
            _options.RoutingKey, arguments: null, cancellationToken: cancellationToken);

        // 2. Event exchange (idempotent: same settings as the producer's bean).
        await channel.ExchangeDeclareAsync(_options.Exchange, ExchangeType.Topic,
            durable: true, autoDelete: false, arguments: null, cancellationToken: cancellationToken);

        // 3. Main queue with dead-lettering, and its binding.
        var queueArguments = new Dictionary<string, object?>
        {
            ["x-dead-letter-exchange"] = _options.DeadLetterExchange,
            ["x-dead-letter-routing-key"] = _options.RoutingKey
        };

        await channel.QueueDeclareAsync(_options.Queue, durable: true, exclusive: false,
            autoDelete: false, arguments: queueArguments, cancellationToken: cancellationToken);

        await channel.QueueBindAsync(_options.Queue, _options.Exchange, _options.RoutingKey,
            arguments: null, cancellationToken: cancellationToken);

        // 4. Fair dispatch: at most N unacknowledged messages per consumer.
        await channel.BasicQosAsync(prefetchSize: 0, prefetchCount: _options.PrefetchCount,
            global: false, cancellationToken: cancellationToken);

        // 5. Consume manually-acknowledged messages.
        var consumer = new AsyncEventingBasicConsumer(channel);
        consumer.ReceivedAsync += async (_, deliverEventArgs) =>
            await HandleAsync(channel, deliverEventArgs, cancellationToken);

        await channel.BasicConsumeAsync(_options.Queue, autoAck: false, consumer: consumer,
            cancellationToken: cancellationToken);

        _logger.LogInformation(
            "Consuming queue {Queue} from exchange {Exchange} with key {Key} (prefetch {Prefetch}).",
            _options.Queue, _options.Exchange, _options.RoutingKey, _options.PrefetchCount);

        // Keep the connection alive until the application stops; the client dispatches callbacks itself.
        await Task.Delay(Timeout.InfiniteTimeSpan, cancellationToken);
    }

    private async Task HandleAsync(IChannel channel, BasicDeliverEventArgs deliverEventArgs, CancellationToken cancellationToken)
    {
        VilleCreeeMessage? message;

        try
        {
            message = JsonSerializer.Deserialize<VilleCreeeMessage>(deliverEventArgs.Body.Span, JsonOptions);
        }
        catch (JsonException ex)
        {
            _logger.LogWarning(ex, "Malformed message {MessageId}; sending to the dead-letter queue.",
                deliverEventArgs.BasicProperties.MessageId);
            await channel.BasicNackAsync(deliverEventArgs.DeliveryTag, multiple: false, requeue: false, cancellationToken);
            return;
        }

        if (message is null || message.EventId == Guid.Empty || message.VilleId <= 0 || string.IsNullOrWhiteSpace(message.Nom))
        {
            _logger.LogWarning("Message {MessageId} is missing required data; sending to the dead-letter queue.",
                deliverEventArgs.BasicProperties.MessageId);
            await channel.BasicNackAsync(deliverEventArgs.DeliveryTag, multiple: false, requeue: false, cancellationToken);
            return;
        }

        try
        {
            // A background service is a singleton: create a scope to get a scoped DbContext + repositories.
            using IServiceScope scope = _scopeFactory.CreateScope();
            var ingestion = scope.ServiceProvider.GetRequiredService<NotificationIngestionService>();

            await ingestion.HandleVilleCreeeAsync(message, cancellationToken);

            // ACK only after the SQL Server transaction committed.
            await channel.BasicAckAsync(deliverEventArgs.DeliveryTag, multiple: false, cancellationToken);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Failed to process message {MessageId}; sending to the dead-letter queue.",
                deliverEventArgs.BasicProperties.MessageId);
            await channel.BasicNackAsync(deliverEventArgs.DeliveryTag, multiple: false, requeue: false, cancellationToken);
        }
    }
}