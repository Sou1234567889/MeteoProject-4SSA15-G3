package tn.esprit.abonnement.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.abonnement.dto.AbonnementRequest;
import tn.esprit.abonnement.dto.AbonnementResponse;
import tn.esprit.abonnement.entity.AbonnementAlerte;
import tn.esprit.abonnement.entity.CategorieAbonnement;
import tn.esprit.abonnement.entity.StatutAbonnement;
import tn.esprit.abonnement.exception.ConflictException;
import tn.esprit.abonnement.exception.ResourceNotFoundException;
import tn.esprit.abonnement.producer.AbonnementProducer;
import tn.esprit.abonnement.repository.AbonnementRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests unitaires de la logique metier : base et RabbitMQ sont remplaces par des mocks. */
@ExtendWith(MockitoExtension.class)
class AbonnementServiceTest {

    @Mock
    private AbonnementRepository repository;

    @Mock
    private AbonnementProducer producer;

    @InjectMocks
    private AbonnementService service;

    private final AbonnementRequest request =
            new AbonnementRequest(1L, 5L, CategorieAbonnement.ORAGE);

    @Test
    void create_sauvegardeEtPublieUnMessageRabbitMQ() {
        when(repository.existsByIdUtilisateurAndIdVilleAndCategorie(1L, 5L, CategorieAbonnement.ORAGE))
                .thenReturn(false);
        when(repository.save(any(AbonnementAlerte.class))).thenAnswer(inv -> inv.getArgument(0));

        AbonnementResponse response = service.create(request);

        assertThat(response.idUtilisateur()).isEqualTo(1L);
        assertThat(response.idVille()).isEqualTo(5L);
        assertThat(response.categorie()).isEqualTo(CategorieAbonnement.ORAGE);
        assertThat(response.statut()).isEqualTo(StatutAbonnement.ACTIF);
        verify(producer).envoyerNotification(contains("utilisateur 1, ville 5, categorie ORAGE"));
    }

    @Test
    void create_doublon_leveConflictSansSauvegarderNiPublier() {
        when(repository.existsByIdUtilisateurAndIdVilleAndCategorie(1L, 5L, CategorieAbonnement.ORAGE))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("deja abonne");
        verify(repository, never()).save(any());
        verify(producer, never()).envoyerNotification(anyString());
    }

    @Test
    void findById_inexistant_leveResourceNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Abonnement 99 introuvable");
    }

    @Test
    void updateStatut_changeLeStatut() {
        AbonnementAlerte abonnement = new AbonnementAlerte(1L, 5L, CategorieAbonnement.ORAGE);
        when(repository.findById(1L)).thenReturn(Optional.of(abonnement));

        AbonnementResponse response = service.updateStatut(1L, StatutAbonnement.SUSPENDU);

        assertThat(response.statut()).isEqualTo(StatutAbonnement.SUSPENDU);
    }

    @Test
    void findActifsParVille_neRenvoieQueLesActifsDuRepository() {
        when(repository.findByIdVilleAndStatut(5L, StatutAbonnement.ACTIF))
                .thenReturn(List.of(new AbonnementAlerte(1L, 5L, CategorieAbonnement.ORAGE),
                        new AbonnementAlerte(2L, 5L, CategorieAbonnement.PLUIE)));

        List<AbonnementResponse> actifs = service.findActifsParVille(5L);

        assertThat(actifs).hasSize(2)
                .extracting(AbonnementResponse::idUtilisateur).containsExactly(1L, 2L);
    }

    @Test
    void delete_inexistant_leveResourceNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(42L)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
