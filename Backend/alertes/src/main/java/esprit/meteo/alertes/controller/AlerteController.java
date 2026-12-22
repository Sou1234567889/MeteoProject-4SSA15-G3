package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.dto.AlerteDTO;
import esprit.meteo.alertes.enums.Severite;
import esprit.meteo.alertes.service.AlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertes")
@RequiredArgsConstructor
public class AlerteController {

    private final AlerteService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlerteDTO add(@RequestBody AlerteDTO dto) {
        return service.add(dto);
    }

    @GetMapping
    public List<AlerteDTO> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public AlerteDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/ville/{idVille}")
    public List<AlerteDTO> getByVille(
            @PathVariable Long idVille) {
        return service.getByVille(idVille);
    }

    @GetMapping("/type/{idType}")
    public List<AlerteDTO> getByType(
            @PathVariable Long idType) {
        return service.getByType(idType);
    }

    @GetMapping("/severite/{severite}")
    public List<AlerteDTO> getBySeverite(
            @PathVariable Severite severite) {
        return service.getBySeverite(severite);
    }

    @PutMapping("/{id}")
    public AlerteDTO update(
            @PathVariable Long id,
            @RequestBody AlerteDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}