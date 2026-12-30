
package tn.esprit.UsersService.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.UsersService.entities.Role;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.repositories.IRoleRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final IRoleRepository roleRepository;

    @Override
    public void run(String... args) {

        creerRole(NomRole.USER, "READ");
        creerRole(NomRole.ADMIN, "READ,WRITE,DELETE");
    }

    private void creerRole(NomRole nom, String permissions) {

        if (roleRepository.findByNom(nom).isEmpty()) {

            Role role = Role.builder()
                    .nom(nom)
                    .permissions(permissions)
                    .build();

            roleRepository.save(role);

            System.out.println("Role initialise : " + nom);
        }
    }
}
