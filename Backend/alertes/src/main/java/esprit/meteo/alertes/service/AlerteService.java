package esprit.meteo.alertes.service;

import esprit.meteo.alertes.client.VilleClient; // ajouté
import esprit.meteo.alertes.dto.AlerteDTO;
import esprit.meteo.alertes.entity.Alerte;
import esprit.meteo.alertes.enums.Severite;
import esprit.meteo.alertes.event.AlerteEvent;
import esprit.meteo.alertes.producer.AlerteProducer;
import esprit.meteo.alertes.repository.AlerteRepository;
import feign.FeignException; // ajouté
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlerteService {

    private final AlerteRepository repository;
    private final TypeAlerteService typeAlerteService;
    private final AlerteProducer alerteProducer;
    private final VilleClient villeClient; // ajouté

    public AlerteDTO add(AlerteDTO dto) {

        Alerte alerte = new Alerte();

        remplirEntite(alerte, dto);

        Alerte saved = repository.save(alerte);

        AlerteEvent event = new AlerteEvent(
                saved.getId(),
                saved.getIdVille(),
                saved.getTypeAlerte().getId(),
                saved.getMessage(),
                saved.getSeverite(),
                saved.getDateCreation()
        );

        alerteProducer.envoyerAlerte(event);

        return toDTO(saved);
    }

    public List<AlerteDTO> getAll() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    private Alerte findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Alerte introuvable"));
    }

    public AlerteDTO getById(Long id) {
        return toDTO(findEntity(id));
    }

    public List<AlerteDTO> getByVille(Long idVille) {
        return repository.findByIdVille(idVille).stream().map(this::toDTO).toList();
    }

    public List<AlerteDTO> getByType(Long idType) {
        return repository.findByTypeAlerte_Id(idType).stream().map(this::toDTO).toList();
    }

    public List<AlerteDTO> getBySeverite(Severite severite) {
        return repository.findBySeverite(severite).stream().map(this::toDTO).toList();
    }

    public AlerteDTO update(Long id, AlerteDTO dto) {

        Alerte alerte = findEntity(id);

        remplirEntite(alerte, dto);

        return toDTO(repository.save(alerte));
    }

    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private void remplirEntite(Alerte alerte, AlerteDTO dto) {

        if (dto.getIdVille() == null
                || dto.getIdTypeAlerte() == null
                || dto.getMessage() == null
                || dto.getMessage().isBlank()
                || dto.getSeverite() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Données de l'alerte invalides");
        }

        verifierVille(dto.getIdVille()); // ajouté

        alerte.setIdVille(dto.getIdVille());
        alerte.setTypeAlerte(typeAlerteService.getById(dto.getIdTypeAlerte()));
        alerte.setMessage(dto.getMessage());
        alerte.setSeverite(dto.getSeverite());
    }

    // ajouté
    private void verifierVille(Long idVille) {
        try {
            villeClient.getVilleById(idVille);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Ville introuvable");
        } catch (FeignException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Service Localisation indisponible");
        }
    }

    private AlerteDTO toDTO(Alerte alerte) {

        AlerteDTO dto = new AlerteDTO();

        dto.setId(alerte.getId());
        dto.setIdVille(alerte.getIdVille());
        dto.setIdTypeAlerte(alerte.getTypeAlerte().getId());
        dto.setMessage(alerte.getMessage());
        dto.setSeverite(alerte.getSeverite());
        dto.setDateCreation(alerte.getDateCreation());

        return dto;
    }
}