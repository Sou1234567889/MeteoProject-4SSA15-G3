package esprit.tn.prefrance.event;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurEvent {

    private String idUtilisateur;

    private String action;
}
