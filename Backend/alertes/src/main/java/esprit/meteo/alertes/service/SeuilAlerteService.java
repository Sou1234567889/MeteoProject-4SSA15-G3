package esprit.meteo.alertes.service;

import esprit.meteo.alertes.dto.SeuilAlerteDTO;
import esprit.meteo.alertes.entity.SeuilAlerte;
import esprit.meteo.alertes.repository.SeuilAlerteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeuilAlerteService {

    private final SeuilAlerteRepository repository;
    private final TypeAlerteService typeAlerteService;

    public SeuilAlerteDTO add(SeuilAlerteDTO dto) {

        SeuilAlerte seuil = new SeuilAlerte();

        remplirEntite(seuil, dto);

        return toDTO(repository.save(seuil));
    }

    public List<SeuilAlerteDTO> getAll() {

        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private SeuilAlerte findEntity(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seuil introuvable"));
    }

    public SeuilAlerteDTO getById(Long id) {

        return toDTO(findEntity(id));
    }

    public List<SeuilAlerteDTO> getByType(Long idType) {

        return repository.findByTypeAlerte_Id(idType)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public SeuilAlerteDTO update(Long id, SeuilAlerteDTO dto) {

        SeuilAlerte seuil = findEntity(id);

        remplirEntite(seuil, dto);

        return toDTO(repository.save(seuil));
    }

    public void delete(Long id) {

        repository.delete(findEntity(id));
    }

    private void remplirEntite(SeuilAlerte seuil,
                               SeuilAlerteDTO dto) {

        if (dto.getIdTypeAlerte() == null
                || dto.getValeurMin() == null
                || dto.getValeurMax() == null
                || !Double.isFinite(dto.getValeurMin())
                || !Double.isFinite(dto.getValeurMax())
                || dto.getValeurMin() > dto.getValeurMax()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type ou valeurs du seuil invalides");
        }

        seuil.setTypeAlerte(
                typeAlerteService.getById(dto.getIdTypeAlerte()));

        seuil.setValeurMin(dto.getValeurMin());
        seuil.setValeurMax(dto.getValeurMax());
        seuil.setUnite(dto.getUnite());
    }

    private SeuilAlerteDTO toDTO(SeuilAlerte seuil) {

        SeuilAlerteDTO dto = new SeuilAlerteDTO();

        dto.setId(seuil.getId());
        dto.setIdTypeAlerte(seuil.getTypeAlerte().getId());
        dto.setValeurMin(seuil.getValeurMin());
        dto.setValeurMax(seuil.getValeurMax());
        dto.setUnite(seuil.getUnite());

        return dto;
    }
}