package esprit.meteo.alertes.service;

import esprit.meteo.alertes.dto.AlerteDTO;
import esprit.meteo.alertes.dto.SeuilAlerteDTO;
import esprit.meteo.alertes.entity.TypeAlerte;
import esprit.meteo.alertes.enums.Severite;
import esprit.meteo.alertes.event.MeteoEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DetectionAlerteService {

    private final AlerteService alerteService;
    private final SeuilAlerteService seuilAlerteService;
    private final TypeAlerteService typeAlerteService;

    public void detecterAlertes(MeteoEvent event) {

        Long idVille = Long.valueOf(event.getIdVille());

        for (TypeAlerte type : typeAlerteService.getAll()) {

            if ("CHALEUR".equalsIgnoreCase(type.getNom())) {

                verifierSeuil(
                        idVille,
                        type,
                        event.getTemperature()
                );

            } else if ("VENT".equalsIgnoreCase(type.getNom())) {

                verifierSeuil(
                        idVille,
                        type,
                        event.getVitesseVent()
                );
            }
        }
    }

    private void verifierSeuil(
            Long idVille,
            TypeAlerte type,
            double valeur) {

        for (SeuilAlerteDTO seuil :
                seuilAlerteService.getByType(type.getId())) {

            if (valeur > seuil.getValeurMax()) {

                AlerteDTO dto = new AlerteDTO();

                dto.setIdVille(idVille);
                dto.setIdTypeAlerte(type.getId());

                dto.setMessage(
                        type.getNom()
                                + " : " + valeur
                                + " " + seuil.getUnite()
                                + " - Seuil depasse : "
                                + seuil.getValeurMax()
                );

                dto.setSeverite(Severite.CRITIQUE);

                alerteService.add(dto);

                System.out.println(
                        "Alerte creee : " + dto.getMessage()
                );
            }
        }
    }
}