package tn.esprit.UsersService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.UsersService.entities.CleApi;

import java.util.List;
import java.util.Optional;

public interface ICleApiRepository
        extends JpaRepository<CleApi, Long> {

    Optional<CleApi> findByCle(String cle);

    List<CleApi> findByIdUtilisateur(Long idUtilisateur);

    List<CleApi> findByActifTrue();
}