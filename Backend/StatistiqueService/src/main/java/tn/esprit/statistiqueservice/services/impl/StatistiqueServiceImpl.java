package tn.esprit.statistiqueservice.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.statistiqueservice.dto.RapportRequest;
import tn.esprit.statistiqueservice.dto.RapportResponse;
import tn.esprit.statistiqueservice.dto.StatistiqueVilleRequest;
import tn.esprit.statistiqueservice.dto.TendanceResponse;
import tn.esprit.statistiqueservice.entities.RapportStatistique;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.enums.DirectionTendance;
import tn.esprit.statistiqueservice.exception.BadRequestException;
import tn.esprit.statistiqueservice.exception.ResourceNotFoundException;
import tn.esprit.statistiqueservice.repositories.IRapportStatistiqueRepository;
import tn.esprit.statistiqueservice.repositories.IStatistiqueVilleRepository;
import tn.esprit.statistiqueservice.services.IStatistiqueService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatistiqueServiceImpl implements IStatistiqueService {

    private static final double SEUIL_TENDANCE = 0.5;

    private final IRapportStatistiqueRepository rapportRepository;
    private final IStatistiqueVilleRepository statistiqueVilleRepository;

    @Override
    public RapportResponse genererRapport(RapportRequest request) {
        validateRapportDates(request);
        validateTemperatures(request.getTempMin(), request.getTempMoyenne(), request.getTempMax());

        RapportStatistique rapport = RapportStatistique.builder()
                .idVille(request.getIdVille())
                .debut(request.getDebut())
                .fin(request.getFin())
                .periode(request.getPeriode())
                .dateGeneration(LocalDateTime.now())
                .build();

        RapportStatistique savedRapport = rapportRepository.save(rapport);

        if (hasStatMetrics(request)) {
            double avg = request.getTempMoyenne() != null ? request.getTempMoyenne() : 0.0;
            double min = request.getTempMin() != null ? request.getTempMin() : avg;
            double max = request.getTempMax() != null ? request.getTempMax() : avg;
            double pluie = request.getCumulPluie() != null ? request.getCumulPluie() : 0.0;

            StatistiqueVille stat = StatistiqueVille.builder()
                    .idRapport(savedRapport.getId())
                    .idVille(savedRapport.getIdVille())
                    .periode(savedRapport.getPeriode())
                    .tempMoyenne(avg)
                    .tempMin(min)
                    .tempMax(max)
                    .cumulPluie(pluie)
                    .dateCalcul(LocalDateTime.now())
                    .build();
            statistiqueVilleRepository.save(stat);
        }

        return toRapportResponse(savedRapport);
    }

    @Override
    public RapportResponse getRapportById(String id) {
        RapportStatistique rapport = rapportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rapport statistique introuvable : " + id));
        return toRapportResponse(rapport);
    }

    @Override
    public List<RapportResponse> getAllRapports() {
        return rapportRepository.findAll().stream()
                .map(this::toRapportResponse)
                .toList();
    }

    @Override
    public RapportResponse updateRapport(String id, RapportRequest request) {
        validateRapportDates(request);
        RapportStatistique rapport = rapportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rapport statistique introuvable : " + id));

        rapport.setIdVille(request.getIdVille());
        rapport.setDebut(request.getDebut());
        rapport.setFin(request.getFin());
        rapport.setPeriode(request.getPeriode());

        return toRapportResponse(rapportRepository.save(rapport));
    }

    @Override
    public void deleteRapport(String id) {
        if (!rapportRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rapport statistique introuvable : " + id);
        }
        statistiqueVilleRepository.deleteByIdRapport(id);
        rapportRepository.deleteById(id);
    }

    @Override
    public StatistiqueVille ajouterStatistiqueVille(StatistiqueVilleRequest request) {
        validateTemperatures(request.getTempMin(), request.getTempMoyenne(), request.getTempMax());

        if (request.getIdRapport() != null && !request.getIdRapport().isBlank()
                && !rapportRepository.existsById(request.getIdRapport())) {
            throw new ResourceNotFoundException("Rapport statistique introuvable : " + request.getIdRapport());
        }

        StatistiqueVille stat = StatistiqueVille.builder()
                .idRapport(request.getIdRapport())
                .idVille(request.getIdVille())
                .periode(request.getPeriode())
                .tempMoyenne(request.getTempMoyenne())
                .tempMin(request.getTempMin())
                .tempMax(request.getTempMax())
                .cumulPluie(request.getCumulPluie())
                .dateCalcul(LocalDateTime.now())
                .build();

        return statistiqueVilleRepository.save(stat);
    }

    @Override
    public List<StatistiqueVille> getAllStatistiquesVilles() {
        return statistiqueVilleRepository.findAll();
    }

    @Override
    public List<StatistiqueVille> getStatistiquesByVille(String idVille) {
        List<StatistiqueVille> stats = statistiqueVilleRepository.findByIdVilleOrderByDateCalculAsc(idVille);
        if (stats.isEmpty()) {
            throw new ResourceNotFoundException("Aucune statistique trouvée pour la ville : " + idVille);
        }
        return stats;
    }

    @Override
    public StatistiqueVille updateStatistiqueVille(String id, StatistiqueVilleRequest request) {
        validateTemperatures(request.getTempMin(), request.getTempMoyenne(), request.getTempMax());

        StatistiqueVille existing = statistiqueVilleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Statistique ville introuvable : " + id));

        existing.setIdRapport(request.getIdRapport());
        existing.setIdVille(request.getIdVille());
        existing.setPeriode(request.getPeriode());
        existing.setTempMoyenne(request.getTempMoyenne());
        existing.setTempMin(request.getTempMin());
        existing.setTempMax(request.getTempMax());
        existing.setCumulPluie(request.getCumulPluie());

        return statistiqueVilleRepository.save(existing);
    }

    @Override
    public void deleteStatistiqueVille(String id) {
        if (!statistiqueVilleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Statistique ville introuvable : " + id);
        }
        statistiqueVilleRepository.deleteById(id);
    }

    @Override
    public TendanceResponse getTendancesByVille(String idVille) {
        List<StatistiqueVille> historique = getStatistiquesByVille(idVille);

        double moyenneGlobale = round2(historique.stream()
                .mapToDouble(StatistiqueVille::getTempMoyenne)
                .average()
                .orElse(0.0));

        double minGlobal = historique.stream()
                .mapToDouble(StatistiqueVille::getTempMin)
                .min()
                .orElse(0.0);

        double maxGlobal = historique.stream()
                .mapToDouble(StatistiqueVille::getTempMax)
                .max()
                .orElse(0.0);

        double cumulPluieTotal = round2(historique.stream()
                .mapToDouble(StatistiqueVille::getCumulPluie)
                .sum());

        DirectionTendance tendance = calculerTendance(historique);

        return TendanceResponse.builder()
                .idVille(idVille)
                .moyenneGlobale(moyenneGlobale)
                .minGlobal(minGlobal)
                .maxGlobal(maxGlobal)
                .cumulPluieTotal(cumulPluieTotal)
                .tendanceTemperature(tendance)
                .nombreMesures(historique.size())
                .historique(historique)
                .build();
    }

    private DirectionTendance calculerTendance(List<StatistiqueVille> historique) {
        if (historique.size() < 2) {
            return DirectionTendance.STABLE;
        }
        double premiere = historique.get(0).getTempMoyenne();
        double derniere = historique.get(historique.size() - 1).getTempMoyenne();
        double diff = derniere - premiere;
        if (diff > SEUIL_TENDANCE) {
            return DirectionTendance.HAUSSE;
        }
        if (diff < -SEUIL_TENDANCE) {
            return DirectionTendance.BAISSE;
        }
        return DirectionTendance.STABLE;
    }

    private void validateRapportDates(RapportRequest request) {
        if (request.getDebut().isAfter(request.getFin())) {
            throw new BadRequestException("La date de début doit être antérieure ou égale à la date de fin");
        }
    }

    private void validateTemperatures(Double min, Double moyenne, Double max) {
        if (min != null && max != null && min > max) {
            throw new BadRequestException("La température minimale ne peut pas dépasser la température maximale");
        }
        if (min != null && moyenne != null && moyenne < min) {
            throw new BadRequestException("La température moyenne ne peut pas être inférieure à la température minimale");
        }
        if (max != null && moyenne != null && moyenne > max) {
            throw new BadRequestException("La température moyenne ne peut pas dépasser la température maximale");
        }
    }

    private boolean hasStatMetrics(RapportRequest request) {
        return request.getTempMoyenne() != null
                || request.getTempMin() != null
                || request.getTempMax() != null
                || request.getCumulPluie() != null;
    }

    private RapportResponse toRapportResponse(RapportStatistique rapport) {
        List<StatistiqueVille> stats = statistiqueVilleRepository.findByIdRapport(rapport.getId());
        return RapportResponse.builder()
                .id(rapport.getId())
                .idVille(rapport.getIdVille())
                .debut(rapport.getDebut())
                .fin(rapport.getFin())
                .dateGeneration(rapport.getDateGeneration())
                .periode(rapport.getPeriode())
                .statistiques(stats)
                .build();
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
