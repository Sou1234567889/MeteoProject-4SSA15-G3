
using Meteo.Notifications.Dtos;
using Meteo.Notifications.Messaging;
using Meteo.Notifications.Models;
using Meteo.Notifications.Repositories;
using Microsoft.Extensions.Options;
using System.Net.Http.Json;
using System.Security.Cryptography;
using System.Text;

namespace Meteo.Notifications.Services;

public class NotificationIngestionService
{
    private readonly INotificationRepository _notificationRepository;
    private readonly ICanalNotificationRepository _canalRepository;
    private readonly RabbitMqOptions _options;
    private readonly ILogger<NotificationIngestionService> _logger;
    private readonly IHttpClientFactory _httpClientFactory;

    public NotificationIngestionService(
        INotificationRepository notificationRepository,
        ICanalNotificationRepository canalRepository,
        IOptions<RabbitMqOptions> options,
        ILogger<NotificationIngestionService> logger,
        IHttpClientFactory httpClientFactory)
    {
        _notificationRepository = notificationRepository;
        _canalRepository = canalRepository;
        _options = options.Value;
        _logger = logger;
        _httpClientFactory = httpClientFactory;
    }

    // =====================================================
    // DTO COMMUNICATION SYNCHRONE
    // =====================================================

    private sealed record TypeAlerteDto(
        long Id,
        string Nom
    );

    private sealed record AbonnementDto(
        long Id,
        long IdUtilisateur,
        long IdVille,
        string Categorie,
        string Statut
    );

    // =====================================================
    // LOCALISATION : VILLE CREEE
    // =====================================================

    public async Task HandleVilleCreeeAsync(
        VilleCreeeMessage message,
        CancellationToken cancellationToken = default)
    {
        if (await _notificationRepository.ExistsByEventIdAsync(
            message.EventId,
            cancellationToken))
        {
            return;
        }

        var canal = await _canalRepository.GetByTypeAsync(
            TypeCanal.EMAIL,
            cancellationToken
        ) ?? throw new InvalidOperationException(
            "Canal EMAIL introuvable."
        );

        var notification = new Notification
        {
            IdUtilisateur = _options.RecipientUserId,

            Message =
                $"Nouvelle ville disponible : {message.Nom} " +
                $"({message.RegionNom}, {message.PaysNom}).",

            CanalNotificationId = canal.Id,

            Statut = StatutNotification.EN_ATTENTE,

            DateEnvoi = null,

            EventId = message.EventId
        };

        await _notificationRepository.AddAsync(
            notification,
            cancellationToken
        );

        await _notificationRepository.SaveChangesAsync(
            cancellationToken
        );

        _logger.LogInformation(
            "Notification ville {VilleId} creee.",
            message.VilleId
        );
    }

    // =====================================================
    // USERS : UTILISATEUR CREE
    // =====================================================

    public async Task HandleUtilisateurCreeAsync(
        UtilisateurCreeMessage message,
        CancellationToken cancellationToken = default)
    {
        if (!int.TryParse(
            message.IdUtilisateur,
            out int idUtilisateur) ||
            idUtilisateur <= 0)
        {
            throw new ArgumentException(
                "Identifiant utilisateur invalide."
            );
        }

        if (!string.Equals(
            message.Action,
            "CREATE",
            StringComparison.OrdinalIgnoreCase))
        {
            return;
        }

        // Verification synchrone avec UsersService
        if (!await UtilisateurExisteAsync(
            idUtilisateur,
            cancellationToken))
        {
            _logger.LogWarning(
                "Utilisateur {Id} inexistant. Evenement ignore.",
                idUtilisateur
            );

            return;
        }

        await CreerNotificationPushAsync(
            idUtilisateur,

            "Bienvenue sur MeteoProject ! " +
            "Votre compte a ete cree avec succes.",

            $"utilisateur.created:{idUtilisateur}",

            cancellationToken
        );
    }

    // =====================================================
    // ABONNEMENT : ABONNEMENT CREE
    // =====================================================

    public async Task HandleAbonnementCreeAsync(
        AbonnementCreeMessage message,
        CancellationToken cancellationToken = default)
    {
        if (message.IdAbonnement <= 0 ||
            message.IdUtilisateur <= 0 ||
            message.IdUtilisateur > int.MaxValue ||
            message.IdVille <= 0 ||
            string.IsNullOrWhiteSpace(message.Categorie))
        {
            throw new ArgumentException(
                "Evenement abonnement invalide."
            );
        }

        if (!string.Equals(
            message.Statut,
            "ACTIF",
            StringComparison.OrdinalIgnoreCase))
        {
            return;
        }

        int idUtilisateur =
            checked((int)message.IdUtilisateur);

        if (!await UtilisateurExisteAsync(
            idUtilisateur,
            cancellationToken))
        {
            return;
        }

        // Verification que l'abonnement existe encore
        var abonnements = await GetAbonnementsAsync(
            cancellationToken
        );

        bool abonnementActif = abonnements.Any(a =>
            a.Id == message.IdAbonnement &&
            a.IdUtilisateur == message.IdUtilisateur &&
            a.IdVille == message.IdVille &&
            string.Equals(
                a.Categorie,
                message.Categorie,
                StringComparison.OrdinalIgnoreCase) &&
            string.Equals(
                a.Statut,
                "ACTIF",
                StringComparison.OrdinalIgnoreCase)
        );

        if (!abonnementActif)
        {
            _logger.LogInformation(
                "Abonnement {Id} inexistant ou inactif.",
                message.IdAbonnement
            );

            return;
        }

        await CreerNotificationPushAsync(
            idUtilisateur,

            $"Votre abonnement aux alertes " +
            $"{message.Categorie} pour la ville " +
            $"{message.IdVille} est actif.",

            $"abonnement.created:{message.IdAbonnement}",

            cancellationToken
        );
    }

