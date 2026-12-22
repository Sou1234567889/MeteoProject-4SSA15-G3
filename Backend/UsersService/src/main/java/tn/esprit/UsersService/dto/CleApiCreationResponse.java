package tn.esprit.UsersService.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CleApiCreationResponse {

    private CleApiResponse informations;

    private String cle;
}