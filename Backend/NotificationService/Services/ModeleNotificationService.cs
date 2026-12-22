using Meteo.Notifications.Dtos.Modeles;
using Meteo.Notifications.Exceptions;
using Meteo.Notifications.Models;
using Meteo.Notifications.Repositories;

namespace Meteo.Notifications.Services;

public class ModeleNotificationService : IModeleNotificationService
{
    private readonly IModeleNotificationRepository _modeleRepository;

    public ModeleNotificationService(IModeleNotificationRepository modeleRepository)
    {
        _modeleRepository = modeleRepository;
    }

    public async Task<IReadOnlyList<ModeleResponse>> GetAllAsync(CancellationToken cancellationToken = default)
    {
        var modeles = await _modeleRepository.GetAllAsync(cancellationToken);
        return modeles.Select(ToResponse).ToList();
    }

    public async Task<ModeleResponse> GetByIdAsync(int id, CancellationToken cancellationToken = default)
    {
        var modele = await GetEntityAsync(id, cancellationToken);
        return ToResponse(modele);
    }

    public async Task<ModeleResponse> CreateAsync(CreateModeleRequest request, CancellationToken cancellationToken = default)
    {
        var sameName = await _modeleRepository.GetByNameAsync(request.Nom, cancellationToken);
        if (sameName is not null)
        {
            throw new ConflictException($"A template named '{request.Nom}' already exists (id {sameName.Id}).");
        }

        var modele = new ModeleNotification
        {
            Nom = request.Nom,
            Sujet = request.Sujet,
            Corps = request.Corps,
            Canal = request.Canal
        };

        await _modeleRepository.AddAsync(modele, cancellationToken);
        await _modeleRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(modele);
    }

    public async Task<ModeleResponse> UpdateAsync(int id, UpdateModeleRequest request, CancellationToken cancellationToken = default)
    {
        var modele = await GetEntityAsync(id, cancellationToken);

        var sameName = await _modeleRepository.GetByNameAsync(request.Nom, cancellationToken);
        if (sameName is not null && sameName.Id != id)
        {
            throw new ConflictException($"A template named '{request.Nom}' already exists (id {sameName.Id}).");
        }

        modele.Nom = request.Nom;
        modele.Sujet = request.Sujet;
        modele.Corps = request.Corps;
        modele.Canal = request.Canal;

        await _modeleRepository.SaveChangesAsync(cancellationToken);

        return ToResponse(modele);
    }

    public async Task DeleteAsync(int id, CancellationToken cancellationToken = default)
    {
        var modele = await GetEntityAsync(id, cancellationToken);
        _modeleRepository.Remove(modele);
        await _modeleRepository.SaveChangesAsync(cancellationToken);
    }

    private async Task<ModeleNotification> GetEntityAsync(int id, CancellationToken cancellationToken)
    {
        return await _modeleRepository.GetByIdAsync(id, cancellationToken)
               ?? throw new NotFoundException("ModeleNotification", id);
    }

    private static ModeleResponse ToResponse(ModeleNotification modele)
    {
        return new ModeleResponse
        {
            Id = modele.Id,
            Nom = modele.Nom,
            Sujet = modele.Sujet,
            Corps = modele.Corps,
            Canal = modele.Canal
        };
    }
}