package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.TypeAlerte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TypeAlerteRepository
        extends JpaRepository<TypeAlerte, Long> {

    Optional<TypeAlerte> findByNom(String nom);
}