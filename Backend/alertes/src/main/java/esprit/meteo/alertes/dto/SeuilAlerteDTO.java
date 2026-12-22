package esprit.meteo.alertes.dto;

import lombok.Data;

@Data
public class SeuilAlerteDTO {

    private Long id;
    private Long idTypeAlerte;
    private Double valeurMin;
    private Double valeurMax;
    private String unite;
}