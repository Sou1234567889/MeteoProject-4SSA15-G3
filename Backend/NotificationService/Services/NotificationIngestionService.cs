using Meteo.Notifications.Dtos;
using Meteo.Notifications.Messaging;
using Meteo.Notifications.Models;
using Meteo.Notifications.Repositories;
using Microsoft.Extensions.Options;

namespace Meteo.Notifications.Services;

/// <summary>
/// Turns integration events into stored notifications.
/// Scoped: it shares the request/scope DbContext with the repositories.
/// </summary>
public class NotificationIngestionService
{
    private readonly INotificationRepository _notificationRepository;
    private readonly ICanalNotificationRepository _canalRepository;
    private readonly RabbitMqOptions _options;
    private readonly ILogger<NotificationIngestionService> _logger;

    public NotificationIngestionService(
        INotificationRepository notificationRepository,
        ICanalNotificationRepository canalRepository,
        IOptions<RabbitMqOptions> options,
        ILogger<NotificationIngestionService> logger)
    {
        _notificationRepository = notificationRepository;
        _canalRepository = canalRepository;
        _options = options.Value;
        _logger = logger;
    }

    public async Task HandleVilleCreeeAsync(VilleCreeeMessage message, CancellationToken cancellationToken = default)
    {
        if (await _notificationRepository.ExistsByEventIdAsync(message.EventId, cancellationToken))
        {
            _logger.LogInformation(
                "Event {EventId} (ville {VilleId}) already processed; skipping duplicate delivery.",
                message.EventId, message.VilleId);
            return;
        }

        var canal = await _canalRepository.GetByTypeAsync(TypeCanal.EMAIL, cancellationToken)
            ?? throw new InvalidOperationException(
                "No EMAIL channel is configured, so the event notification cannot be stored.");

        var notification = new Notification
        {
            IdUtilisateur = _options.RecipientUserId,
            Message = $"Nouvelle ville disponible : {message.Nom} ({message.RegionNom}, {message.PaysNom}).",
            CanalNotificationId = canal.Id,
            //CanalNotification = canal,
            Statut = StatutNotification.EN_ATTENTE,
            DateEnvoi = null,
            EventId = message.EventId
        };

        await _notificationRepository.AddAsync(notification, cancellationToken);
        await _notificationRepository.SaveChangesAsync(cancellationToken);

        _logger.LogInformation(
            "Notification {NotificationId} created from event {EventId} for user {IdUtilisateur} (ville {VilleId}).",
            notification.Id, message.EventId, notification.IdUtilisateur, message.VilleId);
    }
}