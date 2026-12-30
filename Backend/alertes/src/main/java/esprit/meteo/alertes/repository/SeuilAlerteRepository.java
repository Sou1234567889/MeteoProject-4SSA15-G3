package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.SeuilAlerte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeuilAlerteRepository
        extends JpaRepository<SeuilAlerte, Long> {

    List<SeuilAlerte> findByTypeAlerte_Id(Long idTypeAlerte);
}