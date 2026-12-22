package esprit.tn.prefrance.repositories;

import esprit.tn.prefrance.entities.Favori;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IFavori extends MongoRepository<Favori, String> {

    List<Favori> findByIdUtilisateur(String idUtilisateur);

    List<Favori> findByIdVille(String idVille);
    void deleteByIdUtilisateur(String idUtilisateur);
}
