package tn.esprit.localisation.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.localisation.client.MeteoClient;
import tn.esprit.localisation.dto.DonneesMeteoDto;
import tn.esprit.localisation.dto.VilleMeteoResponse;
import tn.esprit.localisation.dto.VilleRequest;
import tn.esprit.localisation.dto.VilleResponse;
import tn.esprit.localisation.entity.Region;
import tn.esprit.localisation.entity.Ville;
import tn.esprit.localisation.exception.ConflictException;
import tn.esprit.localisation.exception.ResourceNotFoundException;
import tn.esprit.localisation.messaging.VilleEventPublisher;
import tn.esprit.localisation.repository.IRegionRepository;
import tn.esprit.localisation.repository.IVilleRepository;
import tn.esprit.localisation.service.IVilleService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VilleService implements IVilleService {

    private final IVilleRepository villeRepository;
    private final IRegionRepository regionRepository;
    private final VilleEventPublisher villeEventPublisher;
    private final MeteoClient meteoClient;

    @Override
    public List<VilleResponse> findAll(Long regionId, String nom) {
        List<Ville> list;
        if (regionId != null) {
            list = villeRepository.findByRegionId(regionId);
        } else if (nom != null && !nom.isBlank()) {
            list = villeRepository.findByNomContainingIgnoreCase(nom.trim());
        } else {
            list = villeRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Override
    public VilleResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Override
    public VilleMeteoResponse findWithMeteo(Long id) {
        Ville ville = getOrThrow(id);
        List<DonneesMeteoDto> meteo = meteoClient.findByVille(String.valueOf(ville.getId()));
        return new VilleMeteoResponse(toResponse(ville), meteo);
    }

    @Override
    @Transactional
    public VilleResponse create(VilleRequest request) {
        Region region = regionRepository.findById(request.regionId())
                .orElseThrow(() -> new ResourceNotFoundException("Region", request.regionId()));
        if (villeRepository.existsByNomIgnoreCaseAndRegionId(request.nom(), region.getId())) {
            throw new ConflictException("Cette ville existe déjà dans la région " + region.getNom());
        }
        Ville ville = Ville.builder()
                .nom(request.nom().trim())
                .region(region)
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build();
        Ville saved = villeRepository.save(ville);

        // The database write is the source of truth. A broker problem must not fail the HTTP request.
        try {
            villeEventPublisher.publishVilleCreee(saved);
        } catch (Exception ex) {
            log.error("Publication RabbitMQ impossible pour la ville {}", saved.getId(), ex);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public VilleResponse update(Long id, VilleRequest request) {
        Ville ville = getOrThrow(id);
        Region region = regionRepository.findById(request.regionId())
                .orElseThrow(() -> new ResourceNotFoundException("Region", request.regionId()));
        if (villeRepository.existsByNomIgnoreCaseAndRegionIdAndIdNot(request.nom(), region.getId(), id)) {
            throw new ConflictException("Cette ville existe déjà dans la région " + region.getNom());
        }
        ville.setNom(request.nom().trim());
        ville.setRegion(region);
        ville.setLatitude(request.latitude());
        ville.setLongitude(request.longitude());
        return toResponse(villeRepository.save(ville));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        villeRepository.delete(getOrThrow(id));
    }

    private Ville getOrThrow(Long id) {
        return villeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ville", id));
    }

    private VilleResponse toResponse(Ville v) {
        return new VilleResponse(v.getId(), v.getNom(), v.getRegion().getId(),
                v.getRegion().getNom(), v.getLatitude(), v.getLongitude());
    }
}