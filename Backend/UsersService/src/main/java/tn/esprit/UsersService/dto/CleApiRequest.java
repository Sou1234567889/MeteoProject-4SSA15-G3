package tn.esprit.UsersService.dto;

import lombok.*;
import jakarta.validation.constraints.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CleApiRequest {

    @NotNull
    @Positive
    private Long idUtilisateur;

    @NotNull
    @Future
    private Date dateExpiration;
}