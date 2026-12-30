package esprit.tn.prefrance.event;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenceEvent {

    private String idUtilisateur;

    private String idVille;

    private String langue;

    private String unites;

    private String message;
}
