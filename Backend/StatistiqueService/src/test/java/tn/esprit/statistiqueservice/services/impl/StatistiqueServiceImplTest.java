package tn.esprit.statistiqueservice.services.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.statistiqueservice.dto.RapportRequest;
import tn.esprit.statistiqueservice.dto.RapportResponse;
import tn.esprit.statistiqueservice.dto.TendanceResponse;
import tn.esprit.statistiqueservice.entities.RapportStatistique;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.enums.DirectionTendance;
import tn.esprit.statistiqueservice.enums.TypePeriode;
import tn.esprit.statistiqueservice.exception.BadRequestException;
import tn.esprit.statistiqueservice.exception.ResourceNotFoundException;
import tn.esprit.statistiqueservice.repositories.IRapportStatistiqueRepository;
import tn.esprit.statistiqueservice.repositories.IStatistiqueVilleRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatistiqueServiceImplTest {

    @Mock
    private IRapportStatistiqueRepository rapportRepository;

    @Mock
    private IStatistiqueVilleRepository statistiqueVilleRepository;

    @InjectMocks
    private StatistiqueServiceImpl service;

    @Test
    void genererRapport_avecMetriques_creeRapportEtStatistiqueVille() {
        RapportRequest request = RapportRequest.builder()
                .idVille("tunis")
                .debut(LocalDate.of(2026, 11, 1))
                .fin(LocalDate.of(2026, 11, 30))
                .periode(TypePeriode.MOIS)
                .tempMoyenne(19.5)
                .tempMin(12.0)
                .tempMax(26.0)
                .cumulPluie(42.5)
                .build();

        RapportStatistique savedRapport = RapportStatistique.builder()
                .id("rep-1")
                .idVille("tunis")
                .debut(request.getDebut())
                .fin(request.getFin())
                .periode(TypePeriode.MOIS)
                .dateGeneration(LocalDateTime.now())
                .build();

        StatistiqueVille savedStat = StatistiqueVille.builder()
                .id("stat-1")
                .idRapport("rep-1")
                .idVille("tunis")
                .periode(TypePeriode.MOIS)
                .tempMoyenne(19.5)
                .tempMin(12.0)
                .tempMax(26.0)
                .cumulPluie(42.5)
                .dateCalcul(LocalDateTime.now())
                .build();

        when(rapportRepository.save(any(RapportStatistique.class))).thenReturn(savedRapport);
        when(statistiqueVilleRepository.save(any(StatistiqueVille.class))).thenReturn(savedStat);
        when(statistiqueVilleRepository.findByIdRapport("rep-1")).thenReturn(List.of(savedStat));

        RapportResponse response = service.genererRapport(request);

        assertThat(response.getId()).isEqualTo("rep-1");
        assertThat(response.getIdVille()).isEqualTo("tunis");
        assertThat(response.getStatistiques()).hasSize(1);
        verify(statistiqueVilleRepository).save(any(StatistiqueVille.class));
    }

    @Test
    void genererRapport_datesInvalides_leveBadRequest() {
        RapportRequest request = RapportRequest.builder()
                .idVille("tunis")
                .debut(LocalDate.of(2026, 12, 10))
                .fin(LocalDate.of(2026, 12, 1))
                .periode(TypePeriode.JOUR)
                .build();

        assertThatThrownBy(() -> service.genererRapport(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void getRapportById_inexistant_leveNotFound() {
        when(rapportRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getRapportById("unknown"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getTendancesByVille_calculeAgregatsEtTendanceHausse() {
        StatistiqueVille s1 = StatistiqueVille.builder()
                .id("1").idVille("sfax").periode(TypePeriode.SEMAINE)
                .tempMoyenne(18.0).tempMin(12.0).tempMax(23.0).cumulPluie(10.0)
                .dateCalcul(LocalDateTime.now().minusDays(7))
                .build();
        StatistiqueVille s2 = StatistiqueVille.builder()
                .id("2").idVille("sfax").periode(TypePeriode.SEMAINE)
                .tempMoyenne(22.0).tempMin(15.0).tempMax(28.0).cumulPluie(5.5)
                .dateCalcul(LocalDateTime.now())
                .build();

        when(statistiqueVilleRepository.findByIdVilleOrderByDateCalculAsc("sfax"))
                .thenReturn(List.of(s1, s2));

        TendanceResponse tendance = service.getTendancesByVille("sfax");

        assertThat(tendance.getMoyenneGlobale()).isEqualTo(20.0);
        assertThat(tendance.getMinGlobal()).isEqualTo(12.0);
        assertThat(tendance.getMaxGlobal()).isEqualTo(28.0);
        assertThat(tendance.getCumulPluieTotal()).isEqualTo(15.5);
        assertThat(tendance.getTendanceTemperature()).isEqualTo(DirectionTendance.HAUSSE);
        assertThat(tendance.getNombreMesures()).isEqualTo(2);
    }
}
