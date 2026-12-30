package esprit.meteo.alertes.controller;

import esprit.meteo.alertes.entity.TypeAlerte;
import esprit.meteo.alertes.service.TypeAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/types-alertes")
@RequiredArgsConstructor
public class TypeAlerteController {

    private final TypeAlerteService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TypeAlerte add(@RequestBody TypeAlerte type) {
        return service.add(type);
    }

    @GetMapping
    public List<TypeAlerte> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public TypeAlerte getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public TypeAlerte update(
            @PathVariable Long id,
            @RequestBody TypeAlerte type) {
        return service.update(id, type);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}