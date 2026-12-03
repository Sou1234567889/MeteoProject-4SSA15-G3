package tn.esprit.statistiqueservice.services;

import tn.esprit.statistiqueservice.dto.RapportRequest;
import tn.esprit.statistiqueservice.dto.RapportResponse;
import tn.esprit.statistiqueservice.dto.StatistiqueVilleRequest;
import tn.esprit.statistiqueservice.dto.TendanceResponse;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;

import java.util.List;

public interface IStatistiqueService {

    RapportResponse genererRapport(RapportRequest request);

    RapportResponse getRapportById(String id);

    List<RapportResponse> getAllRapports();

    RapportResponse updateRapport(String id, RapportRequest request);

    void deleteRapport(String id);

    StatistiqueVille ajouterStatistiqueVille(StatistiqueVilleRequest request);

    List<StatistiqueVille> getAllStatistiquesVilles();

    List<StatistiqueVille> getStatistiquesByVille(String idVille);

    StatistiqueVille updateStatistiqueVille(String id, StatistiqueVilleRequest request);

    void deleteStatistiqueVille(String id);

    TendanceResponse getTendancesByVille(String idVille);
}
