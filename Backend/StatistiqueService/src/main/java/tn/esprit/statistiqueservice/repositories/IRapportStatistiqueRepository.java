package tn.esprit.statistiqueservice.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.statistiqueservice.entities.RapportStatistique;
import tn.esprit.statistiqueservice.enums.TypePeriode;

import java.util.List;

public interface IRapportStatistiqueRepository extends MongoRepository<RapportStatistique, String> {

    List<RapportStatistique> findByIdVille(String idVille);

    List<RapportStatistique> findByIdVilleAndPeriode(String idVille, TypePeriode periode);
}
