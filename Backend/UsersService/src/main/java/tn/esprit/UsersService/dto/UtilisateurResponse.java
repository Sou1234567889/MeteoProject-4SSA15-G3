package tn.esprit.UsersService.dto;

import lombok.*;
import tn.esprit.UsersService.enums.NomRole;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurResponse {

    private Long id;
    private String nomUtilisateur;
    private String email;
    private Date dateCreation;
    private Set<NomRole> roles;
}