package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.SeuilAlerte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeuilAlerteRepository extends JpaRepository<SeuilAlerte, Long> {
}