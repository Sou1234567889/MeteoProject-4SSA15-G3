package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.Alerte;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlerteRepository extends JpaRepository<Alerte, Long> {
    List<Alerte> findByIdVille(Long idVille);
}