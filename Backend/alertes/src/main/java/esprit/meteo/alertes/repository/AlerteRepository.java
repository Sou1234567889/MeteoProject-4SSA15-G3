package esprit.meteo.alertes.repository;

import esprit.meteo.alertes.entity.Alerte;
import esprit.meteo.alertes.enums.Severite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlerteRepository
        extends JpaRepository<Alerte, Long> {

    List<Alerte> findByIdVille(Long idVille);

    List<Alerte> findByTypeAlerte_Id(Long idTypeAlerte);

    List<Alerte> findBySeverite(Severite severite);
}