
package tn.esprit.UsersService.entities;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiant unique du compte Keycloak
    @Column(name = "keycloak_id", unique = true, length = 255)
    private String keycloakId;

    @Column(nullable = false, unique = true)
    private String nomUtilisateur;

    @Column(nullable = false, unique = true)
    private String email;

    // Facultatif pour les comptes geres par Keycloak
    @JsonIgnore
    @Column(nullable = true)
    private String motDePasse;

    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;

    @ManyToMany
    @JoinTable(
            name = "utilisateur_roles",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "utilisateur")
    @JsonIgnore
    @Builder.Default
    private Set<CleApi> clesApi = new HashSet<>();

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) {
            dateCreation = new Date();
        }
    }
}
