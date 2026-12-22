package tn.esprit.statistiqueservice.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.statistiqueservice.dto.RapportRequest;
import tn.esprit.statistiqueservice.dto.RapportResponse;
import tn.esprit.statistiqueservice.dto.TendanceResponse;
import tn.esprit.statistiqueservice.entities.StatistiqueVille;
import tn.esprit.statistiqueservice.enums.DirectionTendance;
import tn.esprit.statistiqueservice.enums.TypePeriode;
import tn.esprit.statistiqueservice.exception.ResourceNotFoundException;
import tn.esprit.statistiqueservice.services.IStatistiqueService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StatistiqueController.class)
class StatistiqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IStatistiqueService service;

    @Test
    void genererRapport_valide_retourne201() throws Exception {
        RapportRequest req = RapportRequest.builder()
                .idVille("tunis")
                .debut(LocalDate.of(2026, 11, 1))
                .fin(LocalDate.of(2026, 11, 30))
                .periode(TypePeriode.MOIS)
                .build();

        RapportResponse resp = RapportResponse.builder()
                .id("rep-1")
                .idVille("tunis")
                .debut(req.getDebut())
                .fin(req.getFin())
                .periode(TypePeriode.MOIS)
                .dateGeneration(LocalDateTime.now())
                .statistiques(List.of())
                .build();

        when(service.genererRapport(any(RapportRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/statistiques/rapports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("rep-1"))
                .andExpect(jsonPath("$.idVille").value("tunis"));
    }

    @Test
    void genererRapport_invalide_retourne400() throws Exception {
        RapportRequest req = RapportRequest.builder()
                .idVille("")
                .build();

        mockMvc.perform(post("/api/statistiques/rapports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getStatistiquesByVille_retourne200() throws Exception {
        StatistiqueVille stat = StatistiqueVille.builder()
                .id("s1")
                .idVille("tunis")
                .periode(TypePeriode.JOUR)
                .tempMoyenne(21.0)
                .tempMin(16.0)
                .tempMax(25.0)
                .cumulPluie(0.0)
                .build();

        when(service.getStatistiquesByVille("tunis")).thenReturn(List.of(stat));

        mockMvc.perform(get("/api/statistiques/villes/tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idVille").value("tunis"));
    }

    @Test
    void getRapportById_inexistant_retourne404() throws Exception {
        when(service.getRapportById("missing"))
                .thenThrow(new ResourceNotFoundException("Rapport statistique introuvable : missing"));

        mockMvc.perform(get("/api/statistiques/rapports/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTendancesByVille_retourne200() throws Exception {
        TendanceResponse resp = TendanceResponse.builder()
                .idVille("tunis")
                .moyenneGlobale(20.5)
                .minGlobal(14.0)
                .maxGlobal(27.0)
                .cumulPluieTotal(12.0)
                .tendanceTemperature(DirectionTendance.STABLE)
                .nombreMesures(3)
                .historique(List.of())
                .build();

        when(service.getTendancesByVille("tunis")).thenReturn(resp);

        mockMvc.perform(get("/api/statistiques/tendances/tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tendanceTemperature").value("STABLE"))
                .andExpect(jsonPath("$.nombreMesures").value(3));
    }
}
