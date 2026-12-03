package esprit.meteo.alertes;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeAlerteRepository extends JpaRepository<TypeAlerte, Long> {
}