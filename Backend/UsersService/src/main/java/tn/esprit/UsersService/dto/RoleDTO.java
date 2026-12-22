package tn.esprit.UsersService.dto;

import lombok.*;
import jakarta.validation.constraints.NotNull;
import tn.esprit.UsersService.enums.NomRole;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO {

    private Long id;

    @NotNull
    private NomRole nom;

    private String permissions;
}