package esprit.meteo.alertes.service;

import esprit.meteo.alertes.entity.TypeAlerte;
import esprit.meteo.alertes.repository.TypeAlerteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeAlerteService {

    private final TypeAlerteRepository repository;

    public TypeAlerte add(TypeAlerte type) {
        type.setId(null);
        return repository.save(type);
    }

    public List<TypeAlerte> getAll() {
        return repository.findAll();
    }

    public TypeAlerte getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Type d'alerte introuvable"));
    }

    public TypeAlerte update(Long id, TypeAlerte type) {
        TypeAlerte existing = getById(id);

        existing.setNom(type.getNom());
        existing.setDescription(type.getDescription());
        existing.setIcone(type.getIcone());

        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}