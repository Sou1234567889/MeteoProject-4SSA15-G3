package esprit.tn.prefrance.repositories;

import esprit.tn.prefrance.entities.PreferenceUtilisateur;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IPreferenceUtilisateur extends MongoRepository<PreferenceUtilisateur, String> {

    List<PreferenceUtilisateur> findByIdUtilisateur(String idUtilisateur);

    void deleteByIdUtilisateur(String idUtilisateur);
}
