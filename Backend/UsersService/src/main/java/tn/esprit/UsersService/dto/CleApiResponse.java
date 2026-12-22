package tn.esprit.UsersService.dto;

import lombok.*;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CleApiResponse {

    private Long id;
    private Long idUtilisateur;
    private Date dateExpiration;
    private boolean actif;
}