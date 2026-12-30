package esprit.tn.prefrance.repositories;

import esprit.tn.prefrance.entities.Parametre;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IParameter extends MongoRepository <Parametre,String> {

    List<Parametre> findByIdUtilisateur(String idUtilisateur);
    void deleteByIdUtilisateur(String idUtilisateur);
}
