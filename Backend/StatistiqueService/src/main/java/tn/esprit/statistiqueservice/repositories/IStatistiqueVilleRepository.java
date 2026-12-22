package tn.esprit.statistiqueservice.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;

import java.util.List;

public interface IStatistiqueVilleRepository extends MongoRepository<StatistiqueVille, String> {

    List<StatistiqueVille> findByIdVilleOrderByDateCalculAsc(String idVille);

    List<StatistiqueVille> findByIdRapport(String idRapport);

    void deleteByIdRapport(String idRapport);
}