    // =====================================================
    // ALERTES : ALERTE CREEE
    // =====================================================

    public async Task HandleAlerteCreeeAsync(
        AlerteCreeeMessage message,
        CancellationToken cancellationToken = default)
    {
        if (message.IdAlerte <= 0 ||
            message.IdVille <= 0 ||
            message.IdTypeAlerte <= 0 ||
            string.IsNullOrWhiteSpace(message.Message))
        {
            throw new ArgumentException(
                "Evenement alerte invalide."
            );
        }

        // 1. Recuperer les types d'alertes
        using var client = CreerClient();

        var typesAlertes =
            await client.GetFromJsonAsync<List<TypeAlerteDto>>(
                "/api/types-alertes",
                cancellationToken
            ) ?? throw new InvalidOperationException(
                "Reponse types alertes indisponible."
            );

        var typeAlerte = typesAlertes.FirstOrDefault(
            t => t.Id == message.IdTypeAlerte
        );

        if (typeAlerte is null)
        {
            throw new InvalidOperationException(
                $"Type alerte {message.IdTypeAlerte} introuvable."
            );
        }

        // 2. Recuperer les abonnements
        var abonnements = await GetAbonnementsAsync(
            cancellationToken
        );

        // 3. Filtrer les abonnements actifs
        var destinataires = abonnements

            .Where(a =>
                a.IdVille == message.IdVille &&

                string.Equals(
                    a.Categorie,
                    typeAlerte.Nom,
                    StringComparison.OrdinalIgnoreCase) &&

                string.Equals(
                    a.Statut,
                    "ACTIF",
                    StringComparison.OrdinalIgnoreCase) &&

                a.IdUtilisateur > 0 &&

                a.IdUtilisateur <= int.MaxValue
            )

            .Select(a => (int)a.IdUtilisateur)

            .Distinct()

            .ToList();

        _logger.LogInformation(
            "Alerte {Id} : {Nombre} destinataire(s).",
            message.IdAlerte,
            destinataires.Count
        );

        // 4. Envoyer une notification a chaque abonne
        foreach (var idUtilisateur in destinataires)
        {
            if (!await UtilisateurExisteAsync(
                idUtilisateur,
                cancellationToken))
            {
                continue;
            }

            await CreerNotificationPushAsync(
                idUtilisateur,

                $"Alerte meteo {typeAlerte.Nom} " +
                $"({message.Severite}) : {message.Message}",

                $"alerte.created:{message.IdAlerte}:{idUtilisateur}",

                cancellationToken
            );
        }
    }

    // =====================================================
    // COMMUNICATION SYNCHRONE : USERS
    // =====================================================

    private async Task<bool> UtilisateurExisteAsync(
        int idUtilisateur,
        CancellationToken cancellationToken)
    {
        using var client = CreerClient();

        return await client.GetFromJsonAsync<bool>(
            $"/api/utilisateurs/{idUtilisateur}/exists",
            cancellationToken
        );
    }

    // =====================================================
    // COMMUNICATION SYNCHRONE : ABONNEMENTS
    // =====================================================

    private async Task<List<AbonnementDto>> GetAbonnementsAsync(
        CancellationToken cancellationToken)
    {
        using var client = CreerClient();

        return await client.GetFromJsonAsync<List<AbonnementDto>>(
            "/api/abonnements",
            cancellationToken
        ) ?? throw new InvalidOperationException(
            "Reponse abonnements indisponible."
        );
    }

    // =====================================================
    // CREATION NOTIFICATION INTERNE PUSH
    // =====================================================

    private async Task CreerNotificationPushAsync(
        int idUtilisateur,
        string message,
        string eventKey,
        CancellationToken cancellationToken)
    {
        var eventId = GenererEventId(eventKey);

        if (await _notificationRepository.ExistsByEventIdAsync(
            eventId,
            cancellationToken))
        {
            _logger.LogInformation(
                "Evenement {EventId} deja traite.",
                eventId
            );

            return;
        }

        var canal = await _canalRepository.GetByTypeAsync(
            TypeCanal.PUSH,
            cancellationToken
        ) ?? throw new InvalidOperationException(
            "Canal PUSH introuvable."
        );

        var notification = new Notification
        {
            IdUtilisateur = idUtilisateur,

            Message = message,

            CanalNotificationId = canal.Id,

            Statut = StatutNotification.ENVOYEE,

            DateEnvoi = DateTime.UtcNow,

            EventId = eventId
        };

        await _notificationRepository.AddAsync(
            notification,
            cancellationToken
        );

        await _notificationRepository.SaveChangesAsync(
            cancellationToken
        );

        _logger.LogInformation(
            "Notification {Id} creee pour utilisateur {UserId}.",
            notification.Id,
            idUtilisateur
        );
    }

    // =====================================================
    // HTTP CLIENT : API GATEWAY
    // =====================================================

    private HttpClient CreerClient()
    {
        var client = _httpClientFactory.CreateClient(
            "MeteoGateway"
        );

        client.BaseAddress = new Uri(_options.GatewayUrl);

        return client;
    }

    // =====================================================
    // IDENTIFIANT STABLE CONTRE LES DOUBLONS
    // =====================================================

    private static Guid GenererEventId(string eventKey)
    {
        var hash = SHA256.HashData(
            Encoding.UTF8.GetBytes(eventKey)
        );

        return new Guid(hash.AsSpan(0, 16));
    }
}
