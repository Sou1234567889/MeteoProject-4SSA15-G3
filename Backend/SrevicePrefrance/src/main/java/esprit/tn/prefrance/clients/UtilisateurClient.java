package esprit.tn.prefrance.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USERSSERVICE")
public interface UtilisateurClient {

    @GetMapping("/api/utilisateurs/{id}/exists")
    Boolean existeUtilisateur(@PathVariable("id") Long id);
}