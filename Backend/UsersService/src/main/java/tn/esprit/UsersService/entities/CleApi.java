package tn.esprit.UsersService.entities;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "cles_api")
public class CleApi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @Column(nullable = false, unique = true)
    private String cle;

    @Column(name = "id_utilisateur", nullable = false)
    private Long idUtilisateur;

    @Temporal(TemporalType.TIMESTAMP)
    private Date dateExpiration;

    private boolean actif;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_utilisateur",
            insertable = false,
            updatable = false
    )
    @JsonIgnore
    private Utilisateur utilisateur;
}