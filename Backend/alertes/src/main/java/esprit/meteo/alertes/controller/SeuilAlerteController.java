package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.dto.SeuilAlerteDTO;
import esprit.meteo.alertes.service.SeuilAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seuils-alertes")
@RequiredArgsConstructor
public class SeuilAlerteController {

    private final SeuilAlerteService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeuilAlerteDTO add(
            @RequestBody SeuilAlerteDTO dto) {
        return service.add(dto);
    }

    @GetMapping
    public List<SeuilAlerteDTO> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public SeuilAlerteDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/type/{idType}")
    public List<SeuilAlerteDTO> getByType(
            @PathVariable Long idType) {
        return service.getByType(idType);
    }

    @PutMapping("/{id}")
    public SeuilAlerteDTO update(
            @PathVariable Long id,
            @RequestBody SeuilAlerteDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}