package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.TypeAlerte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeAlerteRepository extends JpaRepository<TypeAlerte, Long> {
}