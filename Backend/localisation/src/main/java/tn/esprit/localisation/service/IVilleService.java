package tn.esprit.localisation.service;

import tn.esprit.localisation.dto.VilleMeteoResponse;
import tn.esprit.localisation.dto.VilleRequest;
import tn.esprit.localisation.dto.VilleResponse;

import java.util.List;

public interface IVilleService {
    List<VilleResponse> findAll(Long regionId, String nom);
    VilleResponse findById(Long id);
    VilleResponse create(VilleRequest request);
    VilleResponse update(Long id, VilleRequest request);
    void delete(Long id);
    VilleMeteoResponse findWithMeteo(Long id);
}
