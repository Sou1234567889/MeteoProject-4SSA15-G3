package esprit.meteo.alertes;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeuilAlerteRepository extends JpaRepository<SeuilAlerte, Long> {
}