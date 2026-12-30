package tn.esprit.UsersService.services;

import tn.esprit.UsersService.dto.CleApiRequest;
import tn.esprit.UsersService.dto.CleApiResponse;
import tn.esprit.UsersService.dto.CleApiCreationResponse;

import java.util.List;

public interface ICleApiService {

    CleApiCreationResponse addCleApi(CleApiRequest request);

    List<CleApiResponse> getAllClesApi();

    CleApiResponse getCleApiById(Long id);

    List<CleApiResponse> getClesApiByUtilisateur(Long idUtilisateur);

    CleApiResponse updateCleApi(Long id, CleApiRequest request);

    void deleteCleApi(Long id);

    CleApiResponse activerCleApi(Long id);

    CleApiResponse desactiverCleApi(Long id);

    boolean verifierCleApi(String cle);
}