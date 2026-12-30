package tn.esprit.UsersService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.UsersService.entities.Role;
import tn.esprit.UsersService.enums.NomRole;

import java.util.Optional;

public interface IRoleRepository
        extends JpaRepository<Role, Long> {

    Optional<Role> findByNom(NomRole nom);
}