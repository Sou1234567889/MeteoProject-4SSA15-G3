package tn.esprit.UsersService.entities;

import jakarta.persistence.*;
import lombok.*;
import tn.esprit.UsersService.enums.NomRole;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private NomRole nom;

    private String permissions;
}
